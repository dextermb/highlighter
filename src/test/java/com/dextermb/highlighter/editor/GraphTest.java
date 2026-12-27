package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.LoadResult;
import com.dextermb.highlighter.library.NewFilter;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class GraphTest
{
	private final Gson gson = new Gson();
	private final Graph graph = Graph.parse(gson, NewFilter.json(gson, "Test"));

	private List<String> ids()
	{
		List<String> ids = new ArrayList<>();
		graph.nodes().forEach(node -> ids.add(node.getId()));
		return ids;
	}

	private LoadResult load()
	{
		return new FilterLoader(gson).load(graph.toJson(gson));
	}

	@Test
	public void aNewNodeGetsAFreeIdFromTheLastPartOfItsType()
	{
		assertEquals("name", graph.addNode("item.name", 10, 20));
		assertEquals("name-2", graph.addNode("item.name", 10, 80));
		assertEquals("wildcard", graph.addNode("text.wildcard", 200, 20));

		assertEquals(Arrays.asList("name", "name-2", "wildcard"), ids());
		assertEquals(80, graph.nodes().get(1).getY());
		assertTrue(load().getErrors().toString(), load().getErrors().isEmpty());
	}

	@Test
	public void aWireIntoAnInputReplacesTheOldWireAndAWrongTypeIsRefused()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("text", 0, 100);
		graph.addNode("item.quantity", 0, 200);
		graph.addNode("text.contains", 200, 0);

		assertTrue(graph.connect("name", "contains", "text"));
		assertTrue(graph.connect("text", "contains", "text"));
		assertEquals(false, graph.connect("quantity", "contains", "part"));

		assertEquals(Arrays.asList(new Wire("text", "contains", "text")), graph.wires());
		assertTrue(load().getErrors().toString(), load().getErrors().isEmpty());
	}

	@Test
	public void theSourcesOfAnInputAreTheOutputsThatFitInFileOrderWithNoCycleAndNotTheNodeItself()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("item.quantity", 0, 100);
		graph.addNode("text.contains", 200, 0);
		graph.addNode("logic.and", 400, 0);
		graph.addNode("logic.and", 600, 0);
		graph.connect("and", "and-2", "a");

		assertEquals(Arrays.asList("name"), graph.sources("contains", "text"));
		assertEquals(Arrays.asList("contains"), graph.sources("and", "a"));
		assertEquals(Arrays.asList("contains", "and"), graph.sources("and-2", "b"));
	}

	@Test
	public void oneUndoPutsBackADisconnectAndOnePutsBackADisconnectAll()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("text.contains", 200, 0);
		graph.addNode("logic.and", 400, 0);
		graph.connect("name", "contains", "text");
		graph.connect("contains", "and", "a");
		List<Wire> wired = graph.wires();

		graph.disconnect("contains", "text");
		assertTrue(graph.undo());
		assertEquals(wired, graph.wires());

		graph.disconnectAll(Arrays.asList("contains"));
		assertTrue(graph.undo());
		assertEquals(wired, graph.wires());
	}

	@Test
	public void oneUndoPutsBackADeleteWithItsWires()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("text.contains", 200, 0);
		graph.connect("name", "contains", "text");

		graph.deleteNodes(Arrays.asList("contains"));
		assertTrue(graph.undo());

		assertEquals(Arrays.asList("name", "contains"), ids());
		assertEquals(Arrays.asList(new Wire("name", "contains", "text")), graph.wires());
		assertEquals(false, graph.undo());
	}

	@Test
	public void aWireThatMakesACycleIsRefused()
	{
		graph.addNode("logic.not", 0, 0);
		graph.addNode("logic.not", 200, 0);
		assertTrue(graph.connect("not", "not-2", "in"));

		assertEquals(false, graph.connect("not-2", "not", "in"));
		assertEquals(false, graph.connect("not", "not", "in"));
		assertEquals(1, graph.wires().size());
	}

	@Test
	public void aDeleteRemovesTheNodeAndItsWiresAndUndoPutsThemBack()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("text.wildcard", 200, 0);
		graph.addNode("style.label", 400, 0);
		graph.connect("name", "wildcard", "text");
		graph.connect("wildcard", "label", "when");

		graph.deleteNode("wildcard");

		assertEquals(Arrays.asList("name", "label"), ids());
		assertTrue(graph.wires().isEmpty());

		assertTrue(graph.undo());

		assertEquals(Arrays.asList("name", "wildcard", "label"), ids());
		assertEquals(2, graph.wires().size());
	}

	@Test
	public void aDisconnectRemovesTheWireIntoOneInput()
	{
		graph.addNode("text", 0, 0);
		graph.addNode("text.contains", 200, 0);
		graph.connect("text", "contains", "text");
		graph.connect("text", "contains", "part");

		graph.disconnect("contains", "text");

		assertEquals(Arrays.asList(new Wire("text", "contains", "part")), graph.wires());
	}

	@Test
	public void theEditorChangesASettingAPlaceAndTheNameFlowAndScope()
	{
		graph.addNode("text.wildcard", 0, 0);

		graph.setSetting("wildcard", "pattern", new com.google.gson.JsonPrimitive("*rune*"));
		graph.move("wildcard", 30, 40);
		graph.setName("Runes");
		graph.setFlow("stop");
		graph.setStateScope("bank");

		GraphNode node = graph.nodes().get(0);
		assertEquals("*rune*", node.getSettings().get("pattern").getAsString());
		assertEquals(30, node.getX());
		assertEquals(40, node.getY());
		assertEquals("Runes", graph.getName());
		assertEquals("stop", graph.getFlow());
		assertEquals("bank", graph.getStateScope());
		LoadResult result = load();
		assertTrue(result.getErrors().toString(), result.getErrors().isEmpty());
		assertEquals("Runes", result.getFilter().getName());
		assertTrue(result.getFilter().stops());
	}

	@Test
	public void aFileThatIsNotAJsonObjectGivesNoGraph()
	{
		assertEquals(null, Graph.parse(gson, "{ not json"));
		assertEquals(null, Graph.parse(gson, "[]"));
		assertEquals(null, Graph.parse(gson, ""));
	}

	@Test
	public void nodesWithNoPlaceGetPlacesThatDoNotOverlap()
	{
		Graph written = Graph.parse(gson, ("{'format': 1, 'name': 'Hand', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'a', 'type': 'item.name'}, {'id': 'b', 'type': 'item.quantity'}, {'id': 'c', 'type': 'item.id', 'x': 500, 'y': 600}],"
			+ "'connections': []}").replace('\'', '"'));

		List<GraphNode> nodes = written.nodes();
		java.util.Set<String> places = new java.util.HashSet<>();
		nodes.forEach(node -> places.add(node.getX() + "," + node.getY()));
		assertEquals(3, places.size());
		assertEquals(500, nodes.get(2).getX());
		assertEquals(600, nodes.get(2).getY());
	}

	@Test
	public void aFormatInputTakesAWireOfEachType()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("item.haPrice", 0, 100);
		graph.addNode("item.noted", 0, 200);
		graph.addNode("text.format", 200, 0);

		assertTrue(graph.connect("name", "format", "a"));
		assertTrue(graph.connect("haPrice", "format", "b"));
		assertTrue(graph.connect("noted", "format", "c"));
		assertTrue(load().getErrors().toString(), load().getErrors().isEmpty());
	}

	@Test
	public void aGroupMovesByOneStepAndKeepsItsShapeAtTheEdge()
	{
		graph.addNode("item.name", 10, 20);
		graph.addNode("item.quantity", 100, 50);
		graph.addNode("item.id", 300, 300);
		List<String> group = Arrays.asList("name", "quantity");

		assertEquals(new java.awt.Point(5, 7), graph.moveAll(group, 5, 7));
		assertEquals(new java.awt.Point(-15, -27), graph.moveAll(group, -50, -50));

		List<GraphNode> nodes = graph.nodes();
		assertEquals(Arrays.asList(0, 0, 90, 30, 300, 300), Arrays.asList(
			nodes.get(0).getX(), nodes.get(0).getY(), nodes.get(1).getX(), nodes.get(1).getY(), nodes.get(2).getX(), nodes.get(2).getY()));
	}

	@Test
	public void aGroupDeleteRemovesEachNodeAndItsWiresAndOneUndoPutsAllOfThemBack()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("text.wildcard", 200, 0);
		graph.addNode("style.label", 400, 0);
		graph.addNode("item.quantity", 0, 200);
		graph.connect("name", "wildcard", "text");
		graph.connect("wildcard", "label", "when");

		graph.deleteNodes(Arrays.asList("name", "wildcard"));

		assertEquals(Arrays.asList("label", "quantity"), ids());
		assertTrue(graph.wires().isEmpty());

		assertTrue(graph.undo());
		assertEquals(Arrays.asList("name", "wildcard", "label", "quantity"), ids());
		assertEquals(2, graph.wires().size());
		assertEquals(false, graph.undo());
	}

	@Test
	public void aGroupCopyKeepsTheSettingsAndTheWiresInsideTheGroupOnly()
	{
		graph.addNode("item.name", 0, 0);
		graph.addNode("text.wildcard", 200, 0);
		graph.addNode("style.label", 400, 0);
		graph.setSetting("wildcard", "pattern", new com.google.gson.JsonPrimitive("*rune*"));
		graph.connect("name", "wildcard", "text");
		graph.connect("wildcard", "label", "when");

		assertEquals(Arrays.asList("wildcard-2", "label-2"), graph.duplicate(Arrays.asList("wildcard", "label"), 24, 24));

		GraphNode copy = graph.nodes().get(3);
		assertEquals("wildcard-2", copy.getId());
		assertEquals("*rune*", copy.getSettings().get("pattern").getAsString());
		assertEquals(224, copy.getX());
		assertEquals(24, copy.getY());
		assertEquals(Arrays.asList(new Wire("name", "wildcard", "text"), new Wire("wildcard", "label", "when"),
			new Wire("wildcard-2", "label-2", "when")), graph.wires());
		assertTrue(load().getErrors().toString(), load().getErrors().isEmpty());
	}

	@Test
	public void aSoundNodeSavedBeforeTheVolumeSettingShowsTheDefaultVolume()
	{
		Graph old = Graph.parse(gson, "{\"format\": 1, \"nodes\": [{\"id\": \"ding\", \"type\": \"style.sound\", \"soundId\": 2114}]}");

		GraphNode node = old.nodes().get(0);

		assertEquals(Arrays.asList("soundId", "volume"), new ArrayList<>(node.getSettings().keySet()));
		assertEquals(2114, node.getSettings().get("soundId").getAsInt());
		assertEquals(75, node.getSettings().get("volume").getAsInt());
	}

	@Test
	public void aNewAndNodeShowsTheTwoPortsAAndB()
	{
		graph.addNode("logic.and", 0, 0);

		assertEquals(Arrays.asList("a", "b"), new ArrayList<>(graph.inputs("and").keySet()));
		assertEquals("boolean", graph.inputs("and").get("b"));
	}

	@Test
	public void anAndNodeShowsOneFreePortBelowItsWiredPorts()
	{
		graph.addNode("boolean", 0, 0);
		graph.addNode("logic.and", 200, 0);
		assertTrue(graph.connect("boolean", "and", "a"));
		assertTrue(graph.connect("boolean", "and", "b"));

		assertEquals(Arrays.asList("a", "b", "c"), new ArrayList<>(graph.inputs("and").keySet()));
		assertTrue(graph.connect("boolean", "and", "c"));
		assertEquals(Arrays.asList("a", "b", "c", "d"), new ArrayList<>(graph.inputs("and").keySet()));
		assertTrue(load().getErrors().toString(), load().getErrors().isEmpty());
	}

	@Test
	public void aDisconnectFromAnAndNodeMovesTheLowerWiresUpAndKeepsTheirOrder()
	{
		graph.addNode("boolean", 0, 0);
		graph.addNode("boolean", 0, 100);
		graph.addNode("boolean", 0, 200);
		graph.addNode("logic.and", 200, 0);
		graph.connect("boolean", "and", "a");
		graph.connect("boolean-2", "and", "b");
		graph.connect("boolean-3", "and", "c");

		graph.disconnect("and", "b");

		assertEquals(Arrays.asList(new Wire("boolean", "and", "a"), new Wire("boolean-3", "and", "b")), graph.wires());
		assertEquals(Arrays.asList("a", "b", "c"), new ArrayList<>(graph.inputs("and").keySet()));
	}

	@Test
	public void aDeleteOfTheNodeThatFeedsAMovesTheOtherWiresUp()
	{
		graph.addNode("boolean", 0, 0);
		graph.addNode("boolean", 0, 100);
		graph.addNode("logic.or", 200, 0);
		graph.connect("boolean", "or", "a");
		graph.connect("boolean-2", "or", "b");

		graph.deleteNode("boolean");

		assertEquals(Arrays.asList(new Wire("boolean-2", "or", "a")), graph.wires());
		assertTrue(graph.undo());
		assertEquals(Arrays.asList(new Wire("boolean", "or", "a"), new Wire("boolean-2", "or", "b")), graph.wires());
	}

	@Test
	public void aWireIntoAPortBelowTheFreePortLandsOnTheFreePort()
	{
		graph.addNode("boolean", 0, 0);
		graph.addNode("boolean", 0, 100);
		graph.addNode("logic.and", 200, 0);
		graph.connect("boolean", "and", "a");

		assertTrue(graph.connect("boolean-2", "and", "e"));

		assertEquals(Arrays.asList(new Wire("boolean", "and", "a"), new Wire("boolean-2", "and", "b")), graph.wires());
	}

	@Test
	public void disconnectAllRemovesEachWireOfTheNodesAndClosesTheGaps()
	{
		graph.addNode("boolean", 0, 0);
		graph.addNode("boolean", 0, 100);
		graph.addNode("boolean", 0, 200);
		graph.addNode("logic.and", 200, 0);
		graph.addNode("logic.or", 200, 200);
		graph.connect("boolean", "and", "a");
		graph.connect("boolean-2", "and", "b");
		graph.connect("boolean-3", "and", "c");
		graph.connect("boolean", "or", "a");
		graph.connect("boolean-3", "or", "b");

		graph.disconnectAll(Arrays.asList("and", "boolean"));

		assertEquals(Arrays.asList(new Wire("boolean-3", "or", "a")), graph.wires());
	}
}
