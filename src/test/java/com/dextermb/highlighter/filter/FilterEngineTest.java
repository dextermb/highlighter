package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class FilterEngineTest
{
	private static final String RUNES = "{"
		+ "\"format\": 1, \"name\": \"Runes\", \"flow\": \"pass\", \"stateScope\": \"logout\","
		+ "\"nodes\": ["
		+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
		+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"*rune*\"},"
		+ "  {\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"}"
		+ "],"
		+ "\"connections\": ["
		+ "  {\"from\": \"name.out\",  \"to\": \"match.text\"},"
		+ "  {\"from\": \"match.out\", \"to\": \"style.when\"}"
		+ "]}";

	private static final String BIG_RUNE_STACKS = "{"
		+ "\"format\": 1, \"name\": \"Big rune stacks\", \"flow\": \"pass\", \"stateScope\": \"logout\","
		+ "\"nodes\": ["
		+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
		+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"*rune*\"},"
		+ "  {\"id\": \"qty\",   \"type\": \"item.quantity\"},"
		+ "  {\"id\": \"min\",   \"type\": \"number\", \"value\": 100},"
		+ "  {\"id\": \"big\",   \"type\": \"compare.greater\"},"
		+ "  {\"id\": \"both\",  \"type\": \"logic.and\"},"
		+ "  {\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"}"
		+ "],"
		+ "\"connections\": ["
		+ "  {\"from\": \"name.out\",  \"to\": \"match.text\"},"
		+ "  {\"from\": \"qty.out\",   \"to\": \"big.left\"},"
		+ "  {\"from\": \"min.out\",   \"to\": \"big.right\"},"
		+ "  {\"from\": \"match.out\", \"to\": \"both.a\"},"
		+ "  {\"from\": \"big.out\",   \"to\": \"both.b\"},"
		+ "  {\"from\": \"both.out\",  \"to\": \"style.when\"}"
		+ "]}";

	private final FilterLoader loader = new FilterLoader(new Gson());
	private final FilterEngine engine = new FilterEngine();

	private List<Filter> load(String json)
	{
		LoadResult result = loader.load(json);
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return Collections.singletonList(result.getFilter());
	}

	private Filter colourFilter(String flow, String pattern, String colour)
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"" + pattern + "\", \"flow\": \"" + flow + "\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
			+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"" + pattern + "\"},"
			+ "  {\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"" + colour + "\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"name.out\",  \"to\": \"match.text\"},"
			+ "  {\"from\": \"match.out\", \"to\": \"style.when\"}"
			+ "]}");
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return result.getFilter();
	}

	private Display styleEveryItem(String... styleNodes)
	{
		StringBuilder nodes = new StringBuilder();
		StringBuilder connections = new StringBuilder();
		for (int i = 0; i < styleNodes.length; i++)
		{
			nodes.append(", {\"id\": \"style-").append(i).append("\", ").append(styleNodes[i]).append("}");
			connections.append(", {\"from\": \"any.out\", \"to\": \"style-").append(i).append(".when\"}");
		}
		List<Filter> filters = load("{"
			+ "\"format\": 1, \"name\": \"Every item\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\", \"type\": \"item.name\"},"
			+ "  {\"id\": \"any\",  \"type\": \"text.wildcard\", \"pattern\": \"*\"}"
			+ nodes
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"name.out\", \"to\": \"any.text\"}"
			+ connections
			+ "]}");
		return engine.apply(filters, ItemValues.builder().name("Coins").quantity(1).build());
	}

	@Test
	public void aTextBackgroundNodeSetsTheBackgroundWithItsOpacity()
	{
		Display display = styleEveryItem("\"type\": \"style.textBackground\", \"colour\": \"#000000\", \"opacity\": 40");

		assertEquals(new Color(0x00, 0x00, 0x00, 102), display.getTextBackground());
	}

	@Test
	public void aBorderNodeSetsTheBorderColourAndWidth()
	{
		Display display = styleEveryItem("\"type\": \"style.border\", \"colour\": \"#00FF00\", \"width\": 2");

		assertEquals(new Border(new Color(0x00, 0xFF, 0x00), 2), display.getBorder());
	}

	@Test
	public void aGroundMarkerNodeSetsTheFillWithItsOpacityAndTheOutline()
	{
		Display display = styleEveryItem("\"type\": \"style.groundMarker\", "
			+ "\"fillColour\": \"#FF0000\", \"fillOpacity\": 20, \"outlineColour\": \"#FFFFFF\"");

		assertEquals(new GroundMarker(new Color(0xFF, 0x00, 0x00, 51), new Color(0xFF, 0xFF, 0xFF)), display.getGroundMarker());
	}

	@Test
	public void aLabelNodeSetsTheLabelText()
	{
		Display display = styleEveryItem("\"type\": \"style.label\", \"text\": \"clue\"");

		assertEquals("clue", display.getLabel());
	}

	@Test
	public void aHideLabelNodeSetsWhatToHide()
	{
		Display label = styleEveryItem("\"type\": \"style.hideLabel\", \"hide\": \"label\"");
		Display labelAndBeam = styleEveryItem("\"type\": \"style.hideLabel\", \"hide\": \"labelAndBeam\"");

		assertEquals(Hide.LABEL, label.getHide());
		assertEquals(Hide.LABEL_AND_BEAM, labelAndBeam.getHide());
	}

	@Test
	public void oneConditionThatFeedsManyStyleNodesSetsEachStyle()
	{
		Display display = styleEveryItem(
			"\"type\": \"style.textColour\", \"colour\": \"#FF00FF\"",
			"\"type\": \"style.border\", \"colour\": \"#00FF00\", \"width\": 1",
			"\"type\": \"style.label\", \"text\": \"clue\"");

		assertEquals(new Color(0xFF, 0x00, 0xFF), display.getTextColour());
		assertEquals(new Border(new Color(0x00, 0xFF, 0x00), 1), display.getBorder());
		assertEquals("clue", display.getLabel());
	}

	@Test(timeout = 2000)
	public void aRegexThatTakesTooMuchWorkGivesFalseAndAnErrorThatNamesTheNode()
	{
		StringBuilder as = new StringBuilder();
		for (int i = 0; i < 30; i++)
		{
			as.append('a');
		}
		as.append('!');
		List<Filter> filters = load("{"
			+ "\"format\": 1, \"name\": \"Slow\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
			+ "  {\"id\": \"slow\",  \"type\": \"text.regex\", \"pattern\": \"^(a|a)+\\\\1x\"},"
			+ "  {\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"name.out\", \"to\": \"slow.text\"},"
			+ "  {\"from\": \"slow.out\", \"to\": \"style.when\"}"
			+ "]}");

		Display display = engine.apply(filters, ItemValues.builder().name(as.toString()).quantity(1).build());

		assertNull(display.getTextColour());
		String errors = String.join("\n", filters.get(0).getRuntimeErrors());
		assertTrue(errors, errors.contains("'slow'"));
	}

	@Test
	public void aLootBeamNodeSetsTheBeamColour()
	{
		Display display = styleEveryItem("\"type\": \"style.lootBeam\", \"colour\": \"#FFD700\"");

		assertEquals(new Color(0xFF, 0xD7, 0x00), display.getLootBeam());
	}

	@Test
	public void anIconNodeShowsTheItemImage()
	{
		Display display = styleEveryItem("\"type\": \"style.icon\"");

		assertTrue(display.isIcon());
	}

	@Test
	public void aDespawnCountdownNodeSetsHowAndWhereToShowTheTimeLeft()
	{
		Display display = styleEveryItem("\"type\": \"style.despawnCountdown\", "
			+ "\"show\": \"pie\", \"position\": \"start\", \"colour\": \"#00FF00\"");

		assertEquals(new Countdown(CountdownShow.PIE, CountdownPosition.START, new Color(0x00, 0xFF, 0x00)), display.getCountdown());
	}

	@Test
	public void aSoundNodeSetsTheSoundToPlayAndItsVolume()
	{
		Display display = styleEveryItem("\"type\": \"style.sound\", \"soundId\": 2114, \"volume\": 100");

		assertEquals(new SoundAlert(2114, 100), display.getSound());
	}

	@Test
	public void aSoundNodeSavedBeforeTheVolumeSettingPlaysAt75Percent()
	{
		Display display = styleEveryItem("\"type\": \"style.sound\", \"soundId\": 3925");

		assertEquals(new SoundAlert(3925, 75), display.getSound());
	}

	@Test
	public void aNotificationNodeSetsTheMessage()
	{
		Display display = styleEveryItem("\"type\": \"style.notification\", \"message\": \"A clue!\"");

		assertEquals("A clue!", display.getNotification());
	}

	@Test
	public void aMenuNodeMovesTheEntriesDown()
	{
		Display display = styleEveryItem("\"type\": \"menu.deprioritise\"");

		assertTrue(display.isDeprioritised());
	}

	@Test
	public void aMoveUpNodeSetsItsPriority()
	{
		Display display = styleEveryItem("\"type\": \"menu.prioritise\", \"priority\": 7");

		assertEquals(Integer.valueOf(7), display.getMenuPriority());
	}

	@Test
	public void aMuteMenuNodeMakesTheMenuTextGrey()
	{
		Display display = styleEveryItem("\"type\": \"menu.mute\"");

		assertEquals(new Color(0x80, 0x80, 0x80), display.getMenuTextColour());
	}

	@Test
	public void aMenuTextColourNodeSetsItsColour()
	{
		Display display = styleEveryItem("\"type\": \"menu.textColour\", \"colour\": \"#00FF00\"");

		assertEquals(new Color(0x00, 0xFF, 0x00), display.getMenuTextColour());
	}

	@Test
	public void wildcardFilterColoursAnItemWhoseNameMatches()
	{
		Display display = engine.apply(load(RUNES), ItemValues.builder().name("Nature rune").quantity(10).build());

		assertEquals(new Color(0xFF, 0x00, 0xFF), display.getTextColour());
	}

	@Test
	public void wildcardFilterLeavesAnItemWhoseNameDoesNotMatch()
	{
		Display display = engine.apply(load(RUNES), ItemValues.builder().name("Bones").quantity(1).build());

		assertNull(display.getTextColour());
	}

	@Test
	public void quantityAndNameMustBothMatchToColourAStack()
	{
		List<Filter> filters = load(BIG_RUNE_STACKS);

		Display big = engine.apply(filters, ItemValues.builder().name("Nature rune").quantity(120).build());
		Display small = engine.apply(filters, ItemValues.builder().name("Nature rune").quantity(12).build());

		assertEquals(new Color(0xFF, 0x00, 0xFF), big.getTextColour());
		assertNull(small.getTextColour());
	}

	@Test
	public void aMatchingStopFilterKeepsTheFiltersBelowItFromRunning()
	{
		List<Filter> filters = Arrays.asList(colourFilter("stop", "*rune*", "#FFD700"), colourFilter("pass", "*", "#FF0000"));

		Display display = engine.apply(filters, ItemValues.builder().name("Nature rune").quantity(1).build());

		assertEquals(new Color(0xFF, 0xD7, 0x00), display.getTextColour());
	}

	@Test
	public void aStopFilterThatDoesNotMatchLetsTheFiltersBelowItRun()
	{
		List<Filter> filters = Arrays.asList(colourFilter("stop", "*rune*", "#FFD700"), colourFilter("pass", "*", "#FF0000"));

		Display display = engine.apply(filters, ItemValues.builder().name("Bones").quantity(1).build());

		assertEquals(new Color(0xFF, 0x00, 0x00), display.getTextColour());
	}

	@Test
	public void aMatchingStopFilterLetsTheNextGroupRun()
	{
		List<FilterGroup> groups = Arrays.asList(
			new FilterGroup("foo bar", Collections.singletonList(colourFilter("stop", "*rune*", "#FFD700"))),
			new FilterGroup("Rares", Collections.singletonList(colourFilter("pass", "*", "#FF0000"))));

		Display display = engine.applyGroups(groups, ItemValues.builder().name("Nature rune").quantity(1).build());

		assertEquals(new Color(0xFF, 0x00, 0x00), display.getTextColour());
	}

	@Test
	public void theLowerOfTwoMatchingPassFiltersSetsTheColour()
	{
		List<Filter> filters = Arrays.asList(colourFilter("pass", "*rune*", "#FFD700"), colourFilter("pass", "*", "#FF0000"));

		Display display = engine.apply(filters, ItemValues.builder().name("Nature rune").quantity(1).build());

		assertEquals(new Color(0xFF, 0x00, 0x00), display.getTextColour());
	}

	@Test
	public void theLaterOfTwoStyleNodesInOneGraphSetsTheColour()
	{
		List<Filter> filters = load("{"
			+ "\"format\": 1, \"name\": \"Two colours\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\",     \"type\": \"item.name\"},"
			+ "  {\"id\": \"any\",      \"type\": \"text.wildcard\", \"pattern\": \"*\"},"
			+ "  {\"id\": \"colour\",   \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"},"
			+ "  {\"id\": \"colour-2\", \"type\": \"style.textColour\", \"colour\": \"#00FFFF\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"name.out\", \"to\": \"any.text\"},"
			+ "  {\"from\": \"any.out\",  \"to\": \"colour.when\"},"
			+ "  {\"from\": \"any.out\",  \"to\": \"colour-2.when\"}"
			+ "]}");

		Display display = engine.apply(filters, ItemValues.builder().name("Rune platebody").quantity(1).build());

		assertEquals(new Color(0x00, 0xFF, 0xFF), display.getTextColour());
	}

	private Display runGraph(String nodes, String connections, ItemValues item)
	{
		List<Filter> filters = load(("{'format': 1, 'name': 'T', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true}, " + nodes + "],"
			+ "'connections': [" + connections + "]}").replace('\'', '"'));
		return engine.apply(filters, item);
	}

	private static ItemValues rune()
	{
		return ItemValues.builder().name("Nature rune").quantity(10).haPrice(1234).build();
	}

	@Test
	public void aTextWiredIntoTheLabelReplacesItsSetting()
	{
		Display display = runGraph(
			"{'id': 'words', 'type': 'text', 'value': 'from a wire'}, {'id': 'label', 'type': 'style.label', 'text': 'fixed'}",
			"{'from': 'yes.out', 'to': 'label.when'}, {'from': 'words.out', 'to': 'label.text'}", rune());

		assertEquals("from a wire", display.getLabel());
	}

	@Test
	public void aFormatNodeFillsItsTemplateFromItsInputs()
	{
		Display display = runGraph(
			"{'id': 'name', 'type': 'item.name'}, {'id': 'words', 'type': 'text', 'value': 'here'},"
				+ "{'id': 'format', 'type': 'text.format', 'template': '{a} is {b}'},"
				+ "{'id': 'label', 'type': 'style.label', 'text': 'fixed'}",
			"{'from': 'yes.out', 'to': 'label.when'}, {'from': 'name.out', 'to': 'format.a'},"
				+ "{'from': 'words.out', 'to': 'format.b'}, {'from': 'format.out', 'to': 'label.text'}", rune());

		assertEquals("Nature rune is here", display.getLabel());
	}

	@Test
	public void aFormatNodeShowsANumberWithDigitGroupsAndABooleanAsTrueOrFalse()
	{
		Display display = runGraph(
			"{'id': 'name', 'type': 'item.name'}, {'id': 'alch', 'type': 'item.haPrice'},"
				+ "{'id': 'big', 'type': 'number', 'value': 1234567},"
				+ "{'id': 'format', 'type': 'text.format', 'template': '{a} ({b} gp) {c} {d}'},"
				+ "{'id': 'label', 'type': 'style.label', 'text': 'fixed'}",
			"{'from': 'yes.out', 'to': 'label.when'}, {'from': 'name.out', 'to': 'format.a'},"
				+ "{'from': 'alch.out', 'to': 'format.b'}, {'from': 'big.out', 'to': 'format.c'},"
				+ "{'from': 'yes.out', 'to': 'format.d'}, {'from': 'format.out', 'to': 'label.text'}", rune());

		assertEquals("Nature rune (1,234 gp) 1,234,567 true", display.getLabel());
	}

	@Test
	public void aFormatInputWithNoWireOrNoValueShowsAsEmptyText()
	{
		Display display = runGraph(
			"{'id': 'left', 'type': 'item.ticksToDespawn'},"
				+ "{'id': 'format', 'type': 'text.format', 'template': '[{a}][{b}]{e}'},"
				+ "{'id': 'label', 'type': 'style.label', 'text': 'fixed'}",
			"{'from': 'yes.out', 'to': 'label.when'}, {'from': 'left.out', 'to': 'format.a'},"
				+ "{'from': 'format.out', 'to': 'label.text'}", rune());

		assertEquals("[][]{e}", display.getLabel());
	}

	@Test
	public void aTextWiredIntoTheNotificationReplacesItsMessage()
	{
		Display display = runGraph(
			"{'id': 'name', 'type': 'item.name'}, {'id': 'format', 'type': 'text.format', 'template': '{a} appeared'},"
				+ "{'id': 'tell', 'type': 'style.notification', 'message': 'fixed'}",
			"{'from': 'yes.out', 'to': 'tell.when'}, {'from': 'name.out', 'to': 'format.a'},"
				+ "{'from': 'format.out', 'to': 'tell.text'}", rune());

		assertEquals("Nature rune appeared", display.getNotification());
	}

	@Test
	public void anInventoryOutlineNodeSetsTheOutlineColour()
	{
		Display display = styleEveryItem("\"type\": \"inventory.outline\", \"colour\": \"#AA00FF\"");

		assertEquals(new Color(0xAA, 0x00, 0xFF), display.getInventoryOutline());
	}

	@Test
	public void anInventoryLabelNodeSetsTheTextTheColourAndTheCorner()
	{
		Display display = styleEveryItem("\"type\": \"inventory.label\", \"text\": \"Rune\", \"colour\": \"#FFFFFF\", \"position\": \"topRight\"");

		assertEquals(new InventoryLabel("Rune", new Color(0xFF, 0xFF, 0xFF), LabelPosition.TOP_RIGHT), display.getInventoryLabel());
	}

	@Test
	public void aTextWiredIntoAnInventoryLabelReplacesItsSetting()
	{
		List<Filter> filters = load(("{'format': 1, 'name': 'Names', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true}, {'id': 'name', 'type': 'item.name'},"
			+ "{'id': 'tag', 'type': 'inventory.label', 'text': 'fixed', 'colour': '#FFFFFF', 'position': 'bottomLeft'}],"
			+ "'connections': [{'from': 'yes.out', 'to': 'tag.when'}, {'from': 'name.out', 'to': 'tag.text'}]}").replace('\'', '"'));

		Display display = engine.apply(filters, ItemValues.builder().name("Coins").quantity(1).build());

		assertEquals("Coins", display.getInventoryLabel().getText());
	}

	@Test
	public void anInventoryLabelWithABadPositionIsALoadErrorThatNamesTheNode()
	{
		LoadResult result = loader.load(("{'format': 1, 'name': 'Bad', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'tag', 'type': 'inventory.label', 'text': 'x', 'colour': '#FFFFFF', 'position': 'topLeft'}],"
			+ "'connections': []}").replace('\'', '"'));

		assertEquals(1, result.getErrors().size());
		assertTrue(result.getErrors().get(0), result.getErrors().get(0).contains("'tag'") && result.getErrors().get(0).contains("topLeft"));
	}

	@Test
	public void aRegexGroupThatTakesTooLongGivesNoValueAndNamesTheNode()
	{
		StringBuilder as = new StringBuilder();
		for (int i = 0; i < 30; i++)
		{
			as.append('a');
		}
		as.append('!');
		List<Filter> filters = load("{"
			+ "\"format\": 1, \"name\": \"Slow\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"yes\",   \"type\": \"boolean\", \"value\": true},"
			+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
			+ "  {\"id\": \"slow\",  \"type\": \"text.regexGroup\", \"pattern\": \"^((a|a)+)\\\\2x\", \"group\": 1},"
			+ "  {\"id\": \"show\",  \"type\": \"style.label\", \"text\": \"fixed\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"yes.out\", \"to\": \"show.when\"},"
			+ "  {\"from\": \"name.out\", \"to\": \"slow.text\"},"
			+ "  {\"from\": \"slow.out\", \"to\": \"show.text\"}"
			+ "]}");

		Display display = engine.apply(filters, ItemValues.builder().name(as.toString()).quantity(1).build());

		assertEquals("fixed", display.getLabel());
		String errors = String.join("\n", filters.get(0).getRuntimeErrors());
		assertTrue(errors, errors.contains("'slow'"));
	}

	private static ItemValues runesOwnedBy(Ownership ownership)
	{
		return ItemValues.builder().name("Nature rune").quantity(10).ownership(ownership).build();
	}

	@Test
	public void underMineAFilterWithNoOwnershipNodeSkipsTheStackOfAnotherPlayer()
	{
		FilterEngine mine = new FilterEngine(ItemLookup.NONE, OwnershipRule.MINE);

		assertNull(mine.apply(load(RUNES), runesOwnedBy(Ownership.OTHER)).getTextColour());
		assertNull(mine.apply(load(RUNES), runesOwnedBy(Ownership.NONE)).getTextColour());
		assertEquals(new Color(0xFF, 0x00, 0xFF), mine.apply(load(RUNES), runesOwnedBy(Ownership.SELF)).getTextColour());
	}

	@Test
	public void underMineAFilterWithAnOwnedByNodeDecidesTheOwnershipItself()
	{
		List<Filter> anyone = load(("{'format': 1, 'name': 'Anyone', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'owner', 'type': 'item.ownership', 'mine': false, 'group': false, 'anyone': true},"
			+ "  {'id': 'style', 'type': 'style.label', 'text': 'seen'}],"
			+ "'connections': [{'from': 'owner.out', 'to': 'style.when'}]}").replace('\'', '"'));

		FilterEngine mine = new FilterEngine(ItemLookup.NONE, OwnershipRule.MINE);

		assertEquals("seen", mine.apply(anyone, runesOwnedBy(Ownership.OTHER)).getLabel());
		assertEquals("seen", mine.apply(anyone, runesOwnedBy(Ownership.NONE)).getLabel());
	}

	@Test
	public void underMineAFilterWithAnOwnershipTextNodeDecidesTheOwnershipItself()
	{
		List<Filter> others = load(("{'format': 1, 'name': 'Others', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'owner', 'type': 'item.ownershipText'},"
			+ "  {'id': 'word', 'type': 'text', 'value': 'Other player'},"
			+ "  {'id': 'same', 'type': 'text.equals'},"
			+ "  {'id': 'style', 'type': 'style.label', 'text': 'seen'}],"
			+ "'connections': [{'from': 'owner.out', 'to': 'same.left'}, {'from': 'word.out', 'to': 'same.right'},"
			+ "  {'from': 'same.out', 'to': 'style.when'}]}").replace('\'', '"'));

		FilterEngine mine = new FilterEngine(ItemLookup.NONE, OwnershipRule.MINE);

		assertEquals("seen", mine.apply(others, runesOwnedBy(Ownership.OTHER)).getLabel());
	}

	@Test
	public void aFilterThatTheRuleSkipsDoesNotStopTheNextFilter()
	{
		List<Filter> filters = load(("{'format': 1, 'name': 'Others', 'flow': 'stop', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'owner', 'type': 'item.ownership', 'mine': false, 'group': false, 'anyone': true},"
			+ "  {'id': 'style', 'type': 'style.label', 'text': 'first'}],"
			+ "'connections': [{'from': 'owner.out', 'to': 'style.when'}]}").replace('\'', '"'));
		Filter skipped = colourFilter("stop", "*rune*", "#00FF00");
		Filter next = filters.get(0);

		Display display = new FilterEngine(ItemLookup.NONE, OwnershipRule.MINE)
			.apply(Arrays.asList(skipped, next), runesOwnedBy(Ownership.OTHER));

		assertNull(display.getTextColour());
		assertEquals("first", display.getLabel());
	}

	@Test
	public void aCounterOfAFilterThatTheRuleSkipsDoesNotCountTheStack()
	{
		Filter counter = load(("{'format': 1, 'name': 'Seen', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true}, {'id': 'seen', 'type': 'state.counter'}],"
			+ "'connections': [{'from': 'yes.out', 'to': 'seen.count'}]}").replace('\'', '"')).get(0);
		FilterEngine mine = new FilterEngine(ItemLookup.NONE, OwnershipRule.MINE);

		mine.appeared(Collections.singletonList(counter), runesOwnedBy(Ownership.OTHER));
		mine.appeared(Collections.singletonList(counter), runesOwnedBy(Ownership.SELF));

		assertEquals(1, counter.getState().counter("seen"));
	}
}
