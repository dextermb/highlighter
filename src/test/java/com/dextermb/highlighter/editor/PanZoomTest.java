package com.dextermb.highlighter.editor;

import java.awt.Dimension;
import java.awt.Point;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PanZoomTest
{
	private static final double CLOSE = 0.0001;

	@Test
	public void theZoomButtonsGoToTheNextTenPercent()
	{
		assertEquals(1.3, PanZoom.step(1.234, 1), CLOSE);
		assertEquals(1.2, PanZoom.step(1.234, -1), CLOSE);
		assertEquals(1.4, PanZoom.step(1.3, 1), CLOSE);
		assertEquals(1.2, PanZoom.step(1.3, -1), CLOSE);
		assertEquals(2.0, PanZoom.step(2.0, 1), CLOSE);
		assertEquals(0.5, PanZoom.step(0.5, -1), CLOSE);
	}

	@Test
	public void aZoomKeepsThePointUnderThePointerInPlace()
	{
		assertEquals(new Point(400, 300), PanZoom.anchor(new Point(100, 50), new Point(300, 250), 1, 2));
	}

	@Test
	public void aZoomOutNeverMovesTheViewPastTheTopLeftOfTheCanvas()
	{
		assertEquals(new Point(0, 0), PanZoom.anchor(new Point(0, 0), new Point(100, 100), 1, 0.5));
	}

	@Test
	public void aDragMovesTheGraphWithThePointer()
	{
		Dimension canvas = new Dimension(2000, 2000);
		Dimension viewport = new Dimension(600, 400);

		assertEquals(new Point(150, 80), PanZoom.pan(new Point(100, 100), new Point(500, 500), new Point(450, 520), canvas, viewport));
	}

	@Test
	public void aDragStopsAtTheEdgesOfTheCanvas()
	{
		Dimension canvas = new Dimension(1000, 800);
		Dimension viewport = new Dimension(600, 400);

		assertEquals(new Point(400, 0), PanZoom.pan(new Point(380, 10), new Point(500, 500), new Point(400, 600), canvas, viewport));
	}

	@Test
	public void theCanvasHasOneViewportOfRoomPastTheNodesSoASmallGraphCanPan()
	{
		assertEquals(new Dimension(2000, 1400), PanZoom.area(new Dimension(700, 500), 2, new Dimension(600, 400)));
	}
}
