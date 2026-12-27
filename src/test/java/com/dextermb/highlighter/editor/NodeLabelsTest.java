package com.dextermb.highlighter.editor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import com.dextermb.highlighter.filter.NodeCatalog;
import org.junit.Test;

public class NodeLabelsTest
{
	@Test
	public void aNodeShowsAWordNameInPlaceOfItsType()
	{
		assertEquals("HA value", NodeLabels.name("item.haPrice"));
		assertEquals("Wildcard match", NodeLabels.name("text.wildcard"));
	}

	@Test
	public void theTwoOwnershipNodesHaveNamesThatTellThemApart()
	{
		assertEquals("Owned by", NodeLabels.name("item.ownership"));
		assertEquals("Match", NodeLabels.output("item.ownership"));
		assertEquals("Ownership text", NodeLabels.name("item.ownershipText"));
		assertEquals("Text", NodeLabels.output("item.ownershipText"));

		assertEquals(Arrays.asList("item.ownership", "item.ownershipText"),
			NodeLabels.palette(NodeCatalog.types(), "own").get("Item"));
	}

	@Test
	public void eachChoiceOfASettingHasWords()
	{
		assertEquals("Seconds", NodeLabels.choice("seconds"));
		assertEquals("Pie", NodeLabels.choice("pie"));
		assertEquals("Start of label", NodeLabels.choice("start"));
		assertEquals("End of label", NodeLabels.choice("end"));
		assertEquals("Label and beam", NodeLabels.choice("labelAndBeam"));
	}

	@Test
	public void theDespawnCountdownIsInTheStyleAndMenuGroup()
	{
		assertEquals("Despawn countdown", NodeLabels.name("style.despawnCountdown"));
		assertEquals("Style and menu", NodeLabels.heading("style.despawnCountdown"));
	}

	@Test
	public void theTwoMenuTextNodesHaveWordNamesInTheStyleAndMenuGroup()
	{
		assertEquals("Mute menu text", NodeLabels.name("menu.mute"));
		assertEquals("Menu text colour", NodeLabels.name("menu.textColour"));
		assertEquals(Arrays.asList("menu.mute", "menu.textColour"),
			NodeLabels.palette(NodeCatalog.types(), "menu text").get("Style and menu"));
	}

	@Test
	public void theTwoMenuOrderNodesSayWhichWayTheyMoveTheItem()
	{
		assertEquals("Move down in menu", NodeLabels.name("menu.deprioritise"));
		assertEquals("Move up in menu", NodeLabels.name("menu.prioritise"));
		assertEquals("Style and menu", NodeLabels.heading("menu.prioritise"));
	}

	@Test
	public void thePaletteGroupsTheTypesUnderHeadingsInAFixedOrder()
	{
		Map<String, List<String>> expected = new LinkedHashMap<>();
		expected.put("Item", Arrays.asList("item.haPrice", "item.name"));
		expected.put("Logic", Collections.singletonList("logic.and"));
		expected.put("Text", Collections.singletonList("text.wildcard"));
		expected.put("Style and menu", Arrays.asList("style.textColour", "menu.deprioritise"));

		Map<String, List<String>> palette = NodeLabels.palette(Arrays.asList(
			"style.textColour", "text.wildcard", "item.haPrice", "logic.and", "menu.deprioritise", "item.name"), "");

		assertEquals(expected, palette);
		assertEquals(new ArrayList<>(expected.keySet()), new ArrayList<>(palette.keySet()));
	}

	@Test
	public void aSearchKeepsTheTypesWhoseNameHasTheText()
	{
		Map<String, List<String>> expected = new LinkedHashMap<>();
		expected.put("Item", Arrays.asList("item.haPrice", "item.stackGeValue"));

		assertEquals(expected, NodeLabels.palette(Arrays.asList("item.haPrice", "item.name", "item.stackGeValue", "math.add"), " VALUE "));
	}

	@Test
	public void anInputShowsAWordForItsPort()
	{
		assertEquals("A", NodeLabels.port("left"));
		assertEquals("B", NodeLabels.port("right"));
		assertEquals("When", NodeLabels.port("when"));
		assertEquals("Count", NodeLabels.port("count"));
	}

	@Test
	public void aGrowingPortShowsItsLettersInCapitals()
	{
		assertEquals("C", NodeLabels.port("logic.and", "c"));
		assertEquals("AA", NodeLabels.port("logic.or", "aa"));
		assertEquals("In", NodeLabels.port("logic.not", "in"));
	}

