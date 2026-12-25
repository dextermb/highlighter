package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterGroup;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.Place;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryStyles
{
	public interface Values
	{
		ItemValues of(int id, int quantity, Place place);
	}

	private static final int LIMIT = 2048;

	private final FilterEngine engine;
	private final Values values;
	private final Map<Place, Map<Long, Display>> kept = new EnumMap<>(Place.class);
	private int size;
	private List<FilterGroup> groups = Collections.emptyList();

	public InventoryStyles(FilterEngine engine, Values values)
	{
		this.engine = engine;
		this.values = values;
	}

	public void setGroups(List<FilterGroup> groups)
	{
		this.groups = groups;
		clear();
	}

	public void clear()
	{
		kept.clear();
		size = 0;
	}

	public Display display(int id, int quantity, Place place)
	{
		long key = ((long) id << 32) | (quantity & 0xFFFFFFFFL);
		Display display = kept.computeIfAbsent(place, unused -> new HashMap<>()).get(key);
		if (display == null)
		{
			if (size >= LIMIT)
			{
				clear();
			}
			display = engine.applyGroups(groups, values.of(id, quantity, place));
			kept.computeIfAbsent(place, unused -> new HashMap<>()).put(key, display);
			size++;
		}
		return display;
	}
}
