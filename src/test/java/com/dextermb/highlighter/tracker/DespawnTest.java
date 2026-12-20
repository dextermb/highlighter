package com.dextermb.highlighter.tracker;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class DespawnTest
{
	@Test
	public void anOwnedStackDespawnsOneTickBeforeItsDespawnTime()
	{
		assertEquals(584, Despawn.tick(585, true, 300));
	}

	@Test
	public void aStackWithNoOwnerDespawnsAtItsDespawnTime()
	{
		assertEquals(1742, Despawn.tick(1742, false, 1700));
	}

	@Test
	public void aDespawnTimeThatIsNotInTheFutureMeansNoTimer()
	{
		assertEquals(Despawn.NO_TIMER, Despawn.tick(40, false, 40));
		assertEquals(Despawn.NO_TIMER, Despawn.tick(39, false, 120));
	}
}
