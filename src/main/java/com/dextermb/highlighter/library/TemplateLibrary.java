package com.dextermb.highlighter.library;

import com.dextermb.highlighter.template.TemplateLoad;
import com.dextermb.highlighter.template.TemplateLoader;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TemplateLibrary
{
	static final String TEMPLATES = "templates";

	private final FileStore store;
	private final Gson gson;
	private final TemplateLoader loader;
	private final Map<String, TemplateEntry> entries = new HashMap<>();
	private final Map<String, FileStamp> stamps = new HashMap<>();

	public TemplateLibrary(FileStore store, Gson gson)
	{
		this.store = store;
		this.gson = gson;
		this.loader = new TemplateLoader(gson);
	}

	public boolean poll()
	{
		List<String> names;
		try
		{
			names = store.list(TEMPLATES);
		}
		catch (IOException e)
		{
			return false;
		}
		boolean changed = false;
		for (String name : names)
		{
			if (!name.endsWith(".json"))
			{
				continue;
			}
			try
			{
				FileStamp stamp = store.stamp(TEMPLATES + "/" + name);
				if (stamp != null && !stamp.equals(stamps.get(name)))
				{
					stamps.put(name, stamp);
					entries.put(name, entry(name, store.read(TEMPLATES + "/" + name)));
					changed = true;
				}
			}
			catch (IOException e)
			{
				entries.put(name, new TemplateEntry(name, "", 0, "", Collections.singletonList("The file cannot be read: " + e.getMessage())));
				changed = true;
			}
		}
		for (String gone : new ArrayList<>(entries.keySet()))
		{
			if (!names.contains(gone))
			{
				entries.remove(gone);
				stamps.remove(gone);
				changed = true;
			}
		}
		return changed;
	}

	public String problem(String name, String exceptFile)
	{
		List<String> taken = new ArrayList<>();
		for (TemplateEntry entry : entries.values())
		{
			if (!entry.getFile().equals(exceptFile))
			{
				taken.add(entry.getName());
			}
		}
		return GroupNames.problem(name, taken, "template");
	}

	public String create(String name, JsonObject template) throws IOException
	{
		String file = FileNames.free(name.trim(), entries.keySet());
		JsonObject written = template.deepCopy();
		written.addProperty("name", name.trim());
		written.addProperty("version", 1);
		write(file, pretty(written));
		return file;
	}

	public String save(String file, String json) throws IOException
	{
		TemplateEntry old = entries.get(file);
		JsonObject written = gson.fromJson(json, JsonObject.class);
		written.addProperty("version", (old == null ? 0 : old.getVersion()) + 1);
		String text = pretty(written);
		write(file, text);
		return text;
	}

	public String rename(String file, String name) throws IOException
	{
		TemplateEntry old = entries.get(file);
		if (old == null)
		{
			return "The template does not exist.";
		}
		String problem = problem(name, file);
		if (problem != null)
		{
			return problem;
		}
		JsonObject written = gson.fromJson(old.getJson(), JsonObject.class);
		written.addProperty("name", name.trim());
		write(file, pretty(written));
		return null;
	}

	public void delete(String file) throws IOException
	{
		store.delete(TEMPLATES + "/" + file);
		entries.remove(file);
		stamps.remove(file);
	}

	public TemplateEntry entry(String file)
	{
		return entries.get(file);
	}

	private void write(String file, String json) throws IOException
	{
		store.write(TEMPLATES + "/" + file, json);
		stamps.put(file, store.stamp(TEMPLATES + "/" + file));
		entries.put(file, entry(file, json));
	}

	private TemplateEntry entry(String file, String json)
	{
		TemplateLoad load = loader.load(json);
		return new TemplateEntry(file, load.getName(), load.getVersion(), json, load.getErrors());
	}

	private String pretty(JsonObject json)
	{
		return gson.newBuilder().setPrettyPrinting().create().toJson(json);
	}

	public List<TemplateEntry> entries()
	{
		List<TemplateEntry> sorted = new ArrayList<>(entries.values());
		sorted.sort(Comparator.comparing((TemplateEntry entry) -> entry.getName().toLowerCase(Locale.ROOT)).thenComparing(TemplateEntry::getFile));
		return sorted;
	}
}
