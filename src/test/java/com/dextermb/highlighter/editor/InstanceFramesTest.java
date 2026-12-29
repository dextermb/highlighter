package com.dextermb.highlighter.editor;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public class InstanceFramesTest
{
	private Map<String, InstanceFrames.Frame> frames()
	{
		Map<String, Rectangle> bounds = new LinkedHashMap<>();
		bounds.put("price", new Rectangle(100, 100, 180, 60));
		bounds.put("big", new Rectangle(320, 140, 180, 90));
		bounds.put("plain", new Rectangle(700, 100, 180, 60));
		Map<String, String> instances = new LinkedHashMap<>();
		instances.put("price", "i1");
		instances.put("big", "i1");
		Map<String, String> labels = new LinkedHashMap<>();
		labels.put("i1", "Worth v2");
		return InstanceFrames.of(bounds, instances, labels, text -> text.length() * 7);
	}

	@Test
	public void aFrameHoldsEveryNodeOfTheInstanceWithAMarginAndItsTabSitsOnTheTopLeft()
	{
		InstanceFrames.Frame frame = frames().get("i1");

		assertEquals(new Rectangle(88, 88, 424, 154), frame.getFrame());
		assertEquals(new Rectangle(88, 64, 90, 24), frame.getTab());
		assertEquals("Worth v2", frame.getLabel());
		assertEquals(1, frames().size());
	}

	@Test
	public void aHitOnATabGivesItsInstanceAndAHitElsewhereGivesNone()
	{
		assertEquals("i1", InstanceFrames.tabAt(frames(), new Point(100, 70)));
		assertNull(InstanceFrames.tabAt(frames(), new Point(300, 70)));
		assertNull(InstanceFrames.tabAt(frames(), new Point(100, 120)));
	}
}
