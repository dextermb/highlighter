package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterGroup;
import com.dextermb.highlighter.filter.ItemValues;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

public class InventoryStyles
{
	private static final int LIMIT = 2048;

	private final FilterEngine engine;
	private final BiFunction<Integer, Integer, ItemValues> values;
	private final Map<Long, Display> kept = new HashMap<>();
	private List<FilterGroup> groups = Collections.emptyList();

	public InventoryStyles(FilterEngine engine, BiFunction<Integer, Integer, ItemValues> values)
	{
		this.engine = engine;
		this.values = values;
	}

	public void setGroups(List<FilterGroup> groups)
	{
		this.groups = groups;
		kept.clear();
	}

	public void clear()
	{
		kept.clear();
	}

	public Display display(int id, int quantity)
	{
		long key = ((long) id << 32) | (quantity & 0xFFFFFFFFL);
		Display display = kept.get(key);
		if (display == null)
		{
			if (kept.size() >= LIMIT)
			{
				kept.clear();
			}
			display = engine.applyGroups(groups, values.apply(id, quantity));
			kept.put(key, display);
		}
		return display;
	}
}
