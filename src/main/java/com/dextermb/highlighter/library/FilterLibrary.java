package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.Filter;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.LoadResult;
import com.google.gson.Gson;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FilterLibrary
{
	private static final String FILTERS = "filters";
	private static final String ORDER = "order.json";

	private final FileStore store;
	private final FilterLoader loader;
	private final Gson gson;
	private FileStamp orderStamp;
	private final List<String> order = new ArrayList<>();
	private final Map<String, Boolean> enabled = new HashMap<>();
	private final Map<String, Filter> filters = new HashMap<>();
	private final Map<String, List<String>> errors = new HashMap<>();
	private final Map<String, FileStamp> stamps = new HashMap<>();

	public FilterLibrary(FileStore store, FilterLoader loader, Gson gson)
	{
		this.store = store;
		this.loader = loader;
		this.gson = gson;
	}

	public boolean poll()
	{
		boolean changed = false;
		List<String> names;
		try
		{
			names = store.list(FILTERS);
		}
		catch (IOException e)
		{
			return false;
		}
		changed |= readOrder();
		for (String name : names)
		{
			FileStamp stamp = stamp(FILTERS + "/" + name);
			if (stamp != null && !stamp.equals(stamps.get(name)))
			{
				stamps.put(name, stamp);
				load(name);
				changed = true;
			}
		}
		for (String gone : new ArrayList<>(stamps.keySet()))
		{
			if (!names.contains(gone))
			{
				stamps.remove(gone);
				filters.remove(gone);
				errors.remove(gone);
				changed = true;
			}
		}
		order.retainAll(names);
		for (String name : names)
		{
			if (!order.contains(name))
			{
				order.add(name);
				enabled.put(name, true);
			}
		}
		return changed;
	}

	public List<String> save(String file, String json) throws IOException
	{
		String path = FILTERS + "/" + file;
		store.write(path, json);
		stamps.put(file, store.stamp(path));
		load(file);
		if (!order.contains(file))
		{
			order.add(file);
			enabled.put(file, true);
			writeOrder();
		}
		return errors.get(file);
	}

	public SaveResult trySave(String file, String json)
	{
		try
		{
			return SaveResult.written(save(file, json));
		}
		catch (IOException e)
		{
			return SaveResult.failed(e.getMessage());
		}
	}

	public void delete(String file) throws IOException
	{
		store.delete(FILTERS + "/" + file);
		stamps.remove(file);
		filters.remove(file);
		errors.remove(file);
		enabled.remove(file);
		if (order.remove(file))
		{
			writeOrder();
		}
	}

	public void setOrder(List<String> files) throws IOException
	{
		List<String> known = new ArrayList<>(files);
		known.retainAll(order);
		for (String name : order)
		{
			if (!known.contains(name))
			{
				known.add(name);
			}
		}
		order.clear();
		order.addAll(known);
		writeOrder();
	}

	public void move(String file, int places) throws IOException
	{
		int from = order.indexOf(file);
		int to = from + places;
		if (from < 0 || to < 0 || to >= order.size())
		{
			return;
		}
		order.add(to, order.remove(from));
		writeOrder();
	}

	public void setEnabled(String file, boolean on) throws IOException
	{
		if (order.contains(file))
		{
			enabled.put(file, on);
			writeOrder();
		}
	}

	private void writeOrder() throws IOException
	{
		List<OrderEntry> entries = new ArrayList<>();
		for (String name : order)
		{
			entries.add(new OrderEntry(name, enabled.get(name)));
		}
		store.write(ORDER, OrderFile.write(gson, entries));
		orderStamp = store.stamp(ORDER);
	}

	private boolean readOrder()
	{
		FileStamp stamp;
		String json;
		try
		{
			stamp = store.stamp(ORDER);
			if (stamp == null || stamp.equals(orderStamp))
			{
				return false;
			}
			json = store.read(ORDER);
		}
		catch (IOException e)
		{
			return false;
		}
		orderStamp = stamp;
		order.clear();
		for (OrderEntry entry : OrderFile.read(gson, json))
		{
			order.add(entry.getFile());
			enabled.put(entry.getFile(), entry.isEnabled());
		}
		return true;
	}

	private FileStamp stamp(String path)
	{
		try
		{
			return store.stamp(path);
		}
		catch (IOException e)
		{
			return null;
		}
	}

	private void load(String name)
	{
		try
		{
			LoadResult result = loader.load(store.read(FILTERS + "/" + name));
			errors.put(name, result.getErrors());
			if (result.getErrors().isEmpty())
			{
				filters.put(name, result.getFilter());
			}
		}
		catch (IOException e)
		{
			errors.put(name, Collections.singletonList("The file cannot be read: " + e.getMessage()));
		}
	}

	public List<LibraryEntry> entries()
	{
		List<LibraryEntry> entries = new ArrayList<>();
		for (String name : order)
		{
			entries.add(new LibraryEntry(name, enabled.get(name), filters.get(name), errors.get(name)));
		}
		return entries;
	}

	public List<Filter> enabledFilters()
	{
		List<Filter> running = new ArrayList<>();
		for (String name : order)
		{
			if (enabled.get(name) && filters.containsKey(name))
			{
				running.add(filters.get(name));
			}
		}
		return running;
	}
}
