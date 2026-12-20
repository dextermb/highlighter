package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class CountdownTextTest
{
	@Test
	public void secondsShowAsMinutesAndSecondsFromOneMinute()
	{
		assertEquals("3:00", CountdownText.text(CountdownShow.SECONDS, 300));
		assertEquals("1:00", CountdownText.text(CountdownShow.SECONDS, 100));
		assertEquals("1:05", CountdownText.text(CountdownShow.SECONDS, 108));
	}

	@Test
	public void secondsBelowOneMinuteShowWithAnS()
	{
		assertEquals("45s", CountdownText.text(CountdownShow.SECONDS, 75));
		assertEquals("59s", CountdownText.text(CountdownShow.SECONDS, 98));
		assertEquals("1s", CountdownText.text(CountdownShow.SECONDS, 1));
		assertEquals("0s", CountdownText.text(CountdownShow.SECONDS, 0));
	}

	@Test
	public void ticksShowAsTheNumberOfTicks()
	{
		assertEquals("195", CountdownText.text(CountdownShow.TICKS, 195));
		assertEquals("0", CountdownText.text(CountdownShow.TICKS, 0));
	}

	@Test
	public void thePieIsFullAtTheStartHalfAtHalfAndEmptyAtTheEnd()
	{
		assertEquals(1.0, CountdownText.progress(200, 200), 0.0);
		assertEquals(0.5, CountdownText.progress(100, 200), 0.0);
		assertEquals(0.0, CountdownText.progress(0, 200), 0.0);
	}

	@Test
	public void aTotalOfZeroGivesAnEmptyPie()
	{
		assertEquals(0.0, CountdownText.progress(0, 0), 0.0);
	}
}
