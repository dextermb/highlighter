package com.dextermb.highlighter.template;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Instances
{
	static final String LINK = "link";

	private Instances()
	{
	}

	public static JsonObject template(JsonObject filter, Collection<String> ids, String name)
	{
		List<JsonObject> chosen = new ArrayList<>();
		int left = Integer.MAX_VALUE;
		int top = Integer.MAX_VALUE;
		for (JsonObject node : objects(filter, "nodes"))
		{
			if (ids.contains(text(node, "id")))
			{
				chosen.add(node);
				left = Math.min(left, number(node, "x"));
				top = Math.min(top, number(node, "y"));
			}
		}
		JsonArray nodes = new JsonArray();
		for (JsonObject node : chosen)
		{
			JsonObject copy = node.deepCopy();
			copy.remove(LINK);
			copy.addProperty("x", number(node, "x") - left);
			copy.addProperty("y", number(node, "y") - top);
			nodes.add(copy);
		}
		JsonArray connections = new JsonArray();
		for (JsonObject wire : objects(filter, "connections"))
		{
			if (ids.contains(node(text(wire, "from"))) && ids.contains(node(text(wire, "to"))))
			{
				connections.add(wire.deepCopy());
			}
		}
		JsonObject template = new JsonObject();
		template.addProperty("format", 1);
		template.addProperty("name", name);
		template.addProperty("version", 1);
		template.add("nodes", nodes);
		template.add("connections", connections);
		return template;
	}

	public static String link(JsonObject filter, Collection<String> ids, String templateFile, int version)
	{
		String instance = freeInstance(filter);
		for (JsonObject node : objects(filter, "nodes"))
		{
			String id = text(node, "id");
			if (ids.contains(id))
			{
				node.add(LINK, link(templateFile, instance, id, version));
			}
		}
		return instance;
	}

	static JsonObject link(String templateFile, String instance, String node, int version)
	{
		JsonObject link = new JsonObject();
		link.addProperty("template", templateFile);
		link.addProperty("instance", instance);
		link.addProperty("node", node);
		link.addProperty("version", version);
		return link;
	}

	static String freeInstance(JsonObject filter)
	{
		Set<String> taken = new HashSet<>();
		for (JsonObject node : objects(filter, "nodes"))
		{
			JsonObject link = linkOf(node);
			if (link != null)
			{
				taken.add(text(link, "instance"));
			}
		}
		String instance = "i1";
		for (int n = 2; taken.contains(instance); n++)
		{
			instance = "i" + n;
		}
		return instance;
	}

	static JsonObject linkOf(JsonObject node)
	{
		JsonElement link = node.get(LINK);
		return link != null && link.isJsonObject() ? link.getAsJsonObject() : null;
	}

	static List<JsonObject> objects(JsonObject file, String field)
	{
		List<JsonObject> objects = new ArrayList<>();
		JsonElement array = file.get(field);
		if (array != null && array.isJsonArray())
		{
			for (JsonElement element : array.getAsJsonArray())
			{
				if (element.isJsonObject())
				{
					objects.add(element.getAsJsonObject());
				}
			}
		}
		return objects;
	}

	static String node(String end)
	{
		int dot = end.lastIndexOf('.');
		return dot < 0 ? end : end.substring(0, dot);
	}

	static String port(String end)
	{
		int dot = end.lastIndexOf('.');
		return dot < 0 ? "" : end.substring(dot + 1);
	}

	static String text(JsonObject json, String field)
	{
		JsonElement value = json.get(field);
		return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
	}

	static int number(JsonObject json, String field)
	{
		JsonElement value = json.get(field);
		return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber() ? value.getAsInt() : 0;
	}
}
