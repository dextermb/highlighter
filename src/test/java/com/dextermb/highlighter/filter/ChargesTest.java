package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class ChargesTest
{
	private static final int NOT_IN_TABLE = -1;

	@Test
	public void theChargesAreTheNumberInParenthesesAtTheEndOfTheName()
	{
		assertEquals(Integer.valueOf(4), Charges.of(NOT_IN_TABLE, "Amulet of glory(4)"));
		assertEquals(Integer.valueOf(5), Charges.of(NOT_IN_TABLE, "Ring of wealth (5)"));
		assertEquals(Integer.valueOf(10), Charges.of(NOT_IN_TABLE, "Black mask (10)"));
		assertEquals(Integer.valueOf(2), Charges.of(NOT_IN_TABLE, "Serum 207 (2)"));
	}

	@Test
	public void aNameWithNoNumberInParenthesesAtTheEndHasNoCharges()
	{
		assertNull(Charges.of(NOT_IN_TABLE, "Amulet of glory (t4)"));
		assertNull(Charges.of(NOT_IN_TABLE, "Watering can"));
		assertNull(Charges.of(NOT_IN_TABLE, "Ahrim's hood 75"));
		assertNull(Charges.of(NOT_IN_TABLE, "Rune (2) platebody"));
		assertNull(Charges.of(NOT_IN_TABLE, "Coins (99999999999)"));
		assertNull(Charges.of(NOT_IN_TABLE, null));
	}

	@Test
	public void theTableGivesTheChargesOfAnItemWhoseNameHasNoCount()
	{
		assertEquals(Integer.valueOf(0), Charges.of(ItemID.AMULET_OF_GLORY, "Amulet of glory"));
		assertEquals(Integer.valueOf(4), Charges.of(ItemID.TRAIL_AMULET_OF_GLORY_4, "Amulet of glory (t4)"));
		assertEquals(Integer.valueOf(1), Charges.of(ItemID.ECTOPHIAL, "Ectophial"));
		assertEquals(Integer.valueOf(0), Charges.of(ItemID.ECTOPHIAL_EMPTY, "Ectophial"));
	}

	@Test
	public void anItemWithUnlimitedChargesHasNoCount()
	{
		assertTrue(Charges.unlimited(ItemID.ARDY_CAPE_EASY));
		assertTrue(Charges.unlimited(ItemID.AMULET_OF_GLORY_INF));
		assertNull(Charges.of(ItemID.ARDY_CAPE_EASY, "Ardougne cloak 1"));
		assertFalse(Charges.unlimited(ItemID.ARDY_CAPE_MEDIUM));
		assertNull(Charges.of(ItemID.ARDY_CAPE_MEDIUM, "Ardougne cloak 2"));
		assertFalse(Charges.unlimited(ItemID.AMULET_OF_GLORY));
	}

	@Test
	public void aRepairedBarrowsPieceHasAThousandAndABrokenPieceNone()
	{
		assertEquals(Integer.valueOf(1000), Charges.of(ItemID.BARROWS_AHRIM_HEAD, "Ahrim's hood"));
		assertEquals(Integer.valueOf(1000), Charges.of(ItemID.BARROWS_AHRIM_LEGS_ORNAMENT, "Echo ahrim's robeskirt"));
		assertEquals(Integer.valueOf(0), Charges.of(ItemID.BARROWS_AHRIM_HEAD_BROKEN, "Ahrim's hood 0"));
		assertNull(Charges.of(ItemID.BARROWS_AHRIM_HEAD_100, "Ahrim's hood 100"));
	}

	@Test
	public void theWikiListGivesUnchargedItemsAndNumberedVersions()
	{
		assertEquals(Integer.valueOf(0), Charges.of(ItemID.TOTS_UNCHARGED, "Uncharged trident"));
		assertEquals(Integer.valueOf(3), Charges.of(ItemID.NZONE_BLACK_MASK_3, "Black mask (3) (i)"));
	}

	@Test
	public void anItemCanHaveChargesWhenAListTheNameUnlimitedChargesOrBarrowsSaysSo()
	{
		assertTrue(Charges.canHave(NOT_IN_TABLE, "Prayer potion(3)", true, item -> false));
		assertTrue(Charges.canHave(ItemID.TOTS_UNCHARGED, "Uncharged trident", true, item -> false));
		assertTrue(Charges.canHave(ItemID.ARDY_CAPE_EASY, "Ardougne cloak 1", true, item -> false));
		assertTrue(Charges.canHave(ItemID.BARROWS_AHRIM_LEGS_75, "Ahrim's robeskirt 75", true, item -> false));
		assertFalse(Charges.canHave(NOT_IN_TABLE, "Bones", true, item -> false));
		assertFalse(Charges.canHave(NOT_IN_TABLE, "Coins (99999999999)", true, item -> false));
	}

	@Test
	public void eachFormOfABarrowsPieceCanDegrade()
	{
		assertTrue(Charges.canDegrade(ItemID.BARROWS_AHRIM_LEGS, true));
		assertTrue(Charges.canDegrade(ItemID.BARROWS_AHRIM_LEGS_100, true));
		assertTrue(Charges.canDegrade(ItemID.BARROWS_AHRIM_LEGS_25, true));
		assertTrue(Charges.canDegrade(ItemID.BARROWS_AHRIM_LEGS_BROKEN, true));
		assertFalse(Charges.canDegrade(ItemID.ABYSSAL_WHIP, true));
		assertFalse(Charges.canDegrade(ItemID.TOTS_UNCHARGED, true));
	}

	@Test
	public void withWearTrackingOffABarrowsPieceCannotDegradeAndOnlyAKnownCountGivesCharges()
	{
		assertFalse(Charges.canDegrade(ItemID.BARROWS_AHRIM_LEGS_75, false));
		assertFalse(Charges.canDegrade(ItemID.BARROWS_AHRIM_LEGS, false));
		assertFalse(Charges.canHave(ItemID.BARROWS_AHRIM_LEGS_75, "Ahrim's robeskirt 75", false, item -> false));
		assertTrue(Charges.canHave(ItemID.BARROWS_AHRIM_LEGS, "Ahrim's robeskirt", false, item -> false));
		assertTrue(Charges.canHave(ItemID.BARROWS_AHRIM_LEGS_BROKEN, "Ahrim's robeskirt 0", false, item -> false));
	}

	@Test
	public void anItemThatTheMessagesCountCanHaveCharges()
	{
		assertTrue(Charges.canHave(ItemID.GIANTSOUL_AMULET_CHARGED, "Giantsoul amulet", false, item -> true));
		assertTrue(Charges.canHave(ItemID.CHRONICLE, "Chronicle", false, item -> true));
		assertFalse(Charges.canHave(ItemID.GIANTSOUL_AMULET_CHARGED, "Giantsoul amulet", false, item -> false));
	}
}
