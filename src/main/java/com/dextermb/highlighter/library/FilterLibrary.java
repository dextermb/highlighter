package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.Filter;
import com.dextermb.highlighter.filter.FilterGroup;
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
	private static final String UNNAMED_GROUP = "Group";
	private static final String NEW_GROUP = "New group";

	private final FileStore store;
	private final FilterLoader loader;
	private final Gson gson;
	private FileStamp orderStamp;
	private final List<Group> groups = new ArrayList<>();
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
		for (Group group : groups)
		{
			group.files.retainAll(names);
		}
		for (String name : names)
		{
			if (groupOf(name) == null)
			{
				lastGroup().files.add(name);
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
		if (groupOf(file) == null)
		{
			lastGroup().files.add(file);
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
		Group group = groupOf(file);
		if (group != null)
		{
			group.files.remove(file);
			writeOrder();
		}
	}

	public void setOrder(List<String> files) throws IOException
	{
		for (Group group : groups)
		{
			List<String> known = new ArrayList<>(files);
			known.retainAll(group.files);
			for (String name : group.files)
			{
				if (!known.contains(name))
				{
					known.add(name);
				}
			}
			group.files.clear();
			group.files.addAll(known);
		}
		writeOrder();
	}

	public String newGroup() throws IOException
	{
		lastGroup();
		String name = GroupNames.free(NEW_GROUP, groupNames());
		groups.add(new Group(name, false));
		writeOrder();
		return name;
	}

	public String renameGroup(String name, String wanted) throws IOException
	{
		Group group = group(name);
		if (group == null)
		{
			return null;
		}
		List<String> others = groupNames();
		others.remove(name);
		String problem = GroupNames.problem(wanted, others);
		if (problem != null)
		{
			return problem;
		}
		group.name = wanted.trim();
		writeOrder();
		return null;
	}

	public void moveGroup(String name, int places) throws IOException
	{
		Group group = group(name);
		if (group == null)
		{
			return;
		}
		int to = groups.indexOf(group) + places;
		if (to < 0 || to >= groups.size())
		{
			return;
		}
		groups.remove(group);
		groups.add(to, group);
		writeOrder();
	}

	public void deleteGroup(String name) throws IOException
	{
		Group group = group(name);
		if (group == null || groups.size() == 1)
		{
			return;
		}
		int index = groups.indexOf(group);
		if (index > 0)
		{
			groups.get(index - 1).files.addAll(group.files);
		}
		else
		{
			groups.get(1).files.addAll(0, group.files);
		}
		groups.remove(group);
		writeOrder();
	}

	public void setCollapsed(String name, boolean collapsed) throws IOException
	{
		Group group = group(name);
		if (group != null)
		{
			group.collapsed = collapsed;
			writeOrder();
		}
	}

	public void moveFilter(String file, String groupName, int index) throws IOException
	{
		Group from = groupOf(file);
		Group to = group(groupName);
		if (from == null || to == null)
		{
			return;
		}
		from.files.remove(file);
		to.files.add(Math.max(0, Math.min(index, to.files.size())), file);
		writeOrder();
	}

	private Group group(String name)
	{
		for (Group group : groups)
		{
			if (group.name.equals(name))
			{
				return group;
			}
		}
		return null;
	}

	private List<String> groupNames()
	{
		List<String> names = new ArrayList<>();
		for (Group group : groups)
		{
			names.add(group.name);
		}
		return names;
	}

	public void setEnabled(String file, boolean on) throws IOException
	{
		if (groupOf(file) != null)
		{
			enabled.put(file, on);
			writeOrder();
		}
	}

	private void writeOrder() throws IOException
	{
		List<OrderGroup> written = new ArrayList<>();
		for (Group group : groups)
		{
			List<OrderEntry> entries = new ArrayList<>();
			for (String name : group.files)
			{
				entries.add(new OrderEntry(name, enabled.get(name)));
			}
			written.add(new OrderGroup(group.name, group.collapsed, entries));
		}
		store.write(ORDER, OrderFile.write(gson, written));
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
		groups.clear();
		List<String> names = new ArrayList<>();
		for (OrderGroup read : OrderFile.readGroups(gson, json))
		{
			String name = GroupNames.problem(read.getName(), names) == null ? read.getName().trim() : GroupNames.free(UNNAMED_GROUP, names);
			names.add(name);
			Group group = new Group(name, read.isCollapsed());
			groups.add(group);
			for (OrderEntry entry : read.getFilters())
			{
				if (groupOf(entry.getFile()) != null)
				{
					continue;
				}
				group.files.add(entry.getFile());
				enabled.put(entry.getFile(), entry.isEnabled());
			}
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
		for (String name : files())
		{
			entries.add(entry(name));
		}
		return entries;
	}

	public List<LibraryGroup> groups()
	{
		if (groups.isEmpty())
		{
			return Collections.singletonList(new LibraryGroup(OrderFile.DEFAULT_GROUP, false, Collections.emptyList()));
		}
		List<LibraryGroup> shown = new ArrayList<>();
		for (Group group : groups)
		{
			List<LibraryEntry> entries = new ArrayList<>();
			for (String name : group.files)
			{
				entries.add(entry(name));
			}
			shown.add(new LibraryGroup(group.name, group.collapsed, entries));
		}
		return shown;
	}

	private LibraryEntry entry(String name)
	{
		return new LibraryEntry(name, enabled.get(name), filters.get(name), errors.get(name));
	}

	private List<String> files()
	{
		List<String> files = new ArrayList<>();
		for (Group group : groups)
		{
			files.addAll(group.files);
		}
		return files;
	}

	private Group groupOf(String file)
	{
		for (Group group : groups)
		{
			if (group.files.contains(file))
			{
				return group;
			}
		}
		return null;
	}

	private Group lastGroup()
	{
		if (groups.isEmpty())
		{
			groups.add(new Group(OrderFile.DEFAULT_GROUP, false));
		}
		return groups.get(groups.size() - 1);
	}

	private static final class Group
	{
		private String name;
		private boolean collapsed;
		private final List<String> files = new ArrayList<>();

		private Group(String name, boolean collapsed)
		{
			this.name = name;
			this.collapsed = collapsed;
		}
	}

	public List<FilterGroup> enabledGroups()
	{
		List<FilterGroup> running = new ArrayList<>();
		for (Group group : groups)
		{
			running.add(new FilterGroup(group.name, enabled(group.files)));
		}
		return running;
	}

	private List<Filter> enabled(List<String> files)
	{
		List<Filter> running = new ArrayList<>();
		for (String name : files)
		{
			if (enabled.get(name) && filters.containsKey(name))
			{
				running.add(filters.get(name));
			}
		}
		return running;
	}

	public List<Filter> enabledFilters()
	{
		return enabled(files());
	}
}
