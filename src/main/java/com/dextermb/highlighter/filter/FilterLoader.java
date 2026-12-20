package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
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
		JsonElement parsed;
		try
		{
			parsed = gson.fromJson(json, JsonElement.class);
		}
		catch (JsonParseException e)
		{
			return new LoadResult(null, Collections.singletonList("The file is not valid JSON: " + e.getMessage()));
		}
		if (parsed == null)
		{
			return new LoadResult(null, Collections.singletonList("The file is empty"));
		}
		if (!parsed.isJsonObject())
		{
			return new LoadResult(null, Collections.singletonList("The file must hold one JSON object, in { }"));
		}
		JsonObject file = parsed.getAsJsonObject();
		List<String> errors = new ArrayList<>();
		Map<String, Node> nodes = new LinkedHashMap<>();
		Map<String, String> types = new HashMap<>();
		for (JsonObject node : objects(file, "nodes", errors))
		{
			String id;
			try
			{
				id = Fields.text(node, "id");
			}
			catch (BadField e)
			{
				errors.add("A node of type '" + shown(node.get("type")) + "' " + e.getMessage());
				continue;
			}
			try
			{
				String type = Fields.text(node, "type");
				Function<JsonObject, Node> factory = Nodes.factory(type);
				if (factory == null)
				{
					throw new BadField("has an unknown type '" + type + "'");
				}
				nodes.put(id, factory.apply(node));
				types.put(id, type);
			}
			catch (BadField e)
			{
				errors.add("Node '" + id + "' " + e.getMessage());
			}
		}
		Map<String, String> sources = new HashMap<>();
		for (JsonObject connection : objects(file, "connections", errors))
		{
			String from;
			String to;
			try
			{
				from = Fields.text(connection, "from");
				to = Fields.text(connection, "to");
			}
			catch (BadField e)
			{
				errors.add("Wire " + connection + " " + e.getMessage());
				continue;
			}
			int dot = from.indexOf('.');
			Node source = dot < 0 ? null : nodes.get(from.substring(0, dot));
			if (source == null || !source.outputs().contains(from.substring(dot + 1)))
			{
				errors.add("Wire from '" + from + "' names an output that the node does not have");
				continue;
			}
			int toDot = to.indexOf('.');
			String targetType = toDot < 0 ? null : types.get(to.substring(0, toDot));
			String inputType = targetType == null ? null : Nodes.inputType(targetType, to.substring(toDot + 1));
			String outputType = Nodes.outputType(types.get(from.substring(0, dot)));
			if (inputType == null || !(inputType.equals(outputType) || inputType.equals(Nodes.ANY)))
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
		boolean stops = false;
		try
		{
			stops = "stop".equals(Fields.text(file, "flow"));
		}
		catch (BadField e)
		{
			errors.add("The file " + e.getMessage());
		}
		StateScope stateScope = null;
		try
		{
			stateScope = stateScope(Fields.text(file, "stateScope"));
		}
		catch (BadField e)
		{
			errors.add("The file " + e.getMessage());
		}
		JsonElement name = file.get("name");
		String text = name != null && name.isJsonPrimitive() ? name.getAsString() : null;
		return new LoadResult(new Filter(text, stops, stateScope, nodes, sources), errors);
	}

	private static StateScope stateScope(String value)
	{
		for (StateScope scope : StateScope.values())
		{
			if (scope.name().equalsIgnoreCase(value))
			{
				return scope;
			}
		}
		throw new BadField("has a 'stateScope' that is not logout, bank, session, or persisted: '" + value + "'");
	}

	private static String shown(JsonElement value)
	{
		if (value == null)
		{
			return "?";
		}
		return value.isJsonPrimitive() ? value.getAsString() : value.toString();
	}

	private static List<JsonObject> objects(JsonObject file, String field, List<String> errors)
	{
		List<JsonObject> objects = new ArrayList<>();
		if (!file.has(field))
		{
			errors.add("The file has no '" + field + "'");
			return objects;
		}
		if (!file.get(field).isJsonArray())
		{
			errors.add("The file has a '" + field + "' that is not a list, in [ ]");
			return objects;
		}
		for (JsonElement element : file.getAsJsonArray(field))
		{
			if (element.isJsonObject())
			{
				objects.add(element.getAsJsonObject());
			}
			else
			{
				errors.add("An entry in '" + field + "' is not an object, in { }: " + element);
			}
		}
		return objects;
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