	@Test
	public void anOutputShowsWhatItGives()
	{
		assertEquals("A > B", NodeLabels.output("compare.greater"));
		assertEquals("Match", NodeLabels.output("text.wildcard"));
		assertEquals("Result", NodeLabels.output("logic.and"));
		assertEquals("Text", NodeLabels.output("item.name"));
		assertEquals("Number", NodeLabels.output("item.quantity"));
		assertEquals("Yes / no", NodeLabels.output("item.noted"));
	}

	@Test
	public void aSettingShowsItsKeyAsWords()
	{
		assertEquals("Fill opacity", NodeLabels.setting("style.highlight", "fillOpacity"));
		assertEquals("Pattern", NodeLabels.setting("text.regex", "pattern"));
	}

	@Test
	public void aCompareOutputUsesOnlyCharactersThatTheGameFontCanDraw()
	{
		assertEquals("A != B", NodeLabels.output("compare.notEquals"));
		assertEquals("A >= B", NodeLabels.output("compare.greaterOrEqual"));
		assertEquals("A <= B", NodeLabels.output("compare.lessOrEqual"));
	}

	@Test
	public void theInventoryNodesHaveTheirOwnHeading()
	{
		assertEquals(Arrays.asList("inventory.label", "inventory.outline"),
			NodeLabels.palette(NodeCatalog.types(), "inventory").get("Inventory"));
		assertEquals("Inventory outline", NodeLabels.name("inventory.outline"));
		assertEquals("Inventory label", NodeLabels.name("inventory.label"));
		assertEquals("Bottom left", NodeLabels.choice("bottomLeft"));
		assertEquals("Top right", NodeLabels.choice("topRight"));
	}

	@Test
	public void thePlaceNodesHaveTheirOwnHeadingAboveItem()
	{
		Map<String, List<String>> palette = NodeLabels.palette(NodeCatalog.types(), "");
		assertEquals(Arrays.asList("Place", "Item"), new ArrayList<>(palette.keySet()).subList(0, 2));
		assertEquals(Arrays.asList("item.equipped", "item.inBank", "item.inInventory", "item.onGround"),
			palette.get("Place"));
		assertEquals("In bank", NodeLabels.name("item.inBank"));
		assertEquals("In inventory", NodeLabels.name("item.inInventory"));
		assertEquals("Equipped", NodeLabels.name("item.equipped"));
		assertEquals("On ground", NodeLabels.name("item.onGround"));
		assertEquals("Yes / no", NodeLabels.output("item.equipped"));
	}

	@Test
	public void theChargesAndRegexGroupNodesHaveWordNames()
	{
		assertEquals("Charges", NodeLabels.name("item.charges"));
		assertEquals("Item", NodeLabels.heading("item.charges"));
		assertEquals("Regex group", NodeLabels.name("text.regexGroup"));
		assertEquals("Text to number", NodeLabels.name("text.toNumber"));
		assertEquals("Number", NodeLabels.output("text.toNumber"));
		assertEquals("Number to text", NodeLabels.name("text.fromNumber"));
		assertEquals("Text", NodeLabels.output("text.fromNumber"));
		assertEquals("Number", NodeLabels.port("number"));
		assertEquals(Arrays.asList("text.regex", "text.regexGroup"),
			NodeLabels.palette(NodeCatalog.types(), "regex").get("Text"));
	}

	@Test
	public void theRegexGroupSettingIsAGroupNumberAndNotTheOwnershipGroup()
	{
		assertEquals("Group", NodeLabels.setting("text.regexGroup", "group"));
		assertEquals("My group", NodeLabels.setting("item.ownership", "group"));
		assertEquals("Anyone's", NodeLabels.setting("item.ownership", "anyone"));
	}

	@Test
	public void theNoValueIsZeroSettingReadsNoValueGivesZero()
	{
		assertEquals("No value gives 0", NodeLabels.setting("item.charges", "noValueIsZero"));
		assertEquals("No value gives 0", NodeLabels.setting("math.add", "noValueIsZero"));
	}

	@Test
	public void chargesTextIsAnItemValueNextToCharges()
	{
		assertEquals("Charges text", NodeLabels.name("item.chargesText"));
		assertEquals("Item", NodeLabels.heading("item.chargesText"));
		assertEquals("Text", NodeLabels.output("item.chargesText"));
		assertEquals(Arrays.asList("item.canHaveCharges", "item.charges", "item.chargesText"),
			NodeLabels.palette(NodeCatalog.types(), "charges").get("Item"));
	}

