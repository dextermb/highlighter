package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.Hide;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.LoadResult;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Preview
{
	private Preview()
	{
	}

	public static List<String> run(FilterLoader loader, FilterEngine engine, String json, List<ItemValues> stacks)
	{
		LoadResult result = loader.load(json);
		List<String> lines = new ArrayList<>();
		if (!result.getErrors().isEmpty())
		{
			for (String error : result.getErrors())
			{
				lines.add("Error: " + error);
			}
			return lines;
		}
		for (ItemValues stack : stacks)
		{
			Display display = engine.apply(Collections.singletonList(result.getFilter()), stack);
			String name = stack.getQuantity() > 1 ? stack.getName() + " x" + stack.getQuantity() : stack.getName();
			lines.add(name + ": " + describe(display));
		}
		return lines;
	}

	private static String describe(Display display)
	{
		List<String> parts = new ArrayList<>();
		if (display.getTextColour() != null)
		{
			parts.add("text colour " + hex(display.getTextColour()));
		}
		if (display.getTextBackground() != null)
		{
			parts.add("background " + hex(display.getTextBackground()));
		}
		if (display.getBorder() != null)
		{
			parts.add("border " + hex(display.getBorder().getColour()) + " " + display.getBorder().getWidth() + "px");
		}
		if (display.getGroundMarker() != null)
		{
			parts.add("ground marker");
		}
		if (display.getLabel() != null)
		{
			parts.add("label '" + display.getLabel() + "'");
		}
		if (display.getHide() != null)
		{
			parts.add(display.getHide() == Hide.LABEL ? "hide label" : "hide label and beam");
		}
		if (display.getLootBeam() != null)
		{
			parts.add("loot beam " + hex(display.getLootBeam()));
		}
		if (display.isIcon())
		{
			parts.add("icon");
		}
		if (display.getSound() != null)
		{
			parts.add("sound " + display.getSound());
		}
		if (display.getNotification() != null)
		{
			parts.add("notification '" + display.getNotification() + "'");
		}
		if (display.isDeprioritised())
		{
			parts.add("menu down");
		}
		return parts.isEmpty() ? "no style" : String.join(", ", parts);
	}

	private static String hex(Color colour)
	{
		return String.format("#%02X%02X%02X", colour.getRed(), colour.getGreen(), colour.getBlue());
	}
}
