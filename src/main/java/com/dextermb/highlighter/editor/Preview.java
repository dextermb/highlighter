package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.Countdown;
import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.Hide;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.LoadResult;
import com.dextermb.highlighter.filter.NpcValues;
import com.dextermb.highlighter.filter.Place;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import lombok.Value;

public final class Preview
{
	private Preview()
	{
	}

	@Value
	public static class Line
	{
		String stack;
		String styles;
		Color colour;
		boolean error;
	}

	public static List<Line> lines(FilterLoader loader, FilterEngine engine, String json, List<ItemValues> stacks,
		List<NpcValues> npcs)
	{
		List<Line> lines = lines(loader, engine, json, stacks);
		if (!lines.isEmpty() && lines.get(0).isError())
		{
			return lines;
		}
		LoadResult result = loader.load(json);
		for (NpcValues npc : npcs)
		{
			Display display = engine.apply(Collections.singletonList(result.getFilter()), npc);
			String name = npc.getName() == null ? "NPC " + npc.getId() : npc.getName();
			if (npc.getLevel() > 0)
			{
				name += ", level " + npc.getLevel();
			}
			lines.add(new Line(name + " (NPC)", describe(display), null, false));
		}
		return lines;
	}

	public static List<Line> lines(FilterLoader loader, FilterEngine engine, String json, List<ItemValues> stacks)
	{
		LoadResult result = loader.load(json);
		List<Line> lines = new ArrayList<>();
		if (!result.getErrors().isEmpty())
		{
			for (String error : result.getErrors())
			{
				lines.add(new Line("Error", error, null, true));
			}
			return lines;
		}
		for (ItemValues stack : stacks)
		{
			Display display = engine.apply(Collections.singletonList(result.getFilter()), stack);
			String name = stack.getQuantity() > 1 ? stack.getName() + " x" + stack.getQuantity() : stack.getName();
			if (stack.getPlace() == Place.INVENTORY)
			{
				name += " (inventory)";
			}
			if (!engine.sees(result.getFilter(), stack))
			{
				lines.add(new Line(name, "hidden by the ownership setting", null, false));
				continue;
			}
			lines.add(new Line(name, describe(display), display.getTextColour(), false));
		}
		return lines;
	}

	public static List<String> run(FilterLoader loader, FilterEngine engine, String json, List<ItemValues> stacks)
	{
		List<String> text = new ArrayList<>();
		for (Line line : lines(loader, engine, json, stacks))
		{
			text.add(line.isError() ? "Error: " + line.getStyles() : line.getStack() + ": " + line.getStyles());
		}
		return text;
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
		Countdown countdown = display.getCountdown();
		if (countdown != null)
		{
			parts.add("countdown " + countdown.getShow().name().toLowerCase(Locale.ROOT)
				+ " at " + countdown.getPosition().name().toLowerCase(Locale.ROOT) + " " + hex(countdown.getColour()));
		}
		if (display.getSound() != null)
		{
			parts.add("sound " + display.getSound().getId() + " at " + display.getSound().getPercent() + "%");
		}
		if (display.getNotification() != null)
		{
			parts.add("notification '" + display.getNotification() + "'");
		}
		if (display.isDeprioritised())
		{
			parts.add("menu down");
		}
		if (display.getMenuPriority() != null)
		{
			parts.add("menu up " + display.getMenuPriority());
		}
		if (display.getMenuTextColour() != null)
		{
			parts.add("menu text " + hex(display.getMenuTextColour()));
		}
		if (display.getInventoryOutline() != null)
		{
			parts.add("inventory outline " + hex(display.getInventoryOutline()));
		}
		if (display.getInventoryLabel() != null)
		{
			parts.add("inventory label '" + display.getInventoryLabel().getText() + "'");
		}
		if (display.getNpcOutline() != null)
		{
			parts.add("NPC outline " + hex(display.getNpcOutline().getColour()) + " " + display.getNpcOutline().getWidth() + "px");
		}
		if (display.getNpcTile() != null)
		{
			parts.add("NPC tile " + hex(display.getNpcTile().getOutlineColour()) + " "
				+ display.getNpcTile().getShape().name().toLowerCase(Locale.ROOT).replace('_', ' '));
		}
		if (display.isNpcHidden())
		{
			parts.add("hide NPC");
		}
		return parts.isEmpty() ? "no style" : String.join(", ", parts);
	}

	private static String hex(Color colour)
	{
		return String.format("#%02X%02X%02X", colour.getRed(), colour.getGreen(), colour.getBlue());
	}
}
