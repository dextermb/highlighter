package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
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

	@Test
	public void aClickOnATeleportOptionNamesTheItem()
	{
		assertEquals(ChargedItem.XERIC_TALISMAN, ChargedItem.teleportedBy("Xeric's talisman", "Rub"));
		assertEquals(ChargedItem.XERIC_TALISMAN, ChargedItem.teleportedBy("Xeric's talisman", "Xeric's Honour"));
		assertEquals(ChargedItem.PENDANT_OF_ATES, ChargedItem.teleportedBy("Pendant of Ates", "Darkfrost"));
		assertEquals(ChargedItem.RING_OF_SHADOWS, ChargedItem.teleportedBy("Ring of shadows", "Teleport"));
		assertEquals(ChargedItem.SAILORS_AMULET, ChargedItem.teleportedBy("Sailors' amulet", "Port Roberts"));
		assertEquals(ChargedItem.PHARAOHS_SCEPTRE, ChargedItem.teleportedBy("Pharaoh's sceptre", "Last-Teleport"));
		assertEquals(ChargedItem.COWBELL_AMULET, ChargedItem.teleportedBy("Cowbell amulet", "Teleport"));
		assertNull(ChargedItem.teleportedBy("Xeric's talisman", "Check"));
		assertNull(ChargedItem.teleportedBy("Giantsoul amulet", "Rub"));
		assertNull(ChargedItem.teleportedBy("Amulet of glory(4)", "Rub"));
	}

	@Test
	public void onlyTheItemsThatAPlayerTestedAreNotExperimental()
	{
		assertFalse(ChargedItem.GIANTSOUL_AMULET.isExperimental());
		assertFalse(ChargedItem.CHRONICLE.isExperimental());
		assertTrue(ChargedItem.XERIC_TALISMAN.isExperimental());
		assertTrue(ChargedItem.CAMULET.isExperimental());
	}

	@Test
	public void theCamuletAndTheRingOfTheElementsReadAVarbit()
	{
		assertEquals(ChargedItem.CAMULET, ChargedItem.of(ItemID.CAMULET));
		assertEquals(VarbitID.ENAKH_CAMULET_CHARGE, ChargedItem.CAMULET.getVarbit());
		assertEquals(ChargedItem.RING_OF_THE_ELEMENTS, ChargedItem.of(ItemID.RING_OF_ELEMENTS_CHARGED));
		assertEquals(VarbitID.RING_OF_THE_ELEMENTS_CHARGES, ChargedItem.RING_OF_THE_ELEMENTS.getVarbit());
		assertEquals(-1, ChargedItem.XERIC_TALISMAN.getVarbit());
	}

	@Test
	public void anExperimentalItemNeedsBothSwitches()
	{
		assertTrue(ChargedItem.CHRONICLE.isTracked(true, false));
		assertFalse(ChargedItem.CHRONICLE.isTracked(false, true));
		assertFalse(ChargedItem.XERIC_TALISMAN.isTracked(true, false));
		assertFalse(ChargedItem.XERIC_TALISMAN.isTracked(false, true));
		assertTrue(ChargedItem.XERIC_TALISMAN.isTracked(true, true));
	}
}
