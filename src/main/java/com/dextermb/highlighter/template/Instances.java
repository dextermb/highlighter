package com.dextermb.highlighter.template;

import com.dextermb.highlighter.filter.LetterPorts;
import com.dextermb.highlighter.filter.NodeCatalog;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Instances
{
	public static final String LINK = "link";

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

	public static Instance insert(JsonObject filter, String templateFile, JsonObject template, int x, int y)
	{
		String instance = freeInstance(filter);
		int version = number(template, "version");
		Set<String> taken = ids(filter);
		Map<String, String> copies = new LinkedHashMap<>();
		JsonArray nodes = array(filter, "nodes");
		for (JsonObject node : objects(template, "nodes"))
		{
			String id = freeId(text(node, "type"), taken);
			taken.add(id);
			JsonObject copy = node.deepCopy();
			copy.addProperty("id", id);
			copy.addProperty("x", number(node, "x") + x);
			copy.addProperty("y", number(node, "y") + y);
			copy.add(LINK, link(templateFile, instance, text(node, "id"), version));
			nodes.add(copy);
			copies.put(text(node, "id"), id);
		}
		JsonArray connections = array(filter, "connections");
		for (JsonObject wire : objects(template, "connections"))
		{
			String from = copies.get(node(text(wire, "from")));
			String to = copies.get(node(text(wire, "to")));
			if (from != null && to != null)
			{
				connections.add(wire(from, to, port(text(wire, "to"))));
			}
		}
		return new Instance(instance, templateFile, version, new ArrayList<>(copies.values()));
	}

	public static List<DroppedWire> update(JsonObject filter, String instance, JsonObject template)
	{
		Instance old = instances(filter).get(instance);
		if (old == null)
		{
			return new ArrayList<>();
		}
		Map<String, JsonObject> matched = new LinkedHashMap<>();
		JsonArray nodes = array(filter, "nodes");
		int at = -1;
		for (int i = nodes.size() - 1; i >= 0; i--)
		{
			JsonElement element = nodes.get(i);
			JsonObject link = element.isJsonObject() ? linkOf(element.getAsJsonObject()) : null;
			if (link != null && text(link, "instance").equals(instance))
			{
				matched.put(text(link, "node"), element.getAsJsonObject());
				nodes.remove(i);
				at = i;
			}
		}
		int version = number(template, "version");
		int left = Integer.MAX_VALUE;
		int top = Integer.MAX_VALUE;
		for (JsonObject before : matched.values())
		{
			left = Math.min(left, number(before, "x"));
			top = Math.min(top, number(before, "y"));
		}
		Set<String> taken = ids(filter);
		Map<String, String> ids = new LinkedHashMap<>();
		List<JsonObject> added = new ArrayList<>();
		for (JsonObject node : objects(template, "nodes"))
		{
			String key = text(node, "id");
			JsonObject before = matched.get(key);
			JsonObject copy = node.deepCopy();
			String id = before != null ? text(before, "id") : freeId(text(node, "type"), taken);
			taken.add(id);
			copy.addProperty("id", id);
			copy.addProperty("x", before != null ? number(before, "x") : left + number(node, "x"));
			copy.addProperty("y", before != null ? number(before, "y") : top + number(node, "y"));
			copy.add(LINK, link(old.getTemplate(), instance, key, version));
			added.add(copy);
			ids.put(key, id);
		}
		for (int i = 0; i < added.size(); i++)
		{
			insertAt(nodes, Math.min(at + i, nodes.size()), added.get(i));
		}
		Set<String> members = new HashSet<>(old.getNodes());
		Set<String> kept = new HashSet<>(ids.values());
		Map<String, String> types = new HashMap<>();
		for (JsonObject node : objects(filter, "nodes"))
		{
			types.put(text(node, "id"), text(node, "type"));
		}
		Set<String> wiredInside = new HashSet<>();
		for (JsonObject wire : objects(template, "connections"))
		{
			String to = ids.get(node(text(wire, "to")));
			if (to != null)
			{
				wiredInside.add(to + "." + port(text(wire, "to")));
			}
		}
		List<DroppedWire> dropped = new ArrayList<>();
		JsonArray connections = array(filter, "connections");
		for (int i = connections.size() - 1; i >= 0; i--)
		{
			JsonElement element = connections.get(i);
			if (!element.isJsonObject())
			{
				continue;
			}
			String from = node(text(element.getAsJsonObject(), "from"));
			String to = node(text(element.getAsJsonObject(), "to"));
			boolean inner = members.contains(from) && members.contains(to);
			boolean gone = members.contains(from) && !kept.contains(from) || members.contains(to) && !kept.contains(to);
			String toPort = port(text(element.getAsJsonObject(), "to"));
			if (!inner && !gone && (members.contains(from) || members.contains(to)))
			{
				gone = wiredInside.contains(to + "." + toPort) || !fits(types.get(from), types.get(to), toPort);
			}
			if (inner || gone)
			{
				connections.remove(i);
			}
			if (!inner && gone)
			{
				dropped.add(0, new DroppedWire(from, to, port(text(element.getAsJsonObject(), "to"))));
			}
		}
		for (JsonObject wire : objects(template, "connections"))
		{
			String from = ids.get(node(text(wire, "from")));
			String to = ids.get(node(text(wire, "to")));
			if (from != null && to != null)
			{
				connections.add(wire(from, to, port(text(wire, "to"))));
			}
		}
		dropped.addAll(breakCycles(connections, kept));
		for (DroppedWire wire : dropped)
		{
			closeGaps(filter, wire.getToNode());
		}
		return dropped;
	}

	public static void closeGaps(JsonObject filter, String id)
	{
		String type = null;
		for (JsonObject node : objects(filter, "nodes"))
		{
			if (text(node, "id").equals(id))
			{
				type = text(node, "type");
			}
		}
		if (type == null || !NodeCatalog.grows(type))
		{
			return;
		}
		List<JsonObject> into = new ArrayList<>();
		for (JsonObject wire : objects(filter, "connections"))
		{
			if (node(text(wire, "to")).equals(id) && LetterPorts.index(port(text(wire, "to"))) >= 0)
			{
				into.add(wire);
			}
		}
		into.sort((first, second) -> Integer.compare(LetterPorts.index(port(text(first, "to"))), LetterPorts.index(port(text(second, "to")))));
		for (int i = 0; i < into.size(); i++)
		{
			into.get(i).addProperty("to", id + "." + LetterPorts.name(i));
		}
	}

	private static List<DroppedWire> breakCycles(JsonArray connections, Set<String> members)
	{
		Map<String, List<String>> next = new HashMap<>();
		List<JsonObject> outside = new ArrayList<>();
		for (JsonElement element : connections)
		{
			if (!element.isJsonObject())
			{
				continue;
			}
			String from = node(text(element.getAsJsonObject(), "from"));
			String to = node(text(element.getAsJsonObject(), "to"));
			if (members.contains(from) != members.contains(to))
			{
				outside.add(element.getAsJsonObject());
			}
			else
			{
				next.computeIfAbsent(from, key -> new ArrayList<>()).add(to);
			}
		}
		List<DroppedWire> dropped = new ArrayList<>();
		for (JsonObject wire : outside)
		{
			String from = node(text(wire, "from"));
			String to = node(text(wire, "to"));
			if (reaches(next, to, from))
			{
				connections.remove(wire);
				dropped.add(new DroppedWire(from, to, port(text(wire, "to"))));
			}
			else
			{
				next.computeIfAbsent(from, key -> new ArrayList<>()).add(to);
			}
		}
		return dropped;
	}

	private static boolean reaches(Map<String, List<String>> next, String start, String target)
	{
		List<String> queue = new ArrayList<>();
		Set<String> seen = new HashSet<>();
		queue.add(start);
		while (!queue.isEmpty())
		{
			String id = queue.remove(queue.size() - 1);
			if (id.equals(target))
			{
				return true;
			}
			if (seen.add(id))
			{
				queue.addAll(next.getOrDefault(id, new ArrayList<>()));
			}
		}
		return false;
	}

	private static boolean fits(String fromType, String toType, String toPort)
	{
		String output = fromType == null ? null : NodeCatalog.outputType(fromType);
		String input = toType == null ? null : NodeCatalog.inputType(toType, toPort);
		return output != null && input != null && (output.equals(input) || NodeCatalog.ANY.equals(input));
	}

	private static void insertAt(JsonArray array, int index, JsonElement element)
	{
		List<JsonElement> tail = new ArrayList<>();
		while (array.size() > index)
		{
			tail.add(array.remove(index));
		}
		array.add(element);
		tail.forEach(array::add);
	}

	public static void decouple(JsonObject filter, String instance)
	{
		for (JsonObject node : objects(filter, "nodes"))
		{
			JsonObject link = linkOf(node);
			if (link != null && text(link, "instance").equals(instance))
			{
				node.remove(LINK);
			}
		}
	}

	public static Map<String, Instance> instances(JsonObject filter)
	{
		Map<String, String> templates = new LinkedHashMap<>();
		Map<String, Integer> versions = new LinkedHashMap<>();
		Map<String, List<String>> members = new LinkedHashMap<>();
		for (JsonObject node : objects(filter, "nodes"))
		{
			JsonObject link = linkOf(node);
			if (link == null)
			{
				continue;
			}
			String instance = text(link, "instance");
			templates.putIfAbsent(instance, text(link, "template"));
			versions.putIfAbsent(instance, number(link, "version"));
			members.computeIfAbsent(instance, key -> new ArrayList<>()).add(text(node, "id"));
		}
		Map<String, Instance> instances = new LinkedHashMap<>();
		for (Map.Entry<String, List<String>> member : members.entrySet())
		{
			String id = member.getKey();
			instances.put(id, new Instance(id, templates.get(id), versions.get(id), member.getValue()));
		}
		return instances;
	}

	public static String freeId(String type, Set<String> taken)
	{
		String base = type.substring(type.lastIndexOf('.') + 1);
		String id = base;
		for (int n = 2; taken.contains(id); n++)
		{
			id = base + "-" + n;
		}
		return id;
	}

	static Set<String> ids(JsonObject filter)
	{
		Set<String> ids = new HashSet<>();
		for (JsonObject node : objects(filter, "nodes"))
		{
			ids.add(text(node, "id"));
		}
		return ids;
	}

	static JsonObject wire(String from, String to, String port)
	{
		JsonObject wire = new JsonObject();
		wire.addProperty("from", from + ".out");
		wire.addProperty("to", to + "." + port);
		return wire;
	}

	static JsonArray array(JsonObject file, String field)
	{
		JsonElement element = file.get(field);
		if (element == null || !element.isJsonArray())
		{
			element = new JsonArray();
			file.add(field, element);
		}
		return element.getAsJsonArray();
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

	public static void relink(JsonObject node, String instance)
	{
		JsonObject link = linkOf(node);
		if (link != null)
		{
			link.addProperty("instance", instance);
		}
	}

	public static String freeInstance(JsonObject filter)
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

	public static String instanceOf(JsonObject node)
	{
		JsonObject link = linkOf(node);
		return link == null ? null : text(link, "instance");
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
