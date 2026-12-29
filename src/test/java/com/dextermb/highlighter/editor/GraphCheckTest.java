package com.dextermb.highlighter.editor;

import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class GraphCheckTest
{
	private static final String RUNES = ("{'format': 1, 'name': 'Runes', 'flow': 'pass', 'stateScope': 'session',"
		+ "'nodes': [{'id': 'name', 'type': 'item.name'}, {'id': 'rune', 'type': 'text.wildcard', 'pattern': '*rune*'},"
		+ "{'id': 'colour', 'type': 'style.textColour', 'colour': '#FF00FF'}, {'id': 'slow', 'type': 'text.regex', 'pattern': '(a+)+b'},"
		+ "{'id': 'label', 'type': 'style.label', 'text': 'rune!'}],"
		+ "'connections': [{'from': 'name.out', 'to': 'rune.text'}, {'from': 'rune.out', 'to': 'colour.when'}]}").replace('\'', '"');

	@Test
	public void aNodeWhoseOutputFeedsNothingOrAStyleWithoutWhenHasNoEffect()
	{
		Graph graph = Graph.parse(new Gson(), RUNES);

		assertEquals(new HashSet<>(Arrays.asList("slow", "label")), GraphCheck.idle(graph));
	}

	@Test
	public void inATemplateAnOpenOutputIsNoWarning()
	{
		Graph graph = Graph.parse(new Gson(), ("{'format': 1, 'name': 'Worth', 'version': 2,"
			+ "'nodes': [{'id': 'price', 'type': 'item.gePrice'}, {'id': 'label', 'type': 'style.label', 'text': 'rich'}],"
			+ "'connections': []}").replace('\'', '"'));

		assertEquals(true, graph.template());
		assertEquals(false, Graph.parse(new Gson(), RUNES).template());
		assertEquals(Collections.singleton("label"), GraphCheck.idle(graph));
	}

	@Test
	public void theStatusLineCountsTheNodesTheWiresAndTheWarnings()
	{
		Graph graph = Graph.parse(new Gson(), RUNES);

		assertEquals("Graph is valid \u00b7 5 nodes \u00b7 2 connections \u00b7 2 warnings",
			GraphCheck.describe(graph, Collections.emptyList()));
	}

	@Test
	public void aGraphThatDoesNotLoadGivesItsFirstErrorInTheStatusLine()
	{
		Graph graph = Graph.parse(new Gson(), RUNES);

		assertEquals("Does not load: Node 'slow' is bad (and 1 more) \u00b7 5 nodes \u00b7 2 connections",
			GraphCheck.describe(graph, Arrays.asList("Node 'slow' is bad", "Node 'label' is bad")));
	}
}
