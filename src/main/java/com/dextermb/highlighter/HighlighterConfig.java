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
		description = "Count the charges of a Barrows piece after you click Check on it, and count them down in combat."
	)
	default boolean trackBarrowsWear()
	{
		return true;
	}

	String SOUND_LIST_FOLDERS = "soundListFolders";

	@ConfigItem(
		keyName = SOUND_LIST_FOLDERS,
		name = "Sound list in folders",
		description = "The sound list of the editor shows the sounds in folders, not as one list.",
		hidden = true
	)
	default boolean soundListFolders()
	{
		return false;
	}
}
