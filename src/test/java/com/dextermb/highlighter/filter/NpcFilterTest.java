package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import java.awt.Color;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class NpcFilterTest
{
	private static final NpcValues GOBLIN = NpcValues.builder().id(3028).name("Goblin").level(2).size(1).build();
	private static final NpcValues MAN = NpcValues.builder().id(3106).name("Man").level(2).size(1).build();

	private final FilterLoader loader = new FilterLoader(new Gson());
	private final FilterEngine engine = new FilterEngine();

	private List<Filter> load(String flow, String nodes, String connections)
	{
		String json = ("{'format': 1, 'name': 'Test', 'flow': '" + flow + "', 'stateScope': 'logout',"
			+ "'nodes': [" + nodes + "], 'connections': [" + connections + "]}").replace('\'', '"');
		LoadResult result = loader.load(json);
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return Collections.singletonList(result.getFilter());
	}

	private List<Filter> goblinOutline()
	{
		return load("pass",
			"{'id': 'name', 'type': 'npc.name'},"
				+ "{'id': 'match', 'type': 'text.wildcard', 'pattern': 'goblin*'},"
				+ "{'id': 'outline', 'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 3, 'feather': 1}",
			"{'from': 'name.out', 'to': 'match.text'}, {'from': 'match.out', 'to': 'outline.when'}");
	}

	@Test
	public void aFilterOnTheNpcNameOutlinesAMatchingNpc()
	{
		Display display = engine.apply(goblinOutline(), GOBLIN);

		assertEquals(new NpcOutline(new Color(0xFF6A3D), 3, 1), display.getNpcOutline());
		assertNull(engine.apply(goblinOutline(), MAN).getNpcOutline());
	}

	private List<Filter> stopThatColoursEachItem()
	{
		return load("stop",
			"{'id': 'yes', 'type': 'boolean', 'value': true},"
				+ "{'id': 'colour', 'type': 'style.textColour', 'colour': '#FF00FF'}",
			"{'from': 'yes.out', 'to': 'colour.when'}");
	}

	private boolean matches(NpcValues npc, String nodes, String connections)
	{
		List<Filter> filters = load("pass",
			nodes + ", {'id': 'hit', 'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 2, 'feather': 0}",
			connections);
		return engine.apply(filters, npc).getNpcOutline() != null;
	}

	private boolean compares(String valueNode, long right, NpcValues npc)
	{
		return matches(npc,
			"{'id': 'value', " + valueNode + "}, {'id': 'right', 'type': 'number', 'value': " + right + "},"
				+ "{'id': 'test', 'type': 'compare.equals'}",
			"{'from': 'value.out', 'to': 'test.left'}, {'from': 'right.out', 'to': 'test.right'},"
				+ "{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void theIdNodeGivesTheIdOfTheNpc()
	{
		assertTrue(compares("'type': 'npc.id'", 3028, GOBLIN));
		assertFalse(compares("'type': 'npc.id'", 3028, MAN));
	}

	@Test
	public void theLevelNodeGivesTheCombatLevelAndNoValueForLevel0()
	{
		NpcValues banker = NpcValues.builder().id(1613).name("Banker").level(0).size(1).build();

		assertTrue(compares("'type': 'npc.level'", 2, GOBLIN));
		assertFalse(compares("'type': 'npc.level'", 0, banker));
		assertTrue(compares("'type': 'npc.level', 'noValueIsZero': true", 0, banker));
	}

	@Test
	public void theSizeNodeGivesTheTilesOnOneSide()
	{
		NpcValues vorkath = NpcValues.builder().id(8061).name("Vorkath").level(732).size(7).build();

		assertTrue(compares("'type': 'npc.size'", 7, vorkath));
		assertFalse(compares("'type': 'npc.size'", 7, GOBLIN));
	}

	private boolean flag(String type, NpcValues npc)
	{
		return matches(npc, "{'id': 'flag', 'type': '" + type + "'}", "{'from': 'flag.out', 'to': 'hit.when'}");
	}

	@Test
	public void theFollowerAndDeadNodesGiveTheFlagsOfTheNpc()
	{
		NpcValues pet = NpcValues.builder().id(8029).name("Vorki").size(1).follower(true).build();
		NpcValues dying = GOBLIN.toBuilder().dead(true).build();

		assertTrue(flag("npc.follower", pet));
		assertFalse(flag("npc.follower", GOBLIN));
		assertTrue(flag("npc.dead", dying));
		assertFalse(flag("npc.dead", GOBLIN));
	}

	@Test
	public void theSlayerTaskNodeGivesTheTaskFlagOfTheNpc()
	{
		NpcValues onTask = GOBLIN.toBuilder().slayerTask(true).build();

		assertTrue(flag("npc.slayerTask", onTask));
		assertFalse(flag("npc.slayerTask", GOBLIN));
	}

	@Test
	public void theSlayerTaskNodeFeedingAnItemStyleIsALoadError()
	{
		assertEquals(Collections.singletonList("Node 'task' gives an NPC value, but node 'colour' styles an item"),
			errors("{'id': 'task', 'type': 'npc.slayerTask'},"
					+ "{'id': 'colour', 'type': 'style.textColour', 'colour': '#FF00FF'}",
				"{'from': 'task.out', 'to': 'colour.when'}"));
	}

	@Test
	public void matchNpcMatchesTheChosenIdOnly()
	{
		String matchGoblin = "{'id': 'flag', 'type': 'npc.match', 'npc': 3028}";

		assertTrue(matches(GOBLIN, matchGoblin, "{'from': 'flag.out', 'to': 'hit.when'}"));
		assertFalse(matches(MAN, matchGoblin, "{'from': 'flag.out', 'to': 'hit.when'}"));
	}

	@Test
	public void matchNpcFeedingAnItemStyleIsALoadError()
	{
		assertEquals(Collections.singletonList("Node 'flag' gives an NPC value, but node 'colour' styles an item"),
			errors("{'id': 'flag', 'type': 'npc.match', 'npc': 3028},"
					+ "{'id': 'colour', 'type': 'style.textColour', 'colour': '#FF00FF'}",
				"{'from': 'flag.out', 'to': 'colour.when'}"));
	}

	private Display styleEachNpc(String styleNode)
	{
		return engine.apply(load("pass",
			"{'id': 'yes', 'type': 'boolean', 'value': true}, {'id': 'style', " + styleNode + "}",
			"{'from': 'yes.out', 'to': 'style.when'}"), GOBLIN);
	}

	@Test
	public void theTileNodeSetsItsShapeColoursAndWidth()
	{
		Display display = styleEachNpc("'type': 'npc.tile', 'shape': 'southWestTrueTile',"
			+ " 'outlineColour': '#FF6A3D', 'fillColour': '#00FF00', 'fillOpacity': 20, 'width': 3");

		assertEquals(new NpcTile(NpcTileShape.SOUTH_WEST_TRUE_TILE, new Color(0xFF6A3D), new Color(0, 255, 0, 51), 3),
			display.getNpcTile());
	}

	@Test
	public void aTileShapeThatIsNotOneOfTheFourIsALoadError()
	{
		assertEquals(Collections.singletonList("Node 'tile' has a 'shape' that is not 'tile', 'trueTile',"
				+ " 'southWestTile' or 'southWestTrueTile': 'hull'"),
			errors("{'id': 'tile', 'type': 'npc.tile', 'shape': 'hull',"
				+ " 'outlineColour': '#FF6A3D', 'fillColour': '#FF6A3D', 'fillOpacity': 20, 'width': 2}", ""));
	}

	@Test
	public void theHideNodeHidesTheNpc()
	{
		assertTrue(styleEachNpc("'type': 'npc.hide'").isNpcHidden());
		assertFalse(styleEachNpc("'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 2, 'feather': 0").isNpcHidden());
	}

	@Test
	public void aStopForAnNpcEndsItsOwnGroupOnly()
	{
		List<Filter> hideAndStop = load("stop",
			"{'id': 'yes', 'type': 'boolean', 'value': true}, {'id': 'hide', 'type': 'npc.hide'}",
			"{'from': 'yes.out', 'to': 'hide.when'}");
		FilterGroup first = new FilterGroup("First", concat(hideAndStop, goblinOutline()));
		FilterGroup second = new FilterGroup("Second", goblinOutline());

		Display display = engine.applyGroups(java.util.Arrays.asList(first, second), GOBLIN);

		assertTrue(display.isNpcHidden());
		assertEquals(new NpcOutline(new Color(0xFF6A3D), 3, 1), display.getNpcOutline());
		assertNull(engine.applyGroups(Collections.singletonList(first), GOBLIN).getNpcOutline());
	}

	@Test
	public void anOutlineWidthOrFeatherOutOfItsRangeIsALoadError()
	{
		assertEquals(1, errors("{'id': 'o', 'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 11, 'feather': 0}", "").size());
		assertEquals(1, errors("{'id': 'o', 'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 2, 'feather': 5}", "").size());
	}

	private static List<Filter> concat(List<Filter> a, List<Filter> b)
	{
		List<Filter> all = new java.util.ArrayList<>(a);
		all.addAll(b);
		return all;
	}

	private List<String> errors(String nodes, String connections)
	{
		String json = ("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [" + nodes + "], 'connections': [" + connections + "]}").replace('\'', '"');
		return loader.load(json).getErrors();
	}

	@Test
	public void anNpcValueThatFeedsAnItemStyleIsALoadError()
	{
		assertEquals(Collections.singletonList("Node 'name' gives an NPC value, but node 'colour' styles an item"),
			errors("{'id': 'name', 'type': 'npc.name'},"
					+ "{'id': 'match', 'type': 'text.wildcard', 'pattern': 'goblin*'},"
					+ "{'id': 'colour', 'type': 'style.textColour', 'colour': '#FF00FF'}",
				"{'from': 'name.out', 'to': 'match.text'}, {'from': 'match.out', 'to': 'colour.when'}"));
	}

	@Test
	public void anItemValueOrAPlaceThatFeedsAnNpcStyleIsALoadError()
	{
		assertEquals(Collections.singletonList("Node 'name' gives an item value, but node 'outline' styles an NPC"),
			errors("{'id': 'name', 'type': 'item.name'},"
					+ "{'id': 'match', 'type': 'text.wildcard', 'pattern': '*'},"
					+ "{'id': 'outline', 'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 2, 'feather': 0}",
				"{'from': 'name.out', 'to': 'match.text'}, {'from': 'match.out', 'to': 'outline.when'}"));
		assertEquals(Collections.singletonList("Node 'ground' gives an item value, but node 'outline' styles an NPC"),
			errors("{'id': 'ground', 'type': 'item.onGround'},"
					+ "{'id': 'outline', 'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 2, 'feather': 0}",
				"{'from': 'ground.out', 'to': 'outline.when'}"));
	}

	@Test
	public void aSharedNodeCanFeedAnItemChainAndAnNpcChain()
	{
		assertEquals(Collections.emptyList(),
			errors("{'id': 'yes', 'type': 'boolean', 'value': true},"
					+ "{'id': 'outline', 'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 2, 'feather': 0},"
					+ "{'id': 'colour', 'type': 'style.textColour', 'colour': '#FF00FF'}",
				"{'from': 'yes.out', 'to': 'outline.when'}, {'from': 'yes.out', 'to': 'colour.when'}"));
	}

	@Test
	public void anItemStyleDoesNothingForAnNpcAndDoesNotStopItsGroup()
	{
		List<Filter> filters = new java.util.ArrayList<>(stopThatColoursEachItem());
		filters.addAll(goblinOutline());

		Display display = engine.apply(filters, GOBLIN);

		assertNull(display.getTextColour());
		assertEquals(new NpcOutline(new Color(0xFF6A3D), 3, 1), display.getNpcOutline());
	}

	@Test
	public void anNpcStyleDoesNothingForAnItemAndDoesNotStopItsGroup()
	{
		List<Filter> filters = new java.util.ArrayList<>(load("stop",
			"{'id': 'yes', 'type': 'boolean', 'value': true},"
				+ "{'id': 'outline', 'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 3, 'feather': 1}",
			"{'from': 'yes.out', 'to': 'outline.when'}"));
		filters.addAll(stopThatColoursEachItem());

		Display display = engine.apply(filters, ItemValues.builder().name("Coins").quantity(1).build());

		assertNull(display.getNpcOutline());
		assertEquals(new Color(0xFF00FF), display.getTextColour());
	}
}
