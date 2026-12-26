package com.dextermb.highlighter.filter;

import java.util.List;

public class FilterEngine
{
	private final ItemLookup lookup;

	public FilterEngine()
	{
		this(ItemLookup.NONE);
	}

	public FilterEngine(ItemLookup lookup)
	{
		this.lookup = lookup;
	}

	public void appeared(List<Filter> filters, ItemValues item)
	{
		for (Filter filter : filters)
		{
			filter.appeared(item, lookup);
		}
	}

	public Display applyGroups(List<FilterGroup> groups, ItemValues item)
	{
		Display display = new Display();
		for (FilterGroup group : groups)
		{
			run(group.getFilters(), item, display);
		}
		return display;
	}

	public Display apply(List<Filter> filters, ItemValues item)
	{
		Display display = new Display();
		run(filters, item, display);
		return display;
	}

	private void run(List<Filter> filters, ItemValues item, Display display)
	{
		for (Filter filter : filters)
		{
			if (filter.style(item, display, lookup) && filter.stops())
			{
				break;
			}
		}
	}
}
