package com.dextermb.highlighter;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(HighlighterConfig.GROUP)
public interface HighlighterConfig extends Config
{
	String GROUP = "highlighter";

	@ConfigItem(
		keyName = "trackBarrowsWear",
		name = "Track Barrows wear",
		position = 0,
		description = "Count the charges of a Barrows piece after you click Check on it, and count them down in combat."
	)
	default boolean trackBarrowsWear()
	{
		return true;
	}

	@ConfigItem(
		keyName = "soundListFolders",
		name = "Sound list in folders",
		description = "The sound list of the editor shows the sounds in the folders of the game, not as one list."
			+ " To type a search still gives one list of matches.",
		position = 1
	)
	default boolean soundListFolders()
	{
		return false;
	}
}
