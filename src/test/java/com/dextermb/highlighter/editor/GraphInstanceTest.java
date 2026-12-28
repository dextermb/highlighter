package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.template.Instance;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class GraphInstanceTest
{
	private final Gson gson = new Gson();
	private final Graph graph = Graph.parse(gson, json("{'format':1,'name':'Rares','flow':'pass','stateScope':'logout','nodes':["
		+ "{'id':'and','type':'logic.and','x':600,'y':100},"
		+ "{'id':'qty','type':'item.quantity','x':600,'y':300}],'connections':[]}"));

	private static String json(String text)
	{
		return text.replace('\'', '"');
	}

	private JsonObject worth(int version, int min)
	{
		return gson.fromJson(json("{'format':1,'name':'Worth 100k+','version':" + version + ",'nodes':["
			+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
			+ "{'id':'min','type':'number','value':" + min + ",'x':0,'y':120},"
			+ "{'id':'big','type':'compare.greater','x':216,'y':40}],"
			+ "'connections':[{'from':'price.out','to':'big.left'},{'from':'min.out','to':'big.right'}]}"), JsonObject.class);
	}

	private GraphNode node(String id)
	{
		for (GraphNode node : graph.nodes())
		{
			if (node.getId().equals(id))
			{
				return node;
			}
		}
		return null;
	}

	private List<String> ids()
	{
		List<String> ids = new ArrayList<>();
		graph.nodes().forEach(node -> ids.add(node.getId()));
		return ids;
	}

	@Test
	public void anInsertIsOneUndoStepAndTheLinkIsNotASettingOfTheNode()
	{
		Instance instance = graph.insert("worth-100k.json", worth(3, 250000), 40, 40);

		assertEquals(Arrays.asList("gePrice", "number", "greater"), instance.getNodes());
		assertEquals("i1", node("number").getInstance());
		assertNull(node("and").getInstance());
		assertEquals(gson.fromJson(json("{'value':250000}"), JsonObject.class), node("number").getSettings());
		assertEquals(Arrays.asList("i1"), new ArrayList<>(graph.instances().keySet()));

		assertTrue(graph.undo());
		assertEquals(Arrays.asList("and", "qty"), ids());
	}

	private JsonObject half()
	{
		return gson.fromJson(json("{'format':1,'name':'Half','version':1,'nodes':["
			+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
			+ "{'id':'big','type':'compare.greater','x':216,'y':40}],"
			+ "'connections':[{'from':'price.out','to':'big.left'}]}"), JsonObject.class);
	}

	@Test
	public void aWireMayNotJoinTwoNodesOfOneInstanceOrReplaceAnInnerWire()
	{
		graph.insert("half.json", half(), 40, 40);

		assertEquals(false, graph.connect("gePrice", "greater", "right"));
		assertEquals(false, graph.connect("qty", "greater", "left"));
		assertEquals(true, graph.connect("qty", "greater", "right"));
		assertEquals(true, graph.connect("greater", "and", "a"));

		assertEquals(Arrays.asList(new Wire("gePrice", "greater", "left"), new Wire("qty", "greater", "right"), new Wire("greater", "and", "a")),
			graph.wires());
	}

	@Test
	public void aDisconnectKeepsEachInnerWire()
	{
		graph.insert("half.json", half(), 40, 40);
		graph.connect("qty", "greater", "right");
		graph.connect("greater", "and", "a");

		assertEquals(false, graph.disconnect("greater", "left"));
		graph.disconnectAll(Arrays.asList("gePrice", "greater"));

		assertEquals(Arrays.asList(new Wire("gePrice", "greater", "left")), graph.wires());
	}

	@Test
	public void aSettingOfALinkedNodeDoesNotChange()
	{
		graph.insert("worth-100k.json", worth(3, 250000), 40, 40);

		graph.setSetting("number", "value", new com.google.gson.JsonPrimitive(5));
		graph.setSetting("qty", "noValueIsZero", new com.google.gson.JsonPrimitive(true));

		assertEquals(250000, node("number").getSettings().get("value").getAsInt());
		assertEquals(true, node("qty").getSettings().get("noValueIsZero").getAsBoolean());
	}

	@Test
	public void aDuplicateOfAWholeInstanceIsANewInstanceAndADuplicateOfAPartIsPlain()
	{
		graph.insert("worth-100k.json", worth(3, 250000), 40, 40);

		List<String> whole = graph.duplicate(Arrays.asList("gePrice", "number", "greater"), 24, 24);
		List<String> part = graph.duplicate(Arrays.asList("number"), 24, 24);

		assertEquals(Arrays.asList("gePrice-2", "number-2", "greater-2"), whole);
		assertEquals("i2", node("number-2").getInstance());
		assertEquals(Arrays.asList("gePrice-2", "number-2", "greater-2"), graph.instances().get("i2").getNodes());
		assertEquals(Arrays.asList(new Wire("gePrice", "greater", "left"), new Wire("number", "greater", "right"),
			new Wire("gePrice-2", "greater-2", "left"), new Wire("number-2", "greater-2", "right")), graph.wires());
		assertNull(node(part.get(0)).getInstance());
	}

	@Test
	public void aSelectionThatHoldsPartOfAnInstanceNamesThatInstance()
	{
		graph.insert("worth-100k.json", worth(3, 250000), 40, 40);
		graph.insert("half.json", half(), 300, 300);

		assertEquals(new java.util.HashSet<>(Arrays.asList("i1")), graph.partial(Arrays.asList("number", "gePrice-2", "greater-2", "qty")));
		assertEquals(new java.util.HashSet<>(), graph.partial(Arrays.asList("gePrice", "number", "greater", "qty")));
	}

	@Test
	public void aDecoupleAndAnUpdateOfOneInstanceAreEachOneUndoStep()
	{
		graph.insert("worth-100k.json", worth(3, 250000), 40, 40);

		graph.updateInstance("i1", worth(4, 500000));
		assertEquals(500000, node("number").getSettings().get("value").getAsInt());
		graph.decouple("i1");
		assertNull(node("number").getInstance());

		assertTrue(graph.undo());
		assertEquals("i1", node("number").getInstance());
		assertTrue(graph.undo());
		assertEquals(250000, node("number").getSettings().get("value").getAsInt());
	}

	@Test
	public void anInsertAsPlainNodesGivesNodesWithNoLinkInOneUndoStep()
	{
		List<String> ids = graph.insertPlain(worth(3, 250000), 40, 40);

		assertEquals(Arrays.asList("gePrice", "number", "greater"), ids);
		assertNull(node("number").getInstance());
		assertEquals(Arrays.asList(new Wire("gePrice", "greater", "left"), new Wire("number", "greater", "right")), graph.wires());
		assertTrue(graph.undo());
		assertEquals(Arrays.asList("and", "qty"), ids());
	}

	@Test
	public void aLinkMakesTheSelectionAnInstanceOfTheNewTemplateInOneUndoStep()
	{
		String instance = graph.link(Arrays.asList("and", "qty"), "pair.json");

		assertEquals("i1", instance);
		assertEquals("i1", node("qty").getInstance());
		assertEquals("pair.json", graph.instances().get("i1").getTemplate());
		assertTrue(graph.undo());
		assertNull(node("qty").getInstance());
	}
}
