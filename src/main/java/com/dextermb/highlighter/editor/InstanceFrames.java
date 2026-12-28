package com.dextermb.highlighter.editor;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.ToIntFunction;
import lombok.Value;

final class InstanceFrames
{
	@Value
	static class Frame
	{
		Rectangle frame;
		Rectangle tab;
		String label;
	}

	static final int MARGIN = 12;
	static final int TAB_HEIGHT = 24;
	static final int TAB_PAD = 10;
	static final int ICON = 14;
	static final int GAP = 6;

	private InstanceFrames()
	{
	}

	static Map<String, Frame> of(Map<String, Rectangle> bounds, Map<String, String> instances, Map<String, String> labels,
		ToIntFunction<String> measure)
	{
		Map<String, Rectangle> unions = new LinkedHashMap<>();
		for (Map.Entry<String, Rectangle> node : bounds.entrySet())
		{
			String instance = instances.get(node.getKey());
			if (instance != null)
			{
				Rectangle union = unions.get(instance);
				unions.put(instance, union == null ? new Rectangle(node.getValue()) : union.union(node.getValue()));
			}
		}
		Map<String, Frame> frames = new LinkedHashMap<>();
		for (Map.Entry<String, Rectangle> union : unions.entrySet())
		{
			Rectangle frame = new Rectangle(union.getValue());
			frame.grow(MARGIN, MARGIN);
			String label = labels.getOrDefault(union.getKey(), "");
			int width = TAB_PAD + ICON + GAP + measure.applyAsInt(label) + GAP - 2;
			frames.put(union.getKey(), new Frame(frame, new Rectangle(frame.x, frame.y - TAB_HEIGHT, width, TAB_HEIGHT), label));
		}
		return frames;
	}

	static String tabAt(Map<String, Frame> frames, Point point)
	{
		for (Map.Entry<String, Frame> frame : frames.entrySet())
		{
			if (frame.getValue().getTab().contains(point))
			{
				return frame.getKey();
			}
		}
		return null;
	}
}
