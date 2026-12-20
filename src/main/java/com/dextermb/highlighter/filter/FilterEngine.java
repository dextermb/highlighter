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

	public Display apply(List<Filter> filters, ItemValues item)
	{
		Display display = new Display();
		for (Filter filter : filters)
		{
			if (filter.style(item, display) && filter.stops())
			{
				break;
			}
		}
		return display;
	}
}
