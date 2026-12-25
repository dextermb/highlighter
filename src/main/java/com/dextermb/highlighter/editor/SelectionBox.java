package com.dextermb.highlighter.editor;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

final class SelectionBox
{
	private SelectionBox()
	{
	}

	static Rectangle of(Point a, Point b)
	{
		return new Rectangle(Math.min(a.x, b.x), Math.min(a.y, b.y), Math.abs(a.x - b.x), Math.abs(a.y - b.y));
	}

	static Set<String> nodesIn(Map<String, Rectangle> bounds, Rectangle box)
	{
		Set<String> held = new LinkedHashSet<>();
		bounds.forEach((id, node) ->
		{
			if (box.contains(node))
			{
				held.add(id);
			}
		});
		return held;
	}
}
