package com.dextermb.highlighter.filter;

import java.util.Set;

public interface ItemLookup
{
	ItemLookup NONE = new ItemLookup()
	{
		@Override
		public long gePrice(int id)
		{
			return 0;
		}

		@Override
		public int haPrice(int id)
		{
			return 0;
		}

		@Override
		public boolean tradeable(int id)
		{
			return false;
		}
	};

	static ItemLookup snapshot(ItemLookup source, Set<Integer> ids)
	{
		return new LookupSnapshot(source, ids);
	}

	long gePrice(int id);

	int haPrice(int id);

	boolean tradeable(int id);
}
