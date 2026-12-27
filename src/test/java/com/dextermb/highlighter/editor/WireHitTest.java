package com.dextermb.highlighter.editor;

import java.awt.Point;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class WireHitTest
{
	private final Wire flat = new Wire("a", "b", "text");
	private final Wire low = new Wire("c", "d", "text");

	private Map<Wire, Point[]> ends()
	{
		Map<Wire, Point[]> ends = new LinkedHashMap<>();
		ends.put(flat, new Point[]{new Point(0, 0), new Point(200, 0)});
		ends.put(low, new Point[]{new Point(0, 40), new Point(200, 40)});
		return ends;
	}

	@Test
	public void aPointNearAWireHitsThatWire()
	{
		assertEquals(flat, WireHit.at(ends(), new Point(100, 4), 6));
		assertEquals(low, WireHit.at(ends(), new Point(100, 37), 6));
	}

	@Test
	public void aPointFarFromEachWireHitsNothing()
	{
		assertEquals(null, WireHit.at(ends(), new Point(100, 20), 6));
	}

	@Test
	public void theMiddleOfAWireIsHalfWayAlongItsCurve()
	{
		assertEquals(new Point(100, 50), WireHit.middle(new Point(0, 0), new Point(200, 100)));
	}
}
