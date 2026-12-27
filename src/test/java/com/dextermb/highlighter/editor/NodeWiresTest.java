package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.NewFilter;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class NodeWiresTest
{
	private final Graph graph = Graph.parse(new Gson(), NewFilter.json(new Gson(), "Test"));

	@Test
	public void theWiresOfANodeGiveTheSourceOfEachInputAndEachTargetOfTheOutput()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("text.contains", 200, 0);
		graph.addNode("logic.and", 400, 0);
		graph.addNode("style.border", 600, 0);
		graph.connect("name", "contains", "text");
		graph.connect("contains", "and", "a");
		graph.connect("and", "border", "when");

		NodeWires contains = NodeWires.of(graph, "contains");

		assertEquals(Arrays.asList(new NodeWires.Input("text", "text", "name"), new NodeWires.Input("part", "text", null)),
			contains.getInputs());
		assertEquals(Collections.singletonList(new NodeWires.Target("and", "a")), contains.getTargets());
		assertEquals("boolean", contains.getOutputType());
	}

	@Test
	public void aStyleNodeHasNoOutputAndANodeWithNoInputsHasAnEmptyList()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("style.border", 600, 0);

		assertEquals(null, NodeWires.of(graph, "border").getOutputType());
		assertEquals(Collections.emptyList(), NodeWires.of(graph, "name").getInputs());
		assertEquals(Collections.emptyList(), NodeWires.of(graph, "name").getTargets());
	}

	@Test
	public void aGroupCountsTheWiresInsideItAndTheWiresToOtherNodes()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("text.contains", 200, 0);
		graph.addNode("logic.and", 400, 0);
		graph.addNode("style.border", 600, 0);
		graph.connect("name", "contains", "text");
		graph.connect("contains", "and", "a");
		graph.connect("and", "border", "when");

		NodeWires.Group group = NodeWires.group(graph, new HashSet<>(Arrays.asList("contains", "and")));

		assertEquals(1, group.getInside());
		assertEquals(2, group.getOutside());
	}
}
