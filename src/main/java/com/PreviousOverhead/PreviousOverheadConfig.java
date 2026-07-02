package com.PreviousOverhead;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup("previousoverhead")
public interface PreviousOverheadConfig extends Config
{
    @ConfigItem(
            keyName = "displayDurationSeconds",
            name = "Display duration",
            description = "How many seconds the infobox should stay visible. Set to 0 to keep it visible until the next overhead change.",
            position = 1
    )
    @Range(
            min = 0,
            max = 60
    )
    @Units(Units.SECONDS)
    default int displayDurationSeconds()
    {
        return 3;
    }

    @ConfigItem(
            keyName = "showText",
            name = "Show text",
            description = "Show Mage, Range, or Melee text on the infobox. Disable this for icon only.",
            position = 2
    )
    default boolean showText()
    {
        return true;
    }
}