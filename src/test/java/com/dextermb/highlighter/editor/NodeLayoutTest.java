package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.NewFilter;
import com.google.gson.Gson;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class NodeLayoutTest
{
	private final Graph graph = Graph.parse(new Gson(), NewFilter.json(new Gson(), "Test"));

	private GraphNode node(String id)
	{
		return graph.nodes().stream().filter(node -> node.getId().equals(id)).findFirst().orElse(null);
	}

	@Test
	public void anIdleNodeHasTheHeightOfTheSameNodeWithAWire()
	{
		graph.addNode("text.contains", 0, 0);
		graph.addNode("logic.and", 200, 0);
		int idle = NodeLayout.height(graph, node("contains"));

		graph.connect("contains", "and", "a");

		assertEquals(92, idle);
		assertEquals(idle, NodeLayout.height(graph, node("contains")));
	}

	@Test
	public void aNodeHasOneRowForEachPortRowAndEachSetting()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("text.wildcard", 0, 100);

		assertEquals(68, NodeLayout.height(graph, node("name")));
		assertEquals(92, NodeLayout.height(graph, node("wildcard")));
	}
}
