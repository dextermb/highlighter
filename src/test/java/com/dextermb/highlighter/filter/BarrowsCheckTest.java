package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class BarrowsCheckTest
{
	@Test
	public void aCheckGivesThePieceAndThePointsLeftInItsQuarter()
	{
		assertEquals(new BarrowsCheck(BarrowsPiece.DHAROK_BODY, 17),
			BarrowsCheck.parse("Dharok's platebody 100", "Dharok's body: 7% remaining until the next degradation."));
		assertEquals(new BarrowsCheck(BarrowsPiece.VERAC_LEGS, 250),
			BarrowsCheck.parse("Verac's plateskirt 75", "Verac's skirt: 100% remaining until the next degradation."));
		assertEquals(new BarrowsCheck(BarrowsPiece.KARIL_LEGS, 95),
			BarrowsCheck.parse("Karil's leatherskirt 100", "Karil's skirt: 38% remaining until the next degradation."));
		assertEquals(new BarrowsCheck(BarrowsPiece.GUTHAN_LEGS, 0),
			BarrowsCheck.parse("Guthan's chainskirt 25", "Guthan's skirt: 0% remaining until the next degradation."));
	}

	@Test
	public void theClickTargetTellsAnEchoPieceApart()
	{
		assertEquals(new BarrowsCheck(BarrowsPiece.AHRIM_LEGS_ORNAMENT, 125),
			BarrowsCheck.parse("Echo ahrim's robeskirt 50", "Ahrim's skirt: 50% remaining until the next degradation."));
		assertEquals(new BarrowsCheck(BarrowsPiece.AHRIM_LEGS, 125),
			BarrowsCheck.parse("Ahrim's robeskirt 50", "Ahrim's skirt: 50% remaining until the next degradation."));
	}

	@Test
	public void anotherTargetOrMessageGivesNothing()
	{
		assertNull(BarrowsCheck.parse("Rune gloves", "Dharok's body: 7% remaining until the next degradation."));
		assertNull(BarrowsCheck.parse("Dharok's platebody 100", "You pick the woman's pocket."));
		assertNull(BarrowsCheck.parse("Dharok's platebody 100", "Dharok's body: 101% remaining until the next degradation."));
		assertNull(BarrowsCheck.parse(null, "Dharok's body: 7% remaining until the next degradation."));
	}
}