	@Test
	public void canHaveChargesAndCanDegradeAreYesOrNoItemValues()
	{
		assertEquals("Can have charges", NodeLabels.name("item.canHaveCharges"));
		assertEquals("Can degrade", NodeLabels.name("item.canDegrade"));
		assertEquals("Item", NodeLabels.heading("item.canDegrade"));
		assertEquals("Yes / no", NodeLabels.output("item.canHaveCharges"));
	}

	@Test
	public void theLookupNodesHaveTheirOwnHeadingAfterItem()
	{
		Map<String, List<String>> palette = NodeLabels.palette(NodeCatalog.types(), "");
		assertEquals(Arrays.asList("Place", "Item", "Item lookup"), new ArrayList<>(palette.keySet()).subList(0, 3));
		assertEquals(Arrays.asList("lookup.gePrice", "lookup.haPrice", "lookup.tradeable"), palette.get("Item lookup"));
		assertEquals("GE value", NodeLabels.name("lookup.gePrice"));
		assertEquals("HA value", NodeLabels.name("lookup.haPrice"));
		assertEquals("Tradeable", NodeLabels.name("lookup.tradeable"));
		assertEquals("Yes / no", NodeLabels.output("lookup.tradeable"));
		assertEquals("Number", NodeLabels.output("lookup.gePrice"));
	}

	@Test
	public void tradeableIsAYesOrNoItemValue()
	{
		assertEquals("Tradeable", NodeLabels.name("item.tradeable"));
		assertEquals("Item", NodeLabels.heading("item.tradeable"));
		assertEquals("Yes / no", NodeLabels.output("item.tradeable"));
	}

	@Test
	public void theNpcNodesHaveWordNamesUnderTwoHeadings()
	{
		Map<String, List<String>> palette = NodeLabels.palette(NodeCatalog.types(), "");

		assertEquals(Arrays.asList("npc.dead", "npc.follower", "npc.id", "npc.level", "npc.match", "npc.name", "npc.size", "npc.slayerTask"),
			palette.get("NPC"));
		assertEquals(Arrays.asList("npc.hide", "npc.outline", "npc.tile"), palette.get("NPC style"));
		List<String> headings = new ArrayList<>(palette.keySet());
		assertEquals(headings.indexOf("Item lookup") + 1, headings.indexOf("NPC"));
		assertEquals(headings.indexOf("Inventory") + 1, headings.indexOf("NPC style"));
		assertEquals("NPC name", NodeLabels.name("npc.name"));
		assertEquals("NPC id", NodeLabels.name("npc.id"));
		assertEquals("NPC level", NodeLabels.name("npc.level"));
		assertEquals("NPC size", NodeLabels.name("npc.size"));
		assertEquals("Follower", NodeLabels.name("npc.follower"));
		assertEquals("Dead", NodeLabels.name("npc.dead"));
		assertEquals("Slayer task", NodeLabels.name("npc.slayerTask"));
		assertEquals("Match NPC", NodeLabels.name("npc.match"));
		assertEquals("NPC outline", NodeLabels.name("npc.outline"));
		assertEquals("NPC tile", NodeLabels.name("npc.tile"));
		assertEquals("Hide NPC", NodeLabels.name("npc.hide"));
		assertEquals("Match", NodeLabels.output("npc.match"));
		assertEquals("South west true tile", NodeLabels.choice("southWestTrueTile"));
	}

	@Test
	public void eachPortTypeHasAWordForTheInspector()
	{
		assertEquals("Text", NodeLabels.typeName("text"));
		assertEquals("Number", NodeLabels.typeName("number"));
		assertEquals("Yes / no", NodeLabels.typeName("boolean"));
		assertEquals("Any", NodeLabels.typeName("any"));
	}

	@Test
	public void aSearchNamesItsTextAndCountsTheNodesThatMatch()
	{
		assertEquals("6 nodes have \u201cvalue\u201d in the name.", NodeLabels.found(6, "value"));
		assertEquals("1 node has \u201cmatch\u201d in the name.", NodeLabels.found(1, "match"));
		assertEquals("No node has \u201crune\u201d in the name.", NodeLabels.found(0, "rune"));
	}
}
