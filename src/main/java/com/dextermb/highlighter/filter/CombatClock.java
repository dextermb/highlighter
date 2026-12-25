package com.dextermb.highlighter.filter;

public class CombatClock
{
	public enum Phase
	{
		OUT,
		STARTED,
		IN
	}

	private static final int WINDOW = 16;

	private int lastAttack = Integer.MIN_VALUE / 2;
	private boolean in;

	public void attacked(int tick)
	{
		lastAttack = tick;
	}

	public Phase tick(int tick)
	{
		boolean was = in;
		in = tick - lastAttack <= WINDOW;
		if (!in)
		{
			return Phase.OUT;
		}
		return was ? Phase.IN : Phase.STARTED;
	}
}
