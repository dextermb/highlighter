package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.LetterPorts;
import com.dextermb.highlighter.filter.NodeCatalog;
import com.dextermb.highlighter.template.DroppedWire;
import com.dextermb.highlighter.template.Instance;
import com.dextermb.highlighter.template.Instances;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Graph
{
	private JsonObject file;
	private final Deque<JsonObject> undo = new ArrayDeque<>();

	private Graph(JsonObject file)
	{
		this.file = file;
		int placed = 0;
		for (JsonElement element : array("nodes"))
		{
			if (element.isJsonObject() && !element.getAsJsonObject().has("x"))
			{
				element.getAsJsonObject().addProperty("x", 40 + placed % 4 * 220);
				element.getAsJsonObject().addProperty("y", 40 + placed / 4 * 140);
				placed++;
			}
		}
	}

	public static Graph parse(Gson gson, String json)
	{
		try
		{
			JsonElement parsed = gson.fromJson(json, JsonElement.class);
			return parsed != null && parsed.isJsonObject() ? new Graph(parsed.getAsJsonObject()) : null;
		}
		catch (JsonParseException e)
		{
			return null;
		}
	}

	private JsonArray array(String field)
	{
		JsonElement element = file.get(field);
		if (element == null || !element.isJsonArray())
		{
			element = new JsonArray();
			file.add(field, element);
		}
		return element.getAsJsonArray();
	}

	public String addNode(String type, int x, int y)
	{
		String id = freeId(type);
		JsonObject node = NodeCatalog.defaults(type);
		node.addProperty("id", id);
		node.addProperty("type", type);
		node.addProperty("x", x);
		node.addProperty("y", y);
		array("nodes").add(node);
		return id;
	}

	private String freeId(String type)
	{
		String base = type.substring(type.lastIndexOf('.') + 1);
		Set<String> taken = new HashSet<>();
		nodes().forEach(node -> taken.add(node.getId()));
		String id = base;
		for (int n = 2; taken.contains(id); n++)
		{
			id = base + "-" + n;
		}
		return id;
	}

	public List<String> duplicate(Collection<String> ids, int dx, int dy)
	{
		Set<String> partial = partial(ids);
		Map<String, String> instances = new HashMap<>();
		Map<String, String> copies = new LinkedHashMap<>();
		for (GraphNode node : nodes())
		{
			if (ids.contains(node.getId()))
			{
				String id = freeId(node.getType());
				JsonObject copy = nodeJson(node.getId()).deepCopy();
				copy.addProperty("id", id);
				copy.addProperty("x", node.getX() + dx);
				copy.addProperty("y", node.getY() + dy);
				String instance = node.getInstance();
				if (instance == null || partial.contains(instance))
				{
					copy.remove(Instances.LINK);
				}
				else
				{
					Instances.relink(copy, instances.computeIfAbsent(instance, key -> Instances.freeInstance(file)));
				}
				array("nodes").add(copy);
				copies.put(node.getId(), id);
			}
		}
		for (Wire wire : wires())
		{
			String from = copies.get(wire.getFromNode());
			String to = copies.get(wire.getToNode());
			if (from != null && to != null && inner(from, to))
			{
				JsonObject copy = new JsonObject();
				copy.addProperty("from", from + ".out");
				copy.addProperty("to", to + "." + wire.getToPort());
				array("connections").add(copy);
			}
			else if (from != null && to != null)
			{
				connect(from, to, wire.getToPort());
			}
		}
		return new ArrayList<>(copies.values());
	}

	public boolean template()
	{
		return file.has("version") && !file.has("flow");
	}

	public Instance insert(String templateFile, JsonObject template, int x, int y)
	{
		undo.push(file.deepCopy());
		array("nodes");
		array("connections");
		return Instances.insert(file, templateFile, template, x, y);
	}

	public List<DroppedWire> updateInstance(String instance, JsonObject template)
	{
		undo.push(file.deepCopy());
		return Instances.update(file, instance, template);
	}

	public void decouple(String instance)
	{
		undo.push(file.deepCopy());
		Instances.decouple(file, instance);
	}

	public Set<String> partial(Collection<String> ids)
	{
		Set<String> partial = new HashSet<>();
		for (Instance instance : instances().values())
		{
			boolean some = instance.getNodes().stream().anyMatch(ids::contains);
			boolean all = ids.containsAll(instance.getNodes());
			if (some && !all)
			{
				partial.add(instance.getId());
			}
		}
		return partial;
	}

	public String link(Collection<String> ids, String templateFile)
	{
		undo.push(file.deepCopy());
		return Instances.link(file, ids, templateFile, 1);
	}

	public List<String> insertPlain(JsonObject template, int x, int y)
	{
		Instance instance = insert("", template, x, y);
		Instances.decouple(file, instance.getId());
		return instance.getNodes();
	}

	public Map<String, Instance> instances()
	{
		return Instances.instances(file);
	}

	public List<String> sources(String toNode, String toPort)
	{
		List<String> sources = new ArrayList<>();
		for (GraphNode node : nodes())
		{
			if (!node.getId().equals(toNode) && canConnect(node.getId(), toNode, toPort))
			{
				sources.add(node.getId());
			}
		}
		return sources;
	}

	public boolean connect(String fromNode, String toNode, String toPort)
	{
		if (!canConnect(fromNode, toNode, toPort))
		{
			return false;
		}
		removeWireInto(toNode, toPort);
		JsonObject wire = new JsonObject();
		wire.addProperty("from", fromNode + ".out");
		wire.addProperty("to", toNode + "." + toPort);
		array("connections").add(wire);
		closeGaps(toNode);
		return true;
	}

	boolean canConnect(String fromNode, String toNode, String toPort)
	{
		GraphNode from = node(fromNode);
		GraphNode to = node(toNode);
		if (from == null || to == null)
		{
			return false;
		}
		String outputType = NodeCatalog.outputType(from.getType());
		String inputType = NodeCatalog.inputType(to.getType(), toPort);
		if (outputType == null || inputType == null || !(outputType.equals(inputType) || inputType.equals(NodeCatalog.ANY)))
		{
			return false;
		}
		if (inner(fromNode, toNode) || innerWireInto(toNode, toPort))
		{
			return false;
		}
		return !reaches(toNode, fromNode);
	}

	public String instanceOf(String id)
	{
		JsonObject node = nodeJson(id);
		return node == null ? null : Instances.instanceOf(node);
	}

	public boolean inner(String fromNode, String toNode)
	{
		String instance = instanceOf(fromNode);
		return instance != null && instance.equals(instanceOf(toNode));
	}

	public boolean innerWireInto(String toNode, String toPort)
	{
		for (Wire wire : wires())
		{
			if (wire.getToNode().equals(toNode) && wire.getToPort().equals(toPort) && inner(wire.getFromNode(), toNode))
			{
				return true;
			}
		}
		return false;
	}

	private boolean reaches(String start, String target)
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
				for (Wire wire : wires())
				{
					if (wire.getFromNode().equals(id))
					{
						queue.add(wire.getToNode());
					}
				}
			}
		}
		return false;
	}

	private void removeWireInto(String toNode, String toPort)
	{
		JsonArray wires = array("connections");
		for (int i = wires.size() - 1; i >= 0; i--)
		{
			Wire wire = wire(wires.get(i));
			if (wire != null && wire.getToNode().equals(toNode) && wire.getToPort().equals(toPort))
			{
				wires.remove(i);
			}
		}
	}

	private GraphNode node(String id)
	{
		for (GraphNode node : nodes())
		{
			if (node.getId().equals(id))
			{
				return node;
			}
		}
		return null;
	}

	private static Wire wire(JsonElement element)
	{
		if (!element.isJsonObject())
		{
			return null;
		}
		String from = text(element.getAsJsonObject(), "from");
		String to = text(element.getAsJsonObject(), "to");
		int fromDot = from.lastIndexOf('.');
		int toDot = to.lastIndexOf('.');
		if (fromDot < 0 || toDot < 0)
		{
			return null;
		}
		return new Wire(from.substring(0, fromDot), to.substring(0, toDot), to.substring(toDot + 1));
	}

	public void setSetting(String id, String key, JsonElement value)
	{
		JsonObject node = nodeJson(id);
		if (node != null && Instances.instanceOf(node) == null)
		{
			node.add(key, value);
		}
	}

	public void move(String id, int x, int y)
	{
		JsonObject node = nodeJson(id);
		if (node != null)
		{
			node.addProperty("x", x);
			node.addProperty("y", y);
		}
	}

	public Point moveAll(Collection<String> ids, int dx, int dy)
	{
		List<GraphNode> group = new ArrayList<>();
		for (GraphNode node : nodes())
		{
			if (ids.contains(node.getId()))
			{
				group.add(node);
				dx = Math.max(dx, -node.getX());
				dy = Math.max(dy, -node.getY());
			}
		}
		for (GraphNode node : group)
		{
			move(node.getId(), node.getX() + dx, node.getY() + dy);
		}
		return new Point(dx, dy);
	}

	private JsonObject nodeJson(String id)
	{
		for (JsonElement element : array("nodes"))
		{
			if (element.isJsonObject() && text(element.getAsJsonObject(), "id").equals(id))
			{
				return element.getAsJsonObject();
			}
		}
		return null;
	}

	public String getName()
	{
		return text(file, "name");
	}

	public void setName(String name)
	{
		file.addProperty("name", name);
	}

	public String getFlow()
	{
		return text(file, "flow");
	}

	public void setFlow(String flow)
	{
		file.addProperty("flow", flow);
	}

	public String getStateScope()
	{
		return text(file, "stateScope");
	}

	public void setStateScope(String stateScope)
	{
		file.addProperty("stateScope", stateScope);
	}

	public boolean disconnect(String toNode, String toPort)
	{
		if (innerWireInto(toNode, toPort))
		{
			return false;
		}
		undo.push(file.deepCopy());
		removeWireInto(toNode, toPort);
		closeGaps(toNode);
		return true;
	}

	public void disconnectAll(Collection<String> ids)
	{
		undo.push(file.deepCopy());
		removeWiresOf(ids, true);
	}

	private void removeWiresOf(Collection<String> ids, boolean keepInner)
	{
		JsonArray wires = array("connections");
		Set<String> fed = new HashSet<>();
		for (int i = wires.size() - 1; i >= 0; i--)
		{
			Wire wire = wire(wires.get(i));
			if (wire != null && (ids.contains(wire.getFromNode()) || ids.contains(wire.getToNode()))
				&& !(keepInner && inner(wire.getFromNode(), wire.getToNode())))
			{
				wires.remove(i);
				fed.add(wire.getToNode());
			}
		}
		fed.forEach(this::closeGaps);
	}

	private void closeGaps(String id)
	{
		GraphNode node = node(id);
		if (node == null || !NodeCatalog.grows(node.getType()))
		{
			return;
		}
		List<JsonObject> into = new ArrayList<>();
		for (JsonElement element : array("connections"))
		{
			Wire wire = wire(element);
			if (wire != null && wire.getToNode().equals(id) && LetterPorts.index(wire.getToPort()) >= 0)
			{
				into.add(element.getAsJsonObject());
			}
		}
		into.sort((first, second) -> Integer.compare(LetterPorts.index(wire(first).getToPort()), LetterPorts.index(wire(second).getToPort())));
		for (int i = 0; i < into.size(); i++)
		{
			into.get(i).addProperty("to", id + "." + LetterPorts.name(i));
		}
	}

	public void deleteNode(String id)
	{
		deleteNodes(Collections.singleton(id));
	}

	public void deleteNodes(Collection<String> ids)
	{
		undo.push(file.deepCopy());
		JsonArray nodes = array("nodes");
		for (int i = nodes.size() - 1; i >= 0; i--)
		{
			JsonElement node = nodes.get(i);
			if (node.isJsonObject() && ids.contains(text(node.getAsJsonObject(), "id")))
			{
				nodes.remove(i);
			}
		}
		removeWiresOf(ids, false);
	}

	public boolean undo()
	{
		if (undo.isEmpty())
		{
			return false;
		}
		file = undo.pop();
		return true;
	}

	public List<Wire> wires()
	{
		List<Wire> wires = new ArrayList<>();
		for (JsonElement element : array("connections"))
		{
			Wire wire = wire(element);
			if (wire != null)
			{
				wires.add(wire);
			}
		}
		return wires;
	}

	public Map<String, String> inputs(String id)
	{
		GraphNode node = node(id);
		if (node == null)
		{
			return new LinkedHashMap<>();
		}
		if (!NodeCatalog.grows(node.getType()))
		{
			return NodeCatalog.inputs(node.getType());
		}
		List<Integer> wired = new ArrayList<>();
		for (Wire wire : wires())
		{
			int index = LetterPorts.index(wire.getToPort());
			if (wire.getToNode().equals(id) && index >= 0)
			{
				wired.add(index);
			}
		}
		Collections.sort(wired);
		int free = wired.isEmpty() ? 0 : wired.get(wired.size() - 1) + 1;
		wired.add(free);
		for (int next = free + 1; wired.size() < 2; next++)
		{
			wired.add(next);
		}
		Map<String, String> inputs = new LinkedHashMap<>();
		wired.forEach(index -> inputs.put(LetterPorts.name(index), NodeCatalog.inputType(node.getType(), LetterPorts.name(index))));
		return inputs;
	}

	public List<GraphNode> nodes()
	{
		List<GraphNode> nodes = new ArrayList<>();
		for (JsonElement element : array("nodes"))
		{
			if (!element.isJsonObject())
			{
				continue;
			}
			JsonObject node = element.getAsJsonObject();
			JsonObject settings = node.deepCopy();
			settings.remove("id");
			settings.remove("type");
			settings.remove("x");
			settings.remove("y");
			settings.remove(Instances.LINK);
			for (Map.Entry<String, JsonElement> setting : NodeCatalog.defaults(text(node, "type")).entrySet())
			{
				if (!settings.has(setting.getKey()))
				{
					settings.add(setting.getKey(), setting.getValue());
				}
			}
			nodes.add(new GraphNode(text(node, "id"), text(node, "type"), number(node, "x"), number(node, "y"), settings, Instances.instanceOf(node)));
		}
		return nodes;
	}

	private static String text(JsonObject json, String field)
	{
		JsonElement value = json.get(field);
		return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
	}

	private static int number(JsonObject json, String field)
	{
		JsonElement value = json.get(field);
		return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber() ? value.getAsInt() : 0;
	}

	public String toJson(Gson gson)
	{
		return gson.newBuilder().setPrettyPrinting().create().toJson(file);
	}
}
