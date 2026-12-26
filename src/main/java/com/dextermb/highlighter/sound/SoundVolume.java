package com.dextermb.highlighter.sound;

public final class SoundVolume
{
	public static final int DEFAULT_PERCENT = 75;

	private SoundVolume()
	{
	}

	public static int toClient(int percent)
	{
		return Math.round(percent * 127 / 100f);
	}
}
