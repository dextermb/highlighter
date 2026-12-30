package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.OwnershipRule;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(HighlighterConfig.GROUP)
public interface HighlighterConfig extends Config
{
	String GROUP = "highlighter";
	String GROUND_ITEM_OWNERSHIP = "groundItemOwnership";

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
		keyName = "trackExperimentalCharges",
		name = "Track experimental charges",
		position = 2,
		description = "Also count the charges of items that no player has tested with Highlighter yet,"
			+ " such as Xeric's talisman. A count can be wrong. Track charges from game messages must also be on."
	)
	default boolean trackExperimentalCharges()
	{
		return false;
	}

	@ConfigItem(
		keyName = "soundListFolders",
		name = "Sound list in folders",
		description = "The sound list of the editor shows the sounds in the folders of the game, not as one list."
			+ " To type a search still gives one list of matches.",
		position = 3
	)
	default boolean soundListFolders()
	{
		return false;
	}

	@ConfigItem(
		keyName = GROUND_ITEM_OWNERSHIP,
		name = "Ground items owned by",
		description = "A filter sees only the ground items of this owner."
			+ " A filter with an \"Owned by\" or an \"Ownership text\" node sees each ground item, and its node decides.",
		position = 4
	)
	default OwnershipRule groundItemOwnership()
	{
		return OwnershipRule.MINE;
	}
}
