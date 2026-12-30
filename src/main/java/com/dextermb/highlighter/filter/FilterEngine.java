package com.dextermb.highlighter.filter;

import java.util.List;
import java.util.function.Predicate;

public class FilterEngine
{
	private final ItemLookup lookup;
	private OwnershipRule rule;

	public FilterEngine()
	{
		this(ItemLookup.NONE);
	}

	public FilterEngine(ItemLookup lookup)
	{
		this(lookup, OwnershipRule.ANYONE);
	}

	public FilterEngine(ItemLookup lookup, OwnershipRule rule)
	{
		this.lookup = lookup;
		this.rule = rule;
	}

	public void setOwnershipRule(OwnershipRule rule)
	{
		this.rule = rule;
	}

	public void appeared(List<Filter> filters, ItemValues item)
	{
		for (Filter filter : filters)
		{
			if (sees(filter, item))
			{
				filter.appeared(item, lookup);
			}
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

	public Display applyGroups(List<FilterGroup> groups, NpcValues npc)
	{
		Display display = new Display();
		for (FilterGroup group : groups)
		{
			run(group.getFilters(), filter -> filter.style(npc, display, lookup));
		}
		return display;
	}

	public Display apply(List<Filter> filters, NpcValues npc)
	{
		Display display = new Display();
		run(filters, filter -> filter.style(npc, display, lookup));
		return display;
	}

	public boolean sees(Filter filter, ItemValues item)
	{
		return filter.readsOwnership() || rule.allows(item.getOwnership());
	}

	private void run(List<Filter> filters, ItemValues item, Display display)
	{
		run(filters, filter -> sees(filter, item) && filter.style(item, display, lookup));
	}

	private static void run(List<Filter> filters, Predicate<Filter> style)
	{
		for (Filter filter : filters)
		{
			if (style.test(filter) && filter.stops())
			{
				break;
			}
		}
	}
}
