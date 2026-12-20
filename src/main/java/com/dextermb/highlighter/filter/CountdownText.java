package com.dextermb.highlighter.filter;

import java.util.Locale;

public final class CountdownText
{
	private CountdownText()
	{
	}

	public static String text(CountdownShow show, int ticksLeft)
	{
		if (show == CountdownShow.TICKS)
		{
			return String.valueOf(ticksLeft);
		}
		int seconds = (ticksLeft * 3 + 4) / 5;
		if (seconds < 60)
		{
			return seconds + "s";
		}
		return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
	}

	public static double progress(int ticksLeft, int totalTicks)
	{
		if (totalTicks <= 0)
		{
			return 0;
		}
		return Math.max(0, Math.min(1, (double) ticksLeft / totalTicks));
	}
}
