package com.dextermb.highlighter.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public final class ItemNames
{
	private final Map<Integer, String> names;
	private final List<ItemName> items = new ArrayList<>();

	private ItemNames(Map<Integer, String> names)
	{
		this.names = names;
		names.forEach((id, name) -> items.add(new ItemName(id, name)));
	}

	public static ItemNames of(Map<Integer, String> names)
	{
		return new ItemNames(new TreeMap<>(names));
	}

	public String name(int id)
	{
		return names.get(id);
	}

	public List<ItemName> search(String query, int limit)
	{
		String text = query.trim().toLowerCase(Locale.ROOT);
		if (text.isEmpty())
		{
			return new ArrayList<>();
		}
		boolean digits = text.matches("\\d+");
		List<ItemName> exact = new ArrayList<>();
		List<ItemName> starts = new ArrayList<>();
		List<ItemName> holds = new ArrayList<>();
		for (Map.Entry<Integer, String> entry : names.entrySet())
		{
			String id = String.valueOf(entry.getKey());
			String name = entry.getValue().toLowerCase(Locale.ROOT);
			ItemName item = new ItemName(entry.getKey(), entry.getValue());
			if (digits && id.equals(text))
			{
				exact.add(item);
			}
			else if (digits ? id.startsWith(text) : name.startsWith(text))
			{
				starts.add(item);
			}
			else if (name.contains(text))
			{
				holds.add(item);
			}
		}
		exact.addAll(starts);
		exact.addAll(holds);
		return exact.subList(0, Math.min(limit, exact.size()));
	}

	public List<ItemName> all()
	{
		return Collections.unmodifiableList(items);
	}

	public int size()
	{
		return items.size();
	}

	public int position(int id)
	{
		int low = 0;
		int high = items.size() - 1;
		while (low <= high)
		{
			int middle = (low + high) >>> 1;
			int here = items.get(middle).getId();
			if (here == id)
			{
				return middle;
			}
			if (here < id)
			{
				low = middle + 1;
			}
			else
			{
				high = middle - 1;
			}
		}
		return -1;
	}
}
