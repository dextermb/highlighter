package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.template.Instances;
import com.dextermb.highlighter.template.TemplateUpdates;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class TemplatePublish
{
	private static final String FILTERS = "filters";

	private final FileStore store;
	private final FilterLibrary filters;
	private final TemplateLibrary templates;
	private final FilterLoader loader;
	private final Gson gson;

	public TemplatePublish(FileStore store, FilterLibrary filters, TemplateLibrary templates, FilterLoader loader, Gson gson)
	{
		this.store = store;
		this.filters = filters;
		this.templates = templates;
		this.loader = loader;
		this.gson = gson;
	}

	public Map<String, Integer> plan(String templateFile)
	{
		Map<String, Integer> plan = new LinkedHashMap<>();
		for (Map.Entry<String, JsonObject> filter : read().entrySet())
		{
			int count = TemplateUpdates.count(filter.getValue(), templateFile);
			if (count > 0)
			{
				plan.put(filter.getKey(), count);
			}
		}
		return plan;
	}

	public Published publish(String templateFile, String json, Set<String> skip) throws IOException
	{
		String text = templates.save(templateFile, json);
		JsonObject template = gson.fromJson(text, JsonObject.class);
		Map<String, String> written = new LinkedHashMap<>();
		List<String> refused = new ArrayList<>();
		for (Map.Entry<String, JsonObject> filter : read().entrySet())
		{
			if (skip.contains(filter.getKey()) || TemplateUpdates.apply(filter.getValue(), templateFile, template) == 0)
			{
				continue;
			}
			if (!write(filter.getKey(), filter.getValue(), written))
			{
				refused.add(filter.getKey());
			}
		}
		return new Published(text, written, refused);
	}

	public Map<String, String> delete(String templateFile, Set<String> skip) throws IOException
	{
		Map<String, String> written = new LinkedHashMap<>();
		for (Map.Entry<String, JsonObject> filter : read().entrySet())
		{
			if (!skip.contains(filter.getKey()) && TemplateUpdates.decoupleAll(filter.getValue(), templateFile) > 0)
			{
				write(filter.getKey(), filter.getValue(), written);
			}
		}
		templates.delete(templateFile);
		return written;
	}

	private boolean write(String file, JsonObject filter, Map<String, String> written) throws IOException
	{
		String text = gson.newBuilder().setPrettyPrinting().create().toJson(filter);
		if (!loader.load(text).getErrors().isEmpty())
		{
			return false;
		}
		filters.save(file, text);
		written.put(file, text);
		return true;
	}

	public Map<String, List<FilterUse>> usage()
	{
		Map<String, List<FilterUse>> usage = new HashMap<>();
		for (Map.Entry<String, JsonObject> filter : read().entrySet())
		{
			String name = name(filter.getKey(), filter.getValue());
			Map<String, Integer> counts = new HashMap<>();
			Instances.instances(filter.getValue()).values().forEach(instance -> counts.merge(instance.getTemplate(), 1, Integer::sum));
			counts.forEach((file, count) -> usage.computeIfAbsent(file, key -> new ArrayList<>()).add(new FilterUse(filter.getKey(), name, count)));
		}
		usage.values().forEach(uses -> uses.sort(Comparator.comparing((FilterUse use) -> use.getName().toLowerCase(Locale.ROOT))
			.thenComparing(FilterUse::getFile)));
		return usage;
	}

	private static String name(String file, JsonObject filter)
	{
		JsonElement name = filter.get("name");
		return name != null && name.isJsonPrimitive() && !name.getAsString().trim().isEmpty() ? name.getAsString().trim() : file;
	}

	private Map<String, JsonObject> read()
	{
		Map<String, JsonObject> read = new LinkedHashMap<>();
		List<String> names;
		try
		{
			names = new ArrayList<>(store.list(FILTERS));
		}
		catch (IOException e)
		{
			return read;
		}
		Collections.sort(names);
		for (String name : names)
		{
			if (!name.endsWith(".json"))
			{
				continue;
			}
			try
			{
				JsonObject filter = gson.fromJson(store.read(FILTERS + "/" + name), JsonObject.class);
				if (filter != null)
				{
					read.put(name, filter);
				}
			}
			catch (IOException | JsonParseException e)
			{
				continue;
			}
		}
		return read;
	}
}
