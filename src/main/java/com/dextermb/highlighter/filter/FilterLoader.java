package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class FilterLoader
{
	private final Gson gson;

	public FilterLoader(Gson gson)
	{
		this.gson = gson;
	}

	public LoadResult load(String json)
	{
		JsonObject file = gson.fromJson(json, JsonObject.class);
		List<String> errors = new ArrayList<>();
		Map<String, Node> nodes = new LinkedHashMap<>();
		for (JsonElement element : file.getAsJsonArray("nodes"))
		{
			JsonObject node = element.getAsJsonObject();
			String type = node.get("type").getAsString();
			String id = node.get("id").getAsString();
			Function<JsonObject, Node> factory = Nodes.factory(type);
			if (factory == null)
			{
				errors.add("Node '" + id + "' has an unknown type '" + type + "'");
				continue;
			}
			nodes.put(id, factory.apply(node));
		}
		Map<String, String> sources = new HashMap<>();
		for (JsonElement element : file.getAsJsonArray("connections"))
		{
			JsonObject connection = element.getAsJsonObject();
			String from = connection.get("from").getAsString();
			sources.put(connection.get("to").getAsString(), from.substring(0, from.indexOf('.')));
		}
		boolean stops = "stop".equals(file.get("flow").getAsString());
		return new LoadResult(new Filter(stops, nodes, sources), errors);
	}
}
