package com.dextermb.highlighter.tracker;

public final class Despawn
{
	public static final int NO_TIMER = -1;

	private Despawn()
	{
	}

	public static int tick(int despawnTime, boolean owned, int currentTick)
	{
		if (despawnTime <= currentTick)
		{
			return NO_TIMER;
		}
		return owned ? despawnTime - 1 : despawnTime;
	}
}
