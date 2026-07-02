package com.PreviousOverhead;

import java.awt.Color;
import java.awt.image.BufferedImage;
import net.runelite.api.Prayer;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.infobox.InfoBox;

public class PreviousOverheadInfoBox extends InfoBox
{
    private final Prayer prayer;
    private final PreviousOverheadConfig config;

    public PreviousOverheadInfoBox(Plugin plugin, BufferedImage image, Prayer prayer, PreviousOverheadConfig config)
    {
        super(image, plugin);
        this.prayer = prayer;
        this.config = config;

        setTooltip("Previous overhead: " + getPrayerName(prayer));
    }

    @Override
    public String getText()
    {
        if (!config.showText())
        {
            return "";
        }

        switch (prayer)
        {
            case PROTECT_FROM_MAGIC:
                return "Mage";
            case PROTECT_FROM_MISSILES:
                return "Range";
            case PROTECT_FROM_MELEE:
                return "Melee";
            default:
                return "";
        }
    }

    @Override
    public Color getTextColor()
    {
        return Color.WHITE;
    }

    private String getPrayerName(Prayer prayer)
    {
        switch (prayer)
        {
            case PROTECT_FROM_MAGIC:
                return "Protect from Magic";
            case PROTECT_FROM_MISSILES:
                return "Protect from Missiles";
            case PROTECT_FROM_MELEE:
                return "Protect from Melee";
            default:
                return "Unknown";
        }
    }
}