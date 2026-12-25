package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CombatClockTest
{
	@Test
	public void combatStartsWithAnAttackAndEndsAfterSixteenQuietTicks()
	{
		CombatClock clock = new CombatClock();
		assertEquals(CombatClock.Phase.OUT, clock.tick(10));
		clock.attacked(11);
		assertEquals(CombatClock.Phase.STARTED, clock.tick(11));
		assertEquals(CombatClock.Phase.IN, clock.tick(12));
		assertEquals(CombatClock.Phase.IN, clock.tick(27));
		assertEquals(CombatClock.Phase.OUT, clock.tick(28));
	}

	@Test
	public void anotherAttackKeepsCombatGoing()
	{
		CombatClock clock = new CombatClock();
		clock.attacked(1);
		clock.tick(1);
		clock.attacked(15);
		assertEquals(CombatClock.Phase.IN, clock.tick(15));
		assertEquals(CombatClock.Phase.IN, clock.tick(31));
		assertEquals(CombatClock.Phase.OUT, clock.tick(32));
		clock.attacked(40);
		assertEquals(CombatClock.Phase.STARTED, clock.tick(40));
	}
}
