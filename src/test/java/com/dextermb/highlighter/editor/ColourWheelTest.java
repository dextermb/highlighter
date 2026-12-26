package com.dextermb.highlighter.editor;

import java.awt.geom.Point2D;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class ColourWheelTest
{
	private static final double CLOSE = 1e-4;

	@Test
	public void theRightEdgeOfTheWheelIsFullRed()
	{
		float[] hs = ColourWheel.hueAndSaturation(80, 0, 80);
		assertEquals(0, hs[0], CLOSE);
		assertEquals(1, hs[1], CLOSE);
	}

	@Test
	public void theHueGoesCounterClockwiseSoBelowTheCentreIsThreeQuarters()
	{
		float[] hs = ColourWheel.hueAndSaturation(0, 40, 80);
		assertEquals(0.75, hs[0], CLOSE);
		assertEquals(0.5, hs[1], CLOSE);
	}

	@Test
	public void aDragPastTheEdgeStaysAtFullSaturation()
	{
		float[] hs = ColourWheel.hueAndSaturation(-300, 0, 80);
		assertEquals(0.5, hs[0], CLOSE);
		assertEquals(1, hs[1], CLOSE);
	}

	@Test
	public void fullGreenIsAtTheUpperLeftOfTheEdge()
	{
		Point2D at = ColourWheel.point(1f / 3, 1, 80);
		assertEquals(-40, at.getX(), CLOSE);
		assertEquals(-69.282, at.getY(), 1e-3);
	}
}
