package com.dextermb.highlighter.filter;

import net.runelite.api.coords.WorldPoint;

public class TeleportUse
{
	private static final int JUMP = 20;
	private static final int WAIT = 20;

	private ChargedItem pending;
	private int clickTick;

	public void clicked(ChargedItem item, int tick)
	{
		pending = item;
		clickTick = tick;
	}

	public ChargedItem moved(WorldPoint from, WorldPoint to, int tick)
	{
		if (pending != null && tick - clickTick > WAIT)
		{
			pending = null;
		}
		if (from == null || to == null || from.getPlane() == to.getPlane() && from.distanceTo2D(to) <= JUMP)
		{
			return null;
		}
		ChargedItem used = pending;
		pending = null;
		return used;
	}
}
