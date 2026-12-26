package com.dextermb.highlighter.filter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class LookupSnapshot implements ItemLookup
{
	private final Map<Integer, Long> gePrices = new HashMap<>();
	private final Map<Integer, Integer> haPrices = new HashMap<>();
	private final Set<Integer> tradeable = new HashSet<>();

	LookupSnapshot(ItemLookup source, Set<Integer> ids)
	{
		for (int id : ids)
		{
			gePrices.put(id, source.gePrice(id));
			haPrices.put(id, source.haPrice(id));
			if (source.tradeable(id))
			{
				tradeable.add(id);
			}
		}
	}

	@Override
	public long gePrice(int id)
	{
		return gePrices.getOrDefault(id, 0L);
	}

	@Override
	public int haPrice(int id)
	{
		return haPrices.getOrDefault(id, 0);
	}

	@Override
	public boolean tradeable(int id)
	{
		return tradeable.contains(id);
	}
}
