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
	private OrderFile()
	{
	}

	static List<OrderEntry> read(Gson gson, String json)
	{
		List<OrderEntry> entries = new ArrayList<>();
		try
		{
			JsonElement parsed = gson.fromJson(json, JsonElement.class);
			if (parsed == null || !parsed.isJsonObject() || !parsed.getAsJsonObject().has("filters")
				|| !parsed.getAsJsonObject().get("filters").isJsonArray())
			{
				return entries;
			}
			for (JsonElement element : parsed.getAsJsonObject().getAsJsonArray("filters"))
			{
				if (!element.isJsonObject())
				{
					continue;
				}
				JsonObject entry = element.getAsJsonObject();
				JsonElement file = entry.get("file");
				JsonElement enabled = entry.get("enabled");
				if (file != null && file.isJsonPrimitive())
				{
					boolean on = enabled == null || !enabled.isJsonPrimitive() || enabled.getAsBoolean();
					entries.add(new OrderEntry(file.getAsString(), on));
				}
			}
		}
		catch (JsonParseException e)
		{
			return entries;
		}
		return entries;
	}

	static String write(Gson gson, List<OrderEntry> entries)
	{
		JsonArray filters = new JsonArray();
		for (OrderEntry entry : entries)
		{
			JsonObject object = new JsonObject();
			object.addProperty("file", entry.getFile());
			object.addProperty("enabled", entry.isEnabled());
			filters.add(object);
		}
		JsonObject file = new JsonObject();
		file.addProperty("format", 1);
		file.add("filters", filters);
		return gson.toJson(file);
	}
}
