package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.Place;
import com.google.gson.Gson;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PreviewTest
{
	private final FilterLoader loader = new FilterLoader(new Gson());
	private final FilterEngine engine = new FilterEngine();

	private static final String RUNES = ("{'format': 1, 'name': 'Runes', 'flow': 'pass', 'stateScope': 'session',"
		+ "'nodes': [{'id': 'name', 'type': 'item.name'}, {'id': 'rune', 'type': 'text.wildcard', 'pattern': '*rune*'},"
		+ "{'id': 'colour', 'type': 'style.textColour', 'colour': '#FF00FF'}, {'id': 'label', 'type': 'style.label', 'text': 'rune!'}],"
		+ "'connections': [{'from': 'name.out', 'to': 'rune.text'}, {'from': 'rune.out', 'to': 'colour.when'},"
		+ "{'from': 'rune.out', 'to': 'label.when'}]}").replace('\'', '"');

	@Test
	public void eachStackGetsOneLineWithTheStylesThatTheGraphSets()
	{
		List<ItemValues> stacks = Arrays.asList(
			ItemValues.builder().name("Nature rune").quantity(10).build(),
			ItemValues.builder().name("Bones").quantity(1).build());

		List<String> lines = Preview.run(loader, engine, RUNES, stacks);

		assertEquals(Arrays.asList(
			"Nature rune x10: text colour #FF00FF, label 'rune!'",
			"Bones: no style"), lines);
	}

	@Test
	public void aGraphThatDoesNotLoadGivesItsErrors()
	{
		List<String> lines = Preview.run(loader, engine, "{\"format\": 1, \"name\": \"Empty\"}",
			Arrays.asList(ItemValues.builder().name("Bones").quantity(1).build()));

		assertEquals(4, lines.size());
		assertEquals(true, lines.get(0).startsWith("Error: The file has no"));
	}

	@Test
	public void everyStyleHasItsWordsInThePreview()
	{
		Gson gson = new Gson();
		Graph graph = Graph.parse(gson, com.dextermb.highlighter.library.NewFilter.json(gson, "All"));
		graph.addNode("boolean", 0, 0);
		for (String type : Arrays.asList("style.textBackground", "style.border", "style.groundMarker", "style.hideLabel",
			"style.lootBeam", "style.icon", "style.despawnCountdown", "style.sound", "style.notification", "menu.deprioritise"))
		{
			String id = graph.addNode(type, 200, 0);
			graph.connect("boolean", id, "when");
		}

		List<String> lines = Preview.run(loader, engine, graph.toJson(gson),
			Arrays.asList(ItemValues.builder().name("Bones").quantity(1).build()));

		assertEquals(Arrays.asList("Bones: background #000000, border #FFFF00 1px, ground marker, hide label,"
			+ " loot beam #FFFF00, icon, countdown seconds at end #FFFF00, sound 3925 at 75%, notification 'A highlighted item appeared', menu down"), lines);
	}

	@Test
	public void theMenuTextColourIsInThePreview()
	{
		Gson gson = new Gson();
		Graph graph = Graph.parse(gson, com.dextermb.highlighter.library.NewFilter.json(gson, "Muted"));
		graph.addNode("boolean", 0, 0);
		String id = graph.addNode("menu.mute", 200, 0);
		graph.connect("boolean", id, "when");

		List<String> lines = Preview.run(loader, engine, graph.toJson(gson),
			Arrays.asList(ItemValues.builder().name("Bones").quantity(1).build()));

		assertEquals(Arrays.asList("Bones: menu text #808080"), lines);
	}

	@Test
	public void theMenuPriorityIsInThePreview()
	{
		Gson gson = new Gson();
		Graph graph = Graph.parse(gson, com.dextermb.highlighter.library.NewFilter.json(gson, "Up"));
		graph.addNode("boolean", 0, 0);
		String id = graph.addNode("menu.prioritise", 200, 0);
		graph.connect("boolean", id, "when");

		List<String> lines = Preview.run(loader, engine, graph.toJson(gson),
			Arrays.asList(ItemValues.builder().name("Bones").quantity(1).build()));

		assertEquals(Arrays.asList("Bones: menu up 1"), lines);
	}

	@Test
	public void eachLineGivesTheTextColourForTheSwatch()
	{
		List<ItemValues> stacks = Arrays.asList(
			ItemValues.builder().name("Nature rune").quantity(10).build(),
			ItemValues.builder().name("Bones").quantity(1).build());

		List<Preview.Line> lines = Preview.lines(loader, engine, RUNES, stacks);

		assertEquals(Arrays.asList(
			new Preview.Line("Nature rune x10", "text colour #FF00FF, label 'rune!'", new Color(255, 0, 255), false),
			new Preview.Line("Bones", "no style", null, false)), lines);
	}

	@Test
	public void theInventoryOutlineAndLabelAreInThePreview()
	{
		String json = ("{'format': 1, 'name': 'Tags', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true},"
			+ "{'id': 'outline', 'type': 'inventory.outline', 'colour': '#AA00FF'},"
			+ "{'id': 'tag', 'type': 'inventory.label', 'text': 'Rune', 'colour': '#FFFFFF', 'position': 'topRight'}],"
			+ "'connections': [{'from': 'yes.out', 'to': 'outline.when'}, {'from': 'yes.out', 'to': 'tag.when'}]}").replace('\'', '"');

		List<String> lines = Preview.run(loader, engine, json,
			Arrays.asList(ItemValues.builder().name("Bones").quantity(1).build()));

		assertEquals(Arrays.asList("Bones: inventory outline #AA00FF, inventory label 'Rune'"), lines);
	}

	@Test
	public void anInventoryItemHasInventoryAfterItsName()
	{
		List<String> lines = Preview.run(loader, engine, RUNES, Arrays.asList(
			ItemValues.builder().name("Nature rune").quantity(10).build(),
			ItemValues.builder().name("Nature rune").quantity(10).place(Place.INVENTORY).build()));

		assertEquals(Arrays.asList(
			"Nature rune x10: text colour #FF00FF, label 'rune!'",
			"Nature rune x10 (inventory): text colour #FF00FF, label 'rune!'"), lines);
	}
}
