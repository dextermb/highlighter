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
		keyName = "trackMessageCharges",
		name = "Track charges from game messages",
		position = 1,
		description = "Count the charges of a Giantsoul amulet or a Chronicle from its game messages,"
			+ " and count them down at each teleport."
	)
	default boolean trackMessageCharges()
	{
		return true;
	}

	@ConfigItem(
		keyName = "soundListFolders",
		name = "Sound list in folders",
		description = "The sound list of the editor shows the sounds in the folders of the game, not as one list."
			+ " To type a search still gives one list of matches.",
		position = 2
	)
	default boolean soundListFolders()
	{
		return false;
	}
}
