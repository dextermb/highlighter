package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class ChargedItemTest
{
	@Test
	public void theChargedFormOfAnItemIsTracked()
	{
		assertEquals(ChargedItem.GIANTSOUL_AMULET, ChargedItem.of(ItemID.GIANTSOUL_AMULET_CHARGED));
		assertEquals(ChargedItem.CHRONICLE, ChargedItem.of(ItemID.CHRONICLE));
		assertNull(ChargedItem.of(ItemID.GIANTSOUL_AMULET_UNCHARGED));
		assertNull(ChargedItem.of(ItemID.ABYSSAL_WHIP));
	}

	@Test
	public void theTeleportAnimationOfTheGiantsoulAmuletUsesOneOfItsCharges()
	{
		assertEquals(ChargedItem.GIANTSOUL_AMULET, ChargedItem.usedBy(AnimationID.HUMAN_TELEPORT_GIANTSOUL_AMULET_01));
		assertNull(ChargedItem.usedBy(AnimationID.HUMAN_CASTTELEPORT));
		assertNull(ChargedItem.usedBy(-1));
	}
}
