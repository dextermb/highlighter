package com.dextermb.highlighter.tracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertNotNull;

import com.dextermb.highlighter.filter.BarrowsCheck;
import com.dextermb.highlighter.filter.BarrowsPiece;
import com.dextermb.highlighter.filter.ChargeMessage;
import com.dextermb.highlighter.filter.ChargedItem;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class WearStateTest
{
	@Test
	public void oneCheckGivesTheChargesOfEveryCopyOfThePiece()
	{
		WearState wear = new WearState();
		wear.checked(new BarrowsCheck(BarrowsPiece.DHAROK_BODY, 17));
		assertEquals(Integer.valueOf(767), wear.charges(ItemID.BARROWS_DHAROK_BODY_100));
		assertEquals(Integer.valueOf(267), wear.charges(ItemID.BARROWS_DHAROK_BODY_50));
		assertNull(wear.charges(ItemID.BARROWS_VERAC_BODY_100));
		assertNull(wear.charges(ItemID.ABYSSAL_WHIP));
	}

	@Test
	public void aLostPointComesOffEachWornPieceOnly()
	{
		WearState wear = new WearState();
		wear.checked(new BarrowsCheck(BarrowsPiece.DHAROK_BODY, 17));
		wear.checked(new BarrowsCheck(BarrowsPiece.VERAC_LEGS, 20));
		wear.checked(new BarrowsCheck(BarrowsPiece.KARIL_BODY, 30));
		Set<BarrowsPiece> worn = EnumSet.of(BarrowsPiece.DHAROK_BODY, BarrowsPiece.VERAC_LEGS);

		assertTrue(wear.lose(worn));
		assertEquals(Integer.valueOf(766), wear.charges(ItemID.BARROWS_DHAROK_BODY_100));
		assertEquals(Integer.valueOf(769), wear.charges(ItemID.BARROWS_VERAC_LEGS_100));
		assertEquals(Integer.valueOf(780), wear.charges(ItemID.BARROWS_KARIL_BODY_100));
	}

	@Test
	public void aPieceDoesNotGoBelowNoPoints()
	{
		WearState wear = new WearState();
		wear.checked(new BarrowsCheck(BarrowsPiece.DHAROK_BODY, 0));
		assertFalse(wear.lose(Collections.singleton(BarrowsPiece.DHAROK_BODY)));
		assertEquals(Integer.valueOf(0), wear.charges(ItemID.BARROWS_DHAROK_BODY_25));
	}

	@Test
	public void aDegradeFillsTheNewQuarterWithOrWithoutACheck()
	{
		WearState wear = new WearState();
		wear.checked(new BarrowsCheck(BarrowsPiece.DHAROK_BODY, 1));
		wear.degraded(BarrowsPiece.DHAROK_BODY);
		wear.degraded(BarrowsPiece.VERAC_LEGS);
		assertEquals(Integer.valueOf(750), wear.charges(ItemID.BARROWS_DHAROK_BODY_75));
		assertEquals(Integer.valueOf(750), wear.charges(ItemID.BARROWS_VERAC_LEGS_75));
	}

	@Test
	public void eachAccountHasItsOwnPoints()
	{
		WearState wear = new WearState();
		assertNull(wear.accountChanged("first"));
		wear.checked(new BarrowsCheck(BarrowsPiece.DHAROK_BODY, 17));

		SavedWear saved = wear.accountChanged("second");
		assertNotNull(saved);
		assertEquals("first", saved.getAccount());
		assertEquals(Collections.singletonMap("DHAROK_BODY", 17), saved.getPoints());
		assertNull(wear.charges(ItemID.BARROWS_DHAROK_BODY_100));

		Map<String, Integer> late = new HashMap<>();
		late.put("DHAROK_BODY", 17);
		wear.loaded("first", late);
		assertNull(wear.charges(ItemID.BARROWS_DHAROK_BODY_100));

		Map<String, Integer> own = new HashMap<>();
		own.put("VERAC_LEGS", 20);
		own.put("NOT_A_PIECE", 5);
		wear.loaded("second", own);
		assertEquals(Integer.valueOf(770), wear.charges(ItemID.BARROWS_VERAC_LEGS_100));
		assertEquals(Collections.singletonMap("VERAC_LEGS", 20), wear.persisted().getPoints());
	}

	@Test
	public void aMessageGivesTheCountAndEachUseTakesOne()
	{
		WearState wear = new WearState();
		assertNull(wear.counted(ItemID.GIANTSOUL_AMULET_CHARGED));

		wear.read(new ChargeMessage(ChargedItem.GIANTSOUL_AMULET, 2));
		assertTrue(wear.used(ChargedItem.GIANTSOUL_AMULET));
		assertEquals(Integer.valueOf(1), wear.counted(ItemID.GIANTSOUL_AMULET_CHARGED));
		assertNull(wear.counted(ItemID.CHRONICLE));
	}

	@Test
	public void aUseDoesNotGoBelowNoCharges()
	{
		WearState wear = new WearState();
		wear.read(new ChargeMessage(ChargedItem.GIANTSOUL_AMULET, 0));
		assertFalse(wear.used(ChargedItem.GIANTSOUL_AMULET));
		assertEquals(Integer.valueOf(0), wear.counted(ItemID.GIANTSOUL_AMULET_CHARGED));
	}

	@Test
	public void eachAccountHasItsOwnCounts()
	{
		WearState wear = new WearState();
		wear.accountChanged("first");
		wear.read(new ChargeMessage(ChargedItem.CHRONICLE, 523));

		SavedWear saved = wear.accountChanged("second");
		assertEquals(Collections.singletonMap("CHRONICLE", 523), saved.getCharges());
		assertNull(wear.counted(ItemID.CHRONICLE));

		wear.loadedCharges("first", Collections.singletonMap("CHRONICLE", 523));
		assertNull(wear.counted(ItemID.CHRONICLE));

		Map<String, Integer> own = new HashMap<>();
		own.put("GIANTSOUL_AMULET", 40);
		own.put("NOT_AN_ITEM", 5);
		wear.loadedCharges("second", own);
		assertEquals(Integer.valueOf(40), wear.counted(ItemID.GIANTSOUL_AMULET_CHARGED));
		assertEquals(Collections.singletonMap("GIANTSOUL_AMULET", 40), wear.persisted().getCharges());
	}
}
