package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class NodeCatalogTest
{
	@Test
	public void everyTypeWithItsDefaultSettingsLoadsWithNoErrors()
	{
		FilterLoader loader = new FilterLoader(new Gson());
		assertEquals(82, NodeCatalog.types().size());
		for (String type : NodeCatalog.types())
		{
			JsonObject node = NodeCatalog.defaults(type);
			node.addProperty("id", "n");
			node.addProperty("type", type);
			JsonArray nodes = new JsonArray();
			nodes.add(node);
			JsonObject file = new JsonObject();
			file.addProperty("format", 1);
			file.addProperty("flow", "pass");
			file.addProperty("stateScope", "session");
			file.add("nodes", nodes);
			file.add("connections", new JsonArray());

			LoadResult result = loader.load(file.toString());

			assertTrue(type + ": " + result.getErrors(), result.getErrors().isEmpty());
		}
	}

	@Test
	public void eachChoiceOfEachSettingLoadsWithNoErrors()
	{
		FilterLoader loader = new FilterLoader(new Gson());
		for (String type : NodeCatalog.types())
		{
			for (String key : NodeCatalog.defaults(type).keySet())
			{
				for (String choice : NodeCatalog.choices(type, key))
				{
					JsonObject node = NodeCatalog.defaults(type);
					node.addProperty("id", "n");
					node.addProperty("type", type);
					node.addProperty(key, choice);
					JsonArray nodes = new JsonArray();
					nodes.add(node);
					JsonObject file = new JsonObject();
					file.addProperty("format", 1);
					file.addProperty("flow", "pass");
					file.addProperty("stateScope", "session");
					file.add("nodes", nodes);
					file.add("connections", new JsonArray());

					LoadResult result = loader.load(file.toString());

					assertTrue(type + " " + key + "=" + choice + ": " + result.getErrors(), result.getErrors().isEmpty());
				}
			}
		}
	}

	@Test
	public void eachEndOfEachNumberRangeLoadsAndOnePastItIsALoadError()
	{
		FilterLoader loader = new FilterLoader(new Gson());
		int ranges = 0;
		for (String type : NodeCatalog.types())
		{
			for (String key : NodeCatalog.defaults(type).keySet())
			{
				SettingRange range = NodeCatalog.range(type, key);
				if (range == null)
				{
					continue;
				}
				ranges++;
				assertTrue(type + " " + key + " min", errors(loader, type, key, range.getMin()).isEmpty());
				assertTrue(type + " " + key + " max", errors(loader, type, key, range.getMax()).isEmpty());
				assertFalse(type + " " + key + " below", errors(loader, type, key, range.getMin() - 1).isEmpty());
				assertFalse(type + " " + key + " above", errors(loader, type, key, range.getMax() + 1).isEmpty());
			}
		}
		assertEquals(9, ranges);
		assertEquals(new SettingRange(1, 10), NodeCatalog.range("style.border", "width"));
		assertEquals(null, NodeCatalog.range("style.border", "colour"));
	}

	private static java.util.List<String> errors(FilterLoader loader, String type, String key, int value)
	{
		JsonObject node = NodeCatalog.defaults(type);
		node.addProperty("id", "n");
		node.addProperty("type", type);
		node.addProperty(key, value);
		JsonArray nodes = new JsonArray();
		nodes.add(node);
		JsonObject file = new JsonObject();
		file.addProperty("format", 1);
		file.addProperty("flow", "pass");
		file.addProperty("stateScope", "session");
		file.add("nodes", nodes);
		file.add("connections", new JsonArray());
		return loader.load(file.toString()).getErrors();
	}

	@Test
	public void theCatalogGivesThePortsOfEachTypeInOrder()
	{
		Map<String, String> compare = new LinkedHashMap<>();
		compare.put("left", "number");
		compare.put("right", "number");
		assertEquals(compare, NodeCatalog.inputs("compare.greater"));
		assertEquals(Arrays.asList("set", "value"), new java.util.ArrayList<>(NodeCatalog.inputs("state.variable").keySet()));
		assertEquals("boolean", NodeCatalog.outputType("compare.greater"));
		assertEquals(null, NodeCatalog.outputType("style.label"));
		assertEquals("text", NodeCatalog.outputType("item.ownershipText"));
		assertTrue(NodeCatalog.inputs("item.ownershipText").isEmpty());
	}

	@Test
	public void aSettingWithAFixedListOfValuesGivesItsChoicesInOrder()
	{
		assertEquals(Arrays.asList("seconds", "ticks", "pie"), NodeCatalog.choices("style.despawnCountdown", "show"));
		assertEquals(Arrays.asList("start", "end"), NodeCatalog.choices("style.despawnCountdown", "position"));
		assertEquals(Arrays.asList("label", "labelAndBeam"), NodeCatalog.choices("style.hideLabel", "hide"));
	}

	@Test
	public void aFreeTextSettingHasNoChoices()
	{
		assertEquals(Collections.emptyList(), NodeCatalog.choices("style.despawnCountdown", "colour"));
		assertEquals(Collections.emptyList(), NodeCatalog.choices("style.label", "text"));
	}

	@Test
	public void theInventoryLabelOffersThreeCornersAndNotTheTopLeft()
	{
		assertEquals(Arrays.asList("bottomLeft", "bottomRight", "topRight"), NodeCatalog.choices("inventory.label", "position"));
	}

	@Test
	public void aNewSoundNodePlaysTheGeTradeSoundAt75Percent()
	{
		JsonObject sound = NodeCatalog.defaults("style.sound");

		assertEquals(3925, sound.get("soundId").getAsInt());
		assertEquals(75, sound.get("volume").getAsInt());
	}

	@Test
	public void aNewLookupNodeNamesNatureRune()
	{
		assertEquals(561, NodeCatalog.defaults("lookup.gePrice").get("item").getAsInt());
		assertEquals(561, NodeCatalog.defaults("lookup.haPrice").get("item").getAsInt());
		assertEquals(561, NodeCatalog.defaults("lookup.tradeable").get("item").getAsInt());
	}

	@Test
	public void eachNodeThatCanGiveNoValueOffersNoValueIsZeroTurnedOff()
	{
		Set<String> expected = new HashSet<>(Arrays.asList(
			"item.charges", "item.chargesText", "item.gePrice", "item.stackGeValue", "lookup.gePrice",
			"item.ticksToDespawn", "state.variable", "text.toNumber", "text.fromNumber",
			"math.add", "math.subtract", "math.multiply", "math.minimum", "math.maximum", "math.divide", "npc.level"));
		Set<String> offered = new HashSet<>();
		for (String type : NodeCatalog.types())
		{
			JsonObject defaults = NodeCatalog.defaults(type);
			if (defaults.has("noValueIsZero"))
			{
				assertFalse(type, defaults.get("noValueIsZero").getAsBoolean());
				offered.add(type);
			}
		}

		assertEquals(expected, offered);
	}
}
