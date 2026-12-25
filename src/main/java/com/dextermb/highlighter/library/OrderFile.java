package com.dextermb.highlighter.library;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.List;

final class OrderFile
{
	static final String DEFAULT_GROUP = "Filters";

	private OrderFile()
	{
	}

	static List<OrderEntry> read(Gson gson, String json)
	{
		List<OrderEntry> entries = new ArrayList<>();
		for (OrderGroup group : readGroups(gson, json))
		{
			entries.addAll(group.getFilters());
		}
		return entries;
	}

	static List<OrderGroup> readGroups(Gson gson, String json)
	{
		List<OrderGroup> groups = new ArrayList<>();
		try
		{
			JsonElement parsed = gson.fromJson(json, JsonElement.class);
			if (parsed == null || !parsed.isJsonObject())
			{
				return groups;
			}
			JsonObject file = parsed.getAsJsonObject();
			JsonElement listed = file.get("groups");
			if (listed != null && listed.isJsonArray())
			{
				for (JsonElement element : listed.getAsJsonArray())
				{
					if (element.isJsonObject())
					{
						JsonObject group = element.getAsJsonObject();
						groups.add(new OrderGroup(text(group.get("name")), flag(group.get("collapsed"), false), entries(group.get("filters"))));
					}
				}
				return groups;
			}
			if (file.has("filters"))
			{
				groups.add(new OrderGroup(DEFAULT_GROUP, false, entries(file.get("filters"))));
			}
		}
		catch (JsonParseException | IllegalStateException | UnsupportedOperationException e)
		{
			return new ArrayList<>();
		}
		return groups;
	}

	private static List<OrderEntry> entries(JsonElement filters)
	{
		List<OrderEntry> entries = new ArrayList<>();
		if (filters == null || !filters.isJsonArray())
		{
			return entries;
		}
		for (JsonElement element : filters.getAsJsonArray())
		{
			if (!element.isJsonObject())
			{
				continue;
			}
			JsonObject entry = element.getAsJsonObject();
			JsonElement file = entry.get("file");
			if (file != null && file.isJsonPrimitive())
			{
				entries.add(new OrderEntry(file.getAsString(), flag(entry.get("enabled"), true)));
			}
		}
		return entries;
	}

	private static String text(JsonElement value)
	{
		return value != null && value.isJsonPrimitive() ? value.getAsString() : null;
	}

	private static boolean flag(JsonElement value, boolean missing)
	{
		return value == null || !value.isJsonPrimitive() ? missing : value.getAsBoolean();
	}

	static String write(Gson gson, List<OrderGroup> groups)
	{
		JsonArray listed = new JsonArray();
		for (OrderGroup group : groups)
		{
			JsonArray filters = new JsonArray();
			for (OrderEntry entry : group.getFilters())
			{
				JsonObject object = new JsonObject();
				object.addProperty("file", entry.getFile());
				object.addProperty("enabled", entry.isEnabled());
				filters.add(object);
			}
			JsonObject object = new JsonObject();
			object.addProperty("name", group.getName());
			object.addProperty("collapsed", group.isCollapsed());
			object.add("filters", filters);
			listed.add(object);
		}
		JsonObject file = new JsonObject();
		file.addProperty("format", 2);
		file.add("groups", listed);
		return gson.toJson(file);
	}
}
