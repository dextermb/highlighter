package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Value;

@Value
class NodeWires
{
	@Value
	static class Input
	{
		String port;
		String type;
		String source;
	}

	@Value
	static class Target
	{
		String node;
		String port;
	}

	@Value
	static class Group
	{
		int inside;
		int outside;
	}

	List<Input> inputs;
	String outputType;
	List<Target> targets;

	static Group group(Graph graph, Set<String> ids)
	{
		int inside = 0;
		int outside = 0;
		for (Wire wire : graph.wires())
		{
			boolean from = ids.contains(wire.getFromNode());
			boolean to = ids.contains(wire.getToNode());
			if (from && to)
			{
				inside++;
			}
			else if (from || to)
			{
				outside++;
			}
		}
		return new Group(inside, outside);
	}

	static NodeWires of(Graph graph, String id)
	{
		List<Wire> wires = graph.wires();
		List<Input> inputs = new ArrayList<>();
		for (Map.Entry<String, String> port : graph.inputs(id).entrySet())
		{
			String source = null;
			for (Wire wire : wires)
			{
				if (wire.getToNode().equals(id) && wire.getToPort().equals(port.getKey()))
				{
					source = wire.getFromNode();
				}
			}
			inputs.add(new Input(port.getKey(), port.getValue(), source));
		}
		List<Target> targets = new ArrayList<>();
		for (Wire wire : wires)
		{
			if (wire.getFromNode().equals(id))
			{
				targets.add(new Target(wire.getToNode(), wire.getToPort()));
			}
		}
		String outputType = null;
		for (GraphNode node : graph.nodes())
		{
			if (node.getId().equals(id))
			{
				outputType = NodeCatalog.outputType(node.getType());
			}
		}
		return new NodeWires(inputs, outputType, targets);
	}
}
