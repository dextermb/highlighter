package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class GraphCheck
{
	private GraphCheck()
	{
	}

	static Set<String> idle(Graph graph)
	{
		List<Wire> wires = graph.wires();
		Set<String> idle = new HashSet<>();
		for (GraphNode node : graph.nodes())
		{
			boolean used = graph.template() && NodeCatalog.outputType(node.getType()) != null;
			for (Wire wire : wires)
			{
				if (NodeCatalog.outputType(node.getType()) != null
					? wire.getFromNode().equals(node.getId())
					: wire.getToNode().equals(node.getId()) && "when".equals(wire.getToPort()))
				{
					used = true;
				}
			}
			if (!used)
			{
				idle.add(node.getId());
			}
		}
		return idle;
	}

	static String describe(Graph graph, List<String> errors)
	{
		StringBuilder text = new StringBuilder();
		if (errors.isEmpty())
		{
			text.append("Graph is valid");
		}
		else
		{
			text.append("Does not load: ").append(errors.get(0));
			if (errors.size() > 1)
			{
				text.append(" (and ").append(errors.size() - 1).append(" more)");
			}
		}
		text.append(" \u00b7 ").append(count(graph.nodes().size(), "node"));
		text.append(" \u00b7 ").append(count(graph.wires().size(), "connection"));
		int warnings = idle(graph).size();
		if (errors.isEmpty() && warnings > 0)
		{
			text.append(" \u00b7 ").append(count(warnings, "warning"));
		}
		return text.toString();
	}

	private static String count(int number, String noun)
	{
		return number + " " + noun + (number == 1 ? "" : "s");
	}
}
