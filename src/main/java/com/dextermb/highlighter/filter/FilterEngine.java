package com.dextermb.highlighter.filter;

import java.util.List;

public class FilterEngine
{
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
