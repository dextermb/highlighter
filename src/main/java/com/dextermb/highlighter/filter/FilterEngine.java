package com.dextermb.highlighter.filter;

import java.util.List;

public class FilterEngine
{
	public void appeared(List<Filter> filters, ItemValues item)
	{
		for (Filter filter : filters)
		{
			filter.appeared(item);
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

	private static void run(List<Filter> filters, ItemValues item, Display display)
	{
		for (Filter filter : filters)
		{
			if (filter.style(item, display) && filter.stops())
			{
				break;
			}
		}
	}
}
