package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CombatClockTest
{
	@Test
	public void eachNinetiethTickInCombatIsDue()
	{
		CombatClock clock = new CombatClock();
		int due = 0;
		for (int tick = 1; tick <= 180; tick++)
		{
			if (tick % 5 == 1)
			{
				clock.attacked(tick);
			}
			if (clock.tick(tick))
			{
				due++;
				assertTrue(tick == 90 || tick == 180);
			}
		}
		assertEquals(2, due);
	}

	@Test
	public void theCountStopsAfterEightQuietTicksAndGoesOnAtTheNextFight()
	{
		CombatClock clock = new CombatClock();
		clock.attacked(1);
		for (int tick = 1; tick < 100; tick++)
		{
			assertFalse(clock.tick(tick));
		}
		for (int tick = 100; tick < 181; tick++)
		{
			clock.attacked(tick);
			assertFalse(clock.tick(tick));
		}
		clock.attacked(181);
		assertTrue(clock.tick(181));
	}
}
