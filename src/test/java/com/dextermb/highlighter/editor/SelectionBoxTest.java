package com.dextermb.highlighter.editor;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class SelectionBoxTest
{
	@Test
	public void aDragInEachDirectionGivesTheSameBox()
	{
		Rectangle box = new Rectangle(10, 20, 30, 40);

		assertEquals(box, SelectionBox.of(new Point(10, 20), new Point(40, 60)));
		assertEquals(box, SelectionBox.of(new Point(40, 60), new Point(10, 20)));
		assertEquals(box, SelectionBox.of(new Point(40, 20), new Point(10, 60)));
		assertEquals(box, SelectionBox.of(new Point(10, 60), new Point(40, 20)));
	}

	@Test
	public void aNodeJoinsOnlyWhenTheBoxHoldsAllOfIt()
	{
		Map<String, Rectangle> bounds = new LinkedHashMap<>();
		bounds.put("inside", new Rectangle(20, 20, 50, 50));
		bounds.put("edge", new Rectangle(100, 20, 100, 50));
		bounds.put("touched", new Rectangle(180, 20, 50, 50));
		bounds.put("outside", new Rectangle(400, 400, 50, 50));

		assertEquals(new HashSet<>(Arrays.asList("inside", "edge")), SelectionBox.nodesIn(bounds, new Rectangle(0, 0, 200, 100)));
		assertEquals(Collections.emptySet(), SelectionBox.nodesIn(bounds, new Rectangle(30, 30, 5, 5)));
	}
}
