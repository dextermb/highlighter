package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class WearTest
{
	@Test
	public void aCheckedPieceGivesItsTierAndThePointsLeft()
	{
		assertEquals(Integer.valueOf(600), Wear.charges(ItemID.BARROWS_AHRIM_LEGS_75, 100));
		assertEquals(Integer.valueOf(750), Wear.charges(ItemID.BARROWS_AHRIM_LEGS_75, 250));
		assertEquals(Integer.valueOf(500), Wear.charges(ItemID.BARROWS_AHRIM_LEGS_75, 0));
		assertEquals(Integer.valueOf(1000), Wear.charges(ItemID.BARROWS_DHAROK_BODY_100, 250));
		assertEquals(Integer.valueOf(17), Wear.charges(ItemID.BARROWS_DHAROK_BODY_25, 17));
	}

	@Test
	public void aPieceThatDropsOneTierHasDegraded()
	{
		assertEquals(BarrowsPiece.DHAROK_BODY, Wear.degraded(ItemID.BARROWS_DHAROK_BODY_100, ItemID.BARROWS_DHAROK_BODY_75));
		assertEquals(BarrowsPiece.VERAC_LEGS, Wear.degraded(ItemID.BARROWS_VERAC_LEGS_50, ItemID.BARROWS_VERAC_LEGS_25));
		assertEquals(BarrowsPiece.AHRIM_HEAD, Wear.degraded(ItemID.BARROWS_AHRIM_HEAD, ItemID.BARROWS_AHRIM_HEAD_100));
	}

	@Test
	public void anyOtherChangeIsNotADegrade()
	{
		assertNull(Wear.degraded(ItemID.BARROWS_DHAROK_BODY_75, ItemID.BARROWS_DHAROK_BODY_25));
		assertNull(Wear.degraded(ItemID.BARROWS_DHAROK_BODY_75, ItemID.BARROWS_DHAROK_BODY_100));
		assertNull(Wear.degraded(ItemID.BARROWS_DHAROK_BODY_100, ItemID.BARROWS_VERAC_BODY_75));
		assertNull(Wear.degraded(ItemID.BARROWS_DHAROK_BODY_25, ItemID.BARROWS_DHAROK_BODY_BROKEN));
		assertNull(Wear.degraded(-1, ItemID.BARROWS_DHAROK_BODY_75));
	}
}
