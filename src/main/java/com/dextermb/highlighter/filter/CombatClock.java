package com.dextermb.highlighter.filter;

public class CombatClock
{
	private static final int WINDOW = 8;
	private static final int TICKS_PER_POINT = 90;

	private int lastAttack = Integer.MIN_VALUE / 2;
	private int ticks;

	public void attacked(int tick)
	{
		lastAttack = tick;
	}

	public boolean tick(int tick)
	{
		if (tick - lastAttack >= WINDOW)
		{
			return false;
		}
		ticks = (ticks + 1) % TICKS_PER_POINT;
		return ticks == 0;
	}
}
