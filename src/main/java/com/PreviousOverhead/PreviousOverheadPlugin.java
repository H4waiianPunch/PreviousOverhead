package com.PreviousOverhead;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Prayer;
import net.runelite.api.events.VarbitChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
		name = "Previous Overhead",
		description = "Shows the previous overhead protection prayer in an infobox",
		tags = {"prayer", "combat", "overhead", "infobox"}
)
public class PreviousOverheadPlugin extends Plugin
{
	private static final Prayer[] OVERHEAD_PRAYERS =
			{
					Prayer.PROTECT_FROM_MAGIC,
					Prayer.PROTECT_FROM_MISSILES,
					Prayer.PROTECT_FROM_MELEE
			};

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private InfoBoxManager infoBoxManager;

	@Inject
	private PreviousOverheadConfig config;

	private Prayer currentOverheadPrayer;
	private PreviousOverheadInfoBox infoBox;
	private long infoBoxCreatedAt;

	private boolean initializedPrayerState;
	private boolean prayerUpdateQueued;

	@Provides
	PreviousOverheadConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(PreviousOverheadConfig.class);
	}

	@Override
	protected void startUp()
	{
		currentOverheadPrayer = null;
		initializedPrayerState = false;
		prayerUpdateQueued = false;
		removeInfoBox();
	}

	@Override
	protected void shutDown()
	{
		currentOverheadPrayer = null;
		initializedPrayerState = false;
		prayerUpdateQueued = false;
		removeInfoBox();
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		queuePrayerStateUpdate();
	}

	private void queuePrayerStateUpdate()
	{
		if (prayerUpdateQueued)
		{
			return;
		}

		prayerUpdateQueued = true;

		clientThread.invokeLater(() ->
		{
			prayerUpdateQueued = false;
			processPrayerStateChange();
			handleInfoBoxTimeout();
		});
	}

	private void processPrayerStateChange()
	{
		Prayer newActiveOverhead = getActiveOverheadPrayer();

		// First check after startup:
		// establish the current state only, but do not show an infobox.
		if (!initializedPrayerState)
		{
			currentOverheadPrayer = newActiveOverhead;
			initializedPrayerState = true;
			return;
		}

		// Nothing changed.
		if (newActiveOverhead == currentOverheadPrayer)
		{
			return;
		}

		// No prayer -> prayer turned on.
		// Do not show an infobox because there is no previous overhead.
		if (currentOverheadPrayer == null && newActiveOverhead != null)
		{
			currentOverheadPrayer = newActiveOverhead;
			return;
		}

		// Prayer -> different prayer, or prayer -> off.
		// The old prayer is now the previous overhead.
		if (currentOverheadPrayer != null)
		{
			showInfoBox(currentOverheadPrayer);
		}

		currentOverheadPrayer = newActiveOverhead;
	}

	private void handleInfoBoxTimeout()
	{
		if (infoBox == null)
		{
			return;
		}

		int durationSeconds = config.displayDurationSeconds();

		// 0 means keep visible until another overhead change replaces it.
		if (durationSeconds <= 0)
		{
			return;
		}

		long elapsedMillis = System.currentTimeMillis() - infoBoxCreatedAt;
		long durationMillis = durationSeconds * 1000L;

		if (elapsedMillis >= durationMillis)
		{
			removeInfoBox();
		}
	}

	private Prayer getActiveOverheadPrayer()
	{
		for (Prayer prayer : OVERHEAD_PRAYERS)
		{
			if (client.getVarbitValue(prayer.getVarbit()) == 1)
			{
				return prayer;
			}
		}

		return null;
	}

	private void showInfoBox(Prayer prayer)
	{
		removeInfoBox();

		BufferedImage image = getPrayerImage(prayer);
		infoBox = new PreviousOverheadInfoBox(this, image, prayer, config);
		infoBoxCreatedAt = System.currentTimeMillis();

		infoBoxManager.addInfoBox(infoBox);
	}

	private void removeInfoBox()
	{
		if (infoBox != null)
		{
			infoBoxManager.removeInfoBox(infoBox);
			infoBox = null;
		}

		infoBoxCreatedAt = 0L;
	}

	private BufferedImage getPrayerImage(Prayer prayer)
	{
		switch (prayer)
		{
			case PROTECT_FROM_MAGIC:
				return loadPrayerImage("Protect_from_Magic_overhead.png", "Mage");
			case PROTECT_FROM_MISSILES:
				return loadPrayerImage("Protect_from_Missiles_overhead.png", "Range");
			case PROTECT_FROM_MELEE:
				return loadPrayerImage("Protect_from_Melee_overhead.png", "Melee");
			default:
				return createFallbackImage("?");
		}
	}

	private BufferedImage loadPrayerImage(String fileName, String fallbackText)
	{
		try
		{
			if (getClass().getResource(fileName) == null)
			{
				log.warn("Could not find prayer image resource: {}", fileName);
				return createFallbackImage(fallbackText);
			}

			BufferedImage image = ImageUtil.loadImageResource(getClass(), fileName);

			if (image == null)
			{
				log.warn("Could not load prayer image resource: {}", fileName);
				return createFallbackImage(fallbackText);
			}

			return image;
		}
		catch (RuntimeException ex)
		{
			log.warn("Error loading prayer image resource: {}", fileName, ex);
			return createFallbackImage(fallbackText);
		}
	}

	private BufferedImage createFallbackImage(String text)
	{
		BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();

		g.setColor(Color.BLACK);
		g.fillRect(0, 0, 32, 32);

		g.setColor(Color.WHITE);
		g.drawString(text, 4, 20);

		g.dispose();
		return image;
	}
}