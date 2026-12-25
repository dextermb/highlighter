package com.dextermb.highlighter.tracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertNotNull;

import com.dextermb.highlighter.filter.BarrowsCheck;
import com.dextermb.highlighter.filter.BarrowsPiece;
import com.dextermb.highlighter.filter.CombatClock.Phase;
import java.util.Collections;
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
	public void aWornPieceLosesOnePointAtTheStartOfCombatAndOneForEachNinetyTicks()
	{
		WearState wear = new WearState();
		wear.checked(new BarrowsCheck(BarrowsPiece.DHAROK_BODY, 17));
		wear.checked(new BarrowsCheck(BarrowsPiece.VERAC_LEGS, 20));
		Set<BarrowsPiece> worn = Collections.singleton(BarrowsPiece.DHAROK_BODY);

		wear.tick(Phase.STARTED, worn);
		assertEquals(Integer.valueOf(766), wear.charges(ItemID.BARROWS_DHAROK_BODY_100));
		for (int i = 0; i < 88; i++)
		{
			wear.tick(Phase.IN, worn);
		}
		wear.tick(Phase.OUT, worn);
		assertEquals(Integer.valueOf(766), wear.charges(ItemID.BARROWS_DHAROK_BODY_100));
		wear.tick(Phase.IN, worn);
		assertEquals(Integer.valueOf(765), wear.charges(ItemID.BARROWS_DHAROK_BODY_100));
		assertEquals(Integer.valueOf(770), wear.charges(ItemID.BARROWS_VERAC_LEGS_100));
	}

	@Test
	public void aPieceDoesNotGoBelowNoPoints()
	{
		WearState wear = new WearState();
		wear.checked(new BarrowsCheck(BarrowsPiece.DHAROK_BODY, 0));
		wear.tick(Phase.STARTED, Collections.singleton(BarrowsPiece.DHAROK_BODY));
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
}
