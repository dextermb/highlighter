package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.Hide;
import com.dextermb.highlighter.tracker.TrackedStack;
import java.awt.Color;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.JagexColor;
import net.runelite.api.Model;
import net.runelite.api.RuneLiteObject;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.gameval.AnimationID;

class Beams
{
	private static final int BEAM_MODEL = 5809;
	private static final short BEAM_COLOUR = 6371;

	private final Client client;
	private final Map<TileItem, RuneLiteObject> beams = new HashMap<>();
	private final Map<TileItem, Color> colours = new HashMap<>();

	Beams(Client client)
	{
		this.client = client;
	}

	void update(Iterable<TrackedStack<TileItem, Tile>> stacks)
	{
		Set<TileItem> wanted = new HashSet<>();
		for (TrackedStack<TileItem, Tile> stack : stacks)
		{
			Color colour = colour(stack.getDisplay());
			if (colour == null)
			{
				continue;
			}
			wanted.add(stack.getKey());
			if (colour.equals(colours.get(stack.getKey())))
			{
				continue;
			}
			remove(stack.getKey());
			RuneLiteObject beam = create(stack.getLocation(), colour);
			if (beam != null)
			{
				beams.put(stack.getKey(), beam);
				colours.put(stack.getKey(), colour);
			}
		}
		for (TileItem key : new HashSet<>(beams.keySet()))
		{
			if (!wanted.contains(key))
			{
				remove(key);
			}
		}
	}

	void clear()
	{
		for (TileItem key : new HashSet<>(beams.keySet()))
		{
			remove(key);
		}
	}

	private static Color colour(Display display)
	{
		return display.getHide() == Hide.LABEL_AND_BEAM ? null : display.getLootBeam();
	}

	private RuneLiteObject create(Tile tile, Color colour)
	{
		Model model = client.loadModel(BEAM_MODEL, new short[]{BEAM_COLOUR}, new short[]{JagexColor.rgbToHSL(colour.getRGB(), 1.0d)});
		if (model == null)
		{
			return null;
		}
		RuneLiteObject beam = client.createRuneLiteObject();
		beam.setModel(model);
		beam.setAnimation(client.loadAnimation(AnimationID.ENAKH_LIGHT_STREAMING));
		beam.setShouldLoop(true);
		beam.setLocation(tile.getLocalLocation(), tile.getPlane());
		beam.setActive(true);
		return beam;
	}

	private void remove(TileItem key)
	{
		RuneLiteObject beam = beams.remove(key);
		colours.remove(key);
		if (beam != null)
		{
			beam.setActive(false);
		}
	}
}
