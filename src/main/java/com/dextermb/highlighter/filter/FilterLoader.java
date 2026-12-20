package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
		Map<String, String> types = new HashMap<>();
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
			types.put(id, type);
		}
		Map<String, String> sources = new HashMap<>();
		for (JsonElement element : file.getAsJsonArray("connections"))
		{
			JsonObject connection = element.getAsJsonObject();
			String from = connection.get("from").getAsString();
			int dot = from.indexOf('.');
			Node source = dot < 0 ? null : nodes.get(from.substring(0, dot));
			if (source == null || !source.outputs().contains(from.substring(dot + 1)))
			{
				errors.add("Wire from '" + from + "' names an output that the node does not have");
				continue;
			}
			String to = connection.get("to").getAsString();
			int toDot = to.indexOf('.');
			String targetType = toDot < 0 ? null : types.get(to.substring(0, toDot));
			String inputType = targetType == null ? null : Nodes.inputType(targetType, to.substring(toDot + 1));
			if (inputType == null || !inputType.equals(Nodes.outputType(types.get(from.substring(0, dot)))))
			{
				errors.add("Wire into '" + to + "' does not fit an input of that node");
				continue;
			}
			sources.put(to, from.substring(0, dot));
		}
		String cycle = findCycle(nodes.keySet(), sources);
		if (cycle != null)
		{
			errors.add("Node '" + cycle + "' is in a cycle");
		}
		boolean stops = "stop".equals(file.get("flow").getAsString());
		return new LoadResult(new Filter(stops, nodes, sources), errors);
	}

	private static String findCycle(Set<String> ids, Map<String, String> sources)
	{
		Map<String, List<String>> inputs = new HashMap<>();
		sources.forEach((target, source) ->
			inputs.computeIfAbsent(target.substring(0, target.indexOf('.')), id -> new ArrayList<>()).add(source));
		Set<String> done = new HashSet<>();
		for (String id : ids)
		{
			String cycle = visit(id, inputs, new HashSet<>(), done);
			if (cycle != null)
			{
				return cycle;
			}
		}
		return null;
	}

	private static String visit(String id, Map<String, List<String>> inputs, Set<String> open, Set<String> done)
	{
		if (open.contains(id))
		{
			return id;
		}
		if (!done.add(id))
		{
			return null;
		}
		open.add(id);
		for (String source : inputs.getOrDefault(id, Collections.emptyList()))
		{
			String cycle = visit(source, inputs, open, done);
			if (cycle != null)
			{
				return cycle;
			}
		}
		open.remove(id);
		return null;
	}
}
