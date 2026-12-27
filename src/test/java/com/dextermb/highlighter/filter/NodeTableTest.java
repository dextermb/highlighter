package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import java.util.Collections;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class NodeTableTest
{
	private static final ItemValues COINS = ItemValues.builder().name("Coins").quantity(1).build();

	private final FilterLoader loader = new FilterLoader(new Gson());
	private final FilterEngine engine = new FilterEngine();

	private boolean matches(ItemValues item, String nodes, String connections)
	{
		String json = ("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [" + nodes + ", {'id': 'hit', 'type': 'style.label', 'text': 'hit'}],"
			+ "'connections': [" + connections + "]}").replace('\'', '"');
		LoadResult result = loader.load(json);
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		Display display = engine.apply(Collections.singletonList(result.getFilter()), item);
		return "hit".equals(display.getLabel());
	}

	private boolean compares(String type, long left, long right)
	{
		return matches(COINS,
			"{'id': 'l', 'type': 'number', 'value': " + left + "},"
				+ "{'id': 'r', 'type': 'number', 'value': " + right + "},"
				+ "{'id': 'test', 'type': '" + type + "'}",
			"{'from': 'l.out', 'to': 'test.left'},"
				+ "{'from': 'r.out', 'to': 'test.right'},"
				+ "{'from': 'test.out', 'to': 'hit.when'}");
	}

	private boolean combines(String type, boolean a, boolean b)
	{
		return matches(COINS,
			"{'id': 'a', 'type': 'boolean', 'value': " + a + "},"
				+ "{'id': 'b', 'type': 'boolean', 'value': " + b + "},"
				+ "{'id': 'test', 'type': '" + type + "'}",
			"{'from': 'a.out', 'to': 'test.a'},"
				+ "{'from': 'b.out', 'to': 'test.b'},"
				+ "{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void orMatchesWhenEitherInputIsTrue()
	{
		assertTrue(combines("logic.or", true, false));
		assertTrue(combines("logic.or", false, true));
		assertFalse(combines("logic.or", false, false));
	}

	private boolean combinesWires(String type, String ports, boolean... values)
	{
		StringBuilder nodes = new StringBuilder();
		StringBuilder connections = new StringBuilder();
		String[] names = ports.isEmpty() ? new String[0] : ports.split(",");
		for (int i = 0; i < names.length; i++)
		{
			nodes.append("{'id': 'v").append(i).append("', 'type': 'boolean', 'value': ").append(values[i]).append("},");
			connections.append("{'from': 'v").append(i).append(".out', 'to': 'test.").append(names[i]).append("'},");
		}
		nodes.append("{'id': 'test', 'type': '").append(type).append("'}");
		connections.append("{'from': 'test.out', 'to': 'hit.when'}");
		return matches(COINS, nodes.toString(), connections.toString());
	}

	@Test
	public void orWithThreeWiresMatchesWhenOnlyTheThirdIsTrue()
	{
		assertTrue(combinesWires("logic.or", "a,b,c", false, false, true));
		assertFalse(combinesWires("logic.or", "a,b,c", false, false, false));
	}

	@Test
	public void andWithThreeWiresMatchesOnlyWhenEachIsTrue()
	{
		assertTrue(combinesWires("logic.and", "a,b,c", true, true, true));
		assertFalse(combinesWires("logic.and", "a,b,c", true, true, false));
	}

	@Test
	public void andWithOneWireGivesTheValueOfThatWire()
	{
		assertTrue(combinesWires("logic.and", "a", true));
		assertFalse(combinesWires("logic.and", "a", false));
	}

	@Test
	public void andAndOrWithNoWireDoNotMatch()
	{
		assertFalse(combinesWires("logic.and", ""));
		assertFalse(combinesWires("logic.or", ""));
	}

	private boolean negates(boolean value)
	{
		return matches(COINS,
			"{'id': 'in', 'type': 'boolean', 'value': " + value + "},"
				+ "{'id': 'test', 'type': 'logic.not'}",
			"{'from': 'in.out', 'to': 'test.in'},"
				+ "{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void notMatchesWhenItsInputIsFalse()
	{
		assertTrue(negates(false));
		assertFalse(negates(true));
	}

	private boolean textMatchesWildcard(String text, String pattern)
	{
		return matches(COINS,
			"{'id': 'c', 'type': 'text', 'value': '" + text + "'},"
				+ "{'id': 'test', 'type': 'text.wildcard', 'pattern': '" + pattern + "'}",
			"{'from': 'c.out', 'to': 'test.text'},"
				+ "{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void aTextConstantGivesItsValue()
	{
		assertTrue(textMatchesWildcard("Nature rune", "nature*"));
		assertFalse(textMatchesWildcard("Bones", "nature*"));
	}

	private boolean textTest(String type, String first, String second, String firstPort, String secondPort)
	{
		return matches(COINS,
			"{'id': 'one', 'type': 'text', 'value': '" + first + "'},"
				+ "{'id': 'two', 'type': 'text', 'value': '" + second + "'},"
				+ "{'id': 'test', 'type': '" + type + "'}",
			"{'from': 'one.out', 'to': 'test." + firstPort + "'},"
				+ "{'from': 'two.out', 'to': 'test." + secondPort + "'},"
				+ "{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void containsMatchesAPartAnywhereInTheTextWithNoCase()
	{
		assertTrue(textTest("text.contains", "Nature rune", "RUNE", "text", "part"));
		assertTrue(textTest("text.contains", "Nature rune", "ture r", "text", "part"));
		assertFalse(textTest("text.contains", "Nature rune", "bones", "text", "part"));
	}

	@Test
	public void startsWithMatchesAPartAtTheStartWithNoCase()
	{
		assertTrue(textTest("text.startsWith", "Nature rune", "NATURE", "text", "part"));
		assertFalse(textTest("text.startsWith", "Nature rune", "rune", "text", "part"));
	}

	@Test
	public void endsWithMatchesAPartAtTheEndWithNoCase()
	{
		assertTrue(textTest("text.endsWith", "Nature rune", "RUNE", "text", "part"));
		assertFalse(textTest("text.endsWith", "Nature rune", "nature", "text", "part"));
	}

	@Test
	public void textEqualsMatchesTheSameTextWithNoCase()
	{
		assertTrue(textTest("text.equals", "Nature rune", "NATURE RUNE", "left", "right"));
		assertFalse(textTest("text.equals", "Nature rune", "Nature runes", "left", "right"));
	}

	private boolean calculates(String type, long left, long right, String compare, long expected)
	{
		return matches(COINS,
			"{'id': 'l', 'type': 'number', 'value': " + left + "},"
				+ "{'id': 'r', 'type': 'number', 'value': " + right + "},"
				+ "{'id': 'test', 'type': '" + type + "'},"
				+ "{'id': 'expected', 'type': 'number', 'value': " + expected + "},"
				+ "{'id': 'check', 'type': '" + compare + "'}",
			"{'from': 'l.out', 'to': 'test.left'},"
				+ "{'from': 'r.out', 'to': 'test.right'},"
				+ "{'from': 'test.out', 'to': 'check.left'},"
				+ "{'from': 'expected.out', 'to': 'check.right'},"
				+ "{'from': 'check.out', 'to': 'hit.when'}");
	}

	private boolean gives(String type, long left, long right, long expected)
	{
		return calculates(type, left, right, "compare.equals", expected);
	}

	@Test
	public void addGivesTheSum()
	{
		assertTrue(gives("math.add", 7, 5, 12));
	}

	@Test
	public void subtractTakesTheRightFromTheLeft()
	{
		assertTrue(gives("math.subtract", 7, 5, 2));
	}

	@Test
	public void multiplyGivesTheProduct()
	{
		assertTrue(gives("math.multiply", 7, 5, 35));
	}

	@Test
	public void minimumGivesTheSmallerNumber()
	{
		assertTrue(gives("math.minimum", 7, 5, 5));
	}

	@Test
	public void maximumGivesTheLargerNumber()
	{
		assertTrue(gives("math.maximum", 7, 5, 7));
	}

	@Test
	public void divideGivesTheWholeNumberPart()
	{
		assertTrue(gives("math.divide", 17, 5, 3));
	}

	@Test
	public void divideByZeroGivesNoValueSoNoCompareMatches()
	{
		assertFalse(calculates("math.divide", 17, 0, "compare.equals", 0));
		assertFalse(calculates("math.divide", 17, 0, "compare.notEquals", 0));
	}

	private boolean itemGives(String type, ItemValues item, long expected)
	{
		return matches(item,
			"{'id': 'test', 'type': '" + type + "'},"
				+ "{'id': 'expected', 'type': 'number', 'value': " + expected + "},"
				+ "{'id': 'check', 'type': 'compare.equals'}",
			"{'from': 'test.out', 'to': 'check.left'},"
				+ "{'from': 'expected.out', 'to': 'check.right'},"
				+ "{'from': 'check.out', 'to': 'hit.when'}");
	}

	private boolean itemIs(String type, ItemValues item)
	{
		return matches(item,
			"{'id': 'test', 'type': '" + type + "'}",
			"{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void itemIdGivesTheIdOnTheGround()
	{
		assertTrue(itemGives("item.id", ItemValues.builder().id(562).name("Chaos rune").quantity(1).build(), 562));
	}

	@Test
	public void itemUnnotedIdGivesTheIdOfTheUnnotedItem()
	{
		assertTrue(itemGives("item.unnotedId", ItemValues.builder().id(1748).unnotedId(1747).name("Black dragonhide").quantity(1).build(), 1747));
	}

	@Test
	public void itemNotedIsTrueForANotedStackOnly()
	{
		assertTrue(itemIs("item.noted", ItemValues.builder().noted(true).name("Black dragonhide").quantity(1).build()));
		assertFalse(itemIs("item.noted", ItemValues.builder().noted(false).name("Black dragonhide").quantity(1).build()));
	}

	@Test
	public void itemGePriceGivesThePriceOfOneItem()
	{
		assertTrue(itemGives("item.gePrice", ItemValues.builder().gePrice(2500).name("Black dragonhide").quantity(10).build(), 2500));
	}

	@Test
	public void itemHaPriceGivesTheHighAlchemyPriceOfOneItem()
	{
		assertTrue(itemGives("item.haPrice", ItemValues.builder().haPrice(1500).name("Black dragonhide").quantity(10).build(), 1500));
	}

	@Test
	public void stackGeValueIsThePriceTimesTheQuantityWithNoOverflow()
	{
		assertTrue(itemGives("item.stackGeValue", ItemValues.builder().gePrice(1_000_000).name("Ranarr seed").quantity(5000).build(), 5_000_000_000L));
	}

	@Test
	public void stackHaValueIsTheHighAlchemyPriceTimesTheQuantityWithNoOverflow()
	{
		assertTrue(itemGives("item.stackHaValue", ItemValues.builder().haPrice(1_000_000).name("Ranarr seed").quantity(5000).build(), 5_000_000_000L));
	}

	private String ownershipText(Ownership ownership)
	{
		String json = ("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true},"
			+ "{'id': 'test', 'type': 'item.ownershipText'},"
			+ "{'id': 'show', 'type': 'style.label', 'text': 'fixed'}],"
			+ "'connections': [{'from': 'yes.out', 'to': 'show.when'}, {'from': 'test.out', 'to': 'show.text'}]}").replace('\'', '"');
		LoadResult result = loader.load(json);
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		ItemValues item = ItemValues.builder().name("Bones").quantity(1).ownership(ownership).build();
		return engine.apply(Collections.singletonList(result.getFilter()), item).getLabel();
	}

	@Test
	public void ownershipTextGivesOneWordForEachOwner()
	{
		assertEquals("Mine", ownershipText(Ownership.SELF));
		assertEquals("My group", ownershipText(Ownership.GROUP));
		assertEquals("Other player", ownershipText(Ownership.OTHER));
		assertEquals("No owner", ownershipText(Ownership.NONE));
	}

	@Test
	public void ownershipTextGivesNoValueForAStackWithNoOwnershipValue()
	{
		String json = ("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true},"
			+ "{'id': 'test', 'type': 'item.ownershipText'},"
			+ "{'id': 'format', 'type': 'text.format', 'template': 'Owner: [{a}]'},"
			+ "{'id': 'show', 'type': 'style.label', 'text': 'fixed'}],"
			+ "'connections': [{'from': 'yes.out', 'to': 'show.when'}, {'from': 'test.out', 'to': 'format.a'},"
			+ "{'from': 'format.out', 'to': 'show.text'}]}").replace('\'', '"');
		LoadResult result = loader.load(json);
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		Display display = engine.apply(Collections.singletonList(result.getFilter()), COINS);
		assertEquals("Owner: []", display.getLabel());
	}

	private boolean owned(String options, Ownership ownership)
	{
		return matches(ItemValues.builder().name("Bones").quantity(1).ownership(ownership).build(),
			"{'id': 'test', 'type': 'item.ownership', " + options + "}",
			"{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void ownershipMineMatchesTheStacksOfTheLocalPlayerOnly()
	{
		String mine = "'mine': true, 'group': false, 'anyone': false";
		assertTrue(owned(mine, Ownership.SELF));
		assertFalse(owned(mine, Ownership.GROUP));
		assertFalse(owned(mine, Ownership.OTHER));
		assertFalse(owned(mine, Ownership.NONE));
	}

	@Test
	public void ownershipGroupMatchesTheStacksOfTheGroupAndAddsToMine()
	{
		String group = "'mine': false, 'group': true, 'anyone': false";
		assertTrue(owned(group, Ownership.GROUP));
		assertFalse(owned(group, Ownership.SELF));
		String mineAndGroup = "'mine': true, 'group': true, 'anyone': false";
		assertTrue(owned(mineAndGroup, Ownership.SELF));
		assertTrue(owned(mineAndGroup, Ownership.GROUP));
		assertFalse(owned(mineAndGroup, Ownership.OTHER));
	}

	@Test
	public void ownershipAnyoneMatchesEveryStack()
	{
		String anyone = "'mine': false, 'group': false, 'anyone': true";
		assertTrue(owned(anyone, Ownership.NONE));
		assertTrue(owned(anyone, Ownership.SELF));
		assertTrue(owned(anyone, Ownership.OTHER));
		assertTrue(owned(anyone, Ownership.GROUP));
	}

	@Test
	public void aCompareWithAMissingInputDoesNotMatch()
	{
		assertFalse(matches(COINS,
			"{'id': 'l', 'type': 'number', 'value': 10},"
				+ "{'id': 'test', 'type': 'compare.notEquals'}",
			"{'from': 'l.out', 'to': 'test.left'},"
				+ "{'from': 'test.out', 'to': 'hit.when'}"));
	}

	private boolean regex(String text, String pattern)
	{
		return matches(COINS,
			"{'id': 'c', 'type': 'text', 'value': '" + text + "'},"
				+ "{'id': 'test', 'type': 'text.regex', 'pattern': '" + pattern + "'}",
			"{'from': 'c.out', 'to': 'test.text'},"
				+ "{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void regexMatchesAPatternAnywhereInTheTextWithNoCase()
	{
		assertTrue(regex("Nature rune", "^nat.*RUNE$"));
		assertTrue(regex("Nature rune", "ture"));
		assertFalse(regex("Bones", "^nat"));
	}

	@Test
	public void equalsMatchesTwoEqualNumbersOnly()
	{
		assertTrue(compares("compare.equals", 10, 10));
		assertFalse(compares("compare.equals", 10, 11));
	}

	@Test
	public void notEqualsMatchesTwoDifferentNumbersOnly()
	{
		assertTrue(compares("compare.notEquals", 10, 11));
		assertFalse(compares("compare.notEquals", 10, 10));
	}

	@Test
	public void greaterOrEqualMatchesAnEqualOrLargerLeftOnly()
	{
		assertTrue(compares("compare.greaterOrEqual", 10, 10));
		assertTrue(compares("compare.greaterOrEqual", 11, 10));
		assertFalse(compares("compare.greaterOrEqual", 9, 10));
	}

	@Test
	public void lessMatchesASmallerLeftOnly()
	{
		assertTrue(compares("compare.less", 9, 10));
		assertFalse(compares("compare.less", 10, 10));
	}

	@Test
	public void lessOrEqualMatchesAnEqualOrSmallerLeftOnly()
	{
		assertTrue(compares("compare.lessOrEqual", 10, 10));
		assertTrue(compares("compare.lessOrEqual", 9, 10));
		assertFalse(compares("compare.lessOrEqual", 11, 10));
	}

	@Test
	public void aBooleanConstantGivesItsValue()
	{
		assertTrue(matches(COINS, "{'id': 'c', 'type': 'boolean', 'value': true}", "{'from': 'c.out', 'to': 'hit.when'}"));
		assertFalse(matches(COINS, "{'id': 'c', 'type': 'boolean', 'value': false}", "{'from': 'c.out', 'to': 'hit.when'}"));
	}

	private boolean placeMatches(String type, Place place)
	{
		return matches(ItemValues.builder().name("Bones").quantity(1).place(place).build(),
			"{'id': 'test', 'type': '" + type + "'}",
			"{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void inBankIsTrueForAnItemInTheBankOnly()
	{
		assertTrue(placeMatches("item.inBank", Place.BANK));
		assertFalse(placeMatches("item.inBank", Place.INVENTORY));
		assertFalse(placeMatches("item.inBank", Place.EQUIPMENT));
		assertFalse(placeMatches("item.inBank", Place.GROUND));
	}

	@Test
	public void inInventoryIsTrueForAnItemInTheInventoryOnly()
	{
		assertTrue(placeMatches("item.inInventory", Place.INVENTORY));
		assertFalse(placeMatches("item.inInventory", Place.BANK));
		assertFalse(placeMatches("item.inInventory", Place.EQUIPMENT));
		assertFalse(placeMatches("item.inInventory", Place.GROUND));
	}

	@Test
	public void equippedIsTrueForAnItemInTheEquipmentOnly()
	{
		assertTrue(placeMatches("item.equipped", Place.EQUIPMENT));
		assertFalse(placeMatches("item.equipped", Place.INVENTORY));
		assertFalse(placeMatches("item.equipped", Place.BANK));
		assertFalse(placeMatches("item.equipped", Place.GROUND));
	}

	@Test
	public void onGroundIsTrueForAGroundStackOnly()
	{
		assertTrue(placeMatches("item.onGround", Place.GROUND));
		assertFalse(placeMatches("item.onGround", Place.INVENTORY));
		assertFalse(placeMatches("item.onGround", Place.BANK));
		assertFalse(placeMatches("item.onGround", Place.EQUIPMENT));
	}

	private LoadResult loadRegexGroup(String pattern, int group, String textNode)
	{
		Gson gson = new Gson();
		return loader.load("{\"format\": 1, \"name\": \"Test\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"yes\", \"type\": \"boolean\", \"value\": true}, " + textNode + ","
			+ "{\"id\": \"test\", \"type\": \"text.regexGroup\", \"pattern\": " + gson.toJson(pattern) + ", \"group\": " + group + "},"
			+ "{\"id\": \"format\", \"type\": \"text.format\", \"template\": \"[{a}]\"},"
			+ "{\"id\": \"show\", \"type\": \"style.label\", \"text\": \"fixed\"}],"
			+ "\"connections\": [{\"from\": \"yes.out\", \"to\": \"show.when\"}, {\"from\": \"in.out\", \"to\": \"test.text\"},"
			+ "{\"from\": \"test.out\", \"to\": \"format.a\"}, {\"from\": \"format.out\", \"to\": \"show.text\"}]}");
	}

	private String regexGroup(String text, String pattern, int group)
	{
		LoadResult result = loadRegexGroup(pattern, group,
			"{\"id\": \"in\", \"type\": \"text\", \"value\": " + new Gson().toJson(text) + "}");
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return engine.apply(Collections.singletonList(result.getFilter()), COINS).getLabel();
	}

	@Test
	public void regexGroupGivesTheTextOfTheChosenGroup()
	{
		assertEquals("[4]", regexGroup("Amulet of glory (t4)", "\\(t(\\d)\\)", 1));
		assertEquals("[hood 75]", regexGroup("Ahrim's hood 75", "hood (\\d+)", 0));
	}

	@Test
	public void aGroupThatThePatternDoesNotHaveIsALoadErrorThatNamesTheNode()
	{
		String text = "{\"id\": \"in\", \"type\": \"text\", \"value\": \"Rune (2)\"}";

		assertTrue(loadRegexGroup("(\\d+)", 3, text).getErrors()
			.contains("Node 'test' has a 'group' of 3, but its pattern has 1 group"));
		assertTrue(loadRegexGroup("(\\d+)(x)", -1, text).getErrors()
			.contains("Node 'test' has a 'group' of -1, but its pattern has 2 groups"));
		assertTrue(loadRegexGroup("(", 1, text).getErrors().stream().anyMatch(error -> error.startsWith("Node 'test' ")));
	}

	@Test
	public void regexGroupKeepsTheCaseOfTheTextAndGivesNoValueWithNoMatch()
	{
		assertEquals("[Dragon]", regexGroup("Dragon bones", "(DRAGON) bones", 1));
		assertEquals("[]", regexGroup("Bones", "(\\d+)$", 1));
		assertEquals("[]", regexGroup("b", "(a)|(b)", 1));
	}

	private String toNumber(String text)
	{
		Gson gson = new Gson();
		String in = text == null ? "{\"id\": \"in\", \"type\": \"number\", \"value\": 0}"
			: "{\"id\": \"in\", \"type\": \"text\", \"value\": " + gson.toJson(text) + "}";
		String wire = text == null ? "" : "{\"from\": \"in.out\", \"to\": \"test.text\"},";
		LoadResult result = loader.load("{\"format\": 1, \"name\": \"Test\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"yes\", \"type\": \"boolean\", \"value\": true}, " + in + ","
			+ "{\"id\": \"test\", \"type\": \"text.toNumber\"},"
			+ "{\"id\": \"format\", \"type\": \"text.format\", \"template\": \"[{a}]\"},"
			+ "{\"id\": \"show\", \"type\": \"style.label\", \"text\": \"fixed\"}],"
			+ "\"connections\": [{\"from\": \"yes.out\", \"to\": \"show.when\"}, " + wire
			+ "{\"from\": \"test.out\", \"to\": \"format.a\"}, {\"from\": \"format.out\", \"to\": \"show.text\"}]}");
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return engine.apply(Collections.singletonList(result.getFilter()), COINS).getLabel();
	}

	@Test
	public void textToNumberReadsAWholeNumberWithDigitGroupsAndSpaces()
	{
		assertEquals("[1,234]", toNumber("1234"));
		assertEquals("[1,234]", toNumber("1,234"));
		assertEquals("[-5]", toNumber("-5"));
		assertEquals("[42]", toNumber("  42  "));
	}

	@Test
	public void textToNumberGivesNoValueForAnyOtherText()
	{
		assertEquals("[]", toNumber("12a"));
		assertEquals("[]", toNumber("1.5"));
		assertEquals("[]", toNumber(""));
		assertEquals("[]", toNumber("+5"));
		assertEquals("[]", toNumber("10k"));
		assertEquals("[]", toNumber("99999999999999999999"));
		assertEquals("[]", toNumber(null));
	}

	private boolean chargesAtMostOne(Integer charges)
	{
		return matches(ItemValues.builder().name("Games necklace").quantity(1).charges(charges).build(),
			"{'id': 'charges', 'type': 'item.charges'}, {'id': 'one', 'type': 'number', 'value': 1},"
				+ "{'id': 'test', 'type': 'compare.lessOrEqual'}",
			"{'from': 'charges.out', 'to': 'test.left'}, {'from': 'one.out', 'to': 'test.right'},"
				+ "{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void chargesGivesTheChargesOfTheItemAndNoValueWhenItIsNotKnown()
	{
		assertTrue(chargesAtMostOne(1));
		assertTrue(chargesAtMostOne(0));
		assertFalse(chargesAtMostOne(8));
		assertFalse(chargesAtMostOne(null));
	}

	private String fromNumber(Long number)
	{
		String in = "{\"id\": \"in\", \"type\": \"number\", \"value\": " + (number == null ? 0 : number) + "}";
		String wire = number == null ? "" : "{\"from\": \"in.out\", \"to\": \"test.number\"},";
		LoadResult result = loader.load("{\"format\": 1, \"name\": \"Test\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"yes\", \"type\": \"boolean\", \"value\": true}, " + in + ","
			+ "{\"id\": \"test\", \"type\": \"text.fromNumber\"},"
			+ "{\"id\": \"show\", \"type\": \"style.label\", \"text\": \"fixed\"}],"
			+ "\"connections\": [{\"from\": \"yes.out\", \"to\": \"show.when\"}, " + wire
			+ "{\"from\": \"test.out\", \"to\": \"show.text\"}]}");
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return engine.apply(Collections.singletonList(result.getFilter()), COINS).getLabel();
	}

	@Test
	public void numberToTextShowsTheNumberWithDigitGroups()
	{
		assertEquals("1,234", fromNumber(1234L));
		assertEquals("-5", fromNumber(-5L));
		assertEquals("0", fromNumber(0L));
		assertEquals("fixed", fromNumber(null));
	}

	private String chargesText(ItemValues item)
	{
		LoadResult result = loader.load(("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true}, {'id': 'test', 'type': 'item.chargesText'},"
			+ "{'id': 'show', 'type': 'style.label', 'text': 'fixed'}],"
			+ "'connections': [{'from': 'yes.out', 'to': 'show.when'}, {'from': 'test.out', 'to': 'show.text'}]}").replace('\'', '"'));
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return engine.apply(Collections.singletonList(result.getFilter()), item).getLabel();
	}

	@Test
	public void chargesTextGivesInfinityTheCountOrNoValue()
	{
		assertEquals("Infinity", chargesText(ItemValues.builder().name("Ardougne cloak 1").quantity(1).unlimitedCharges(true).build()));
		assertEquals("0", chargesText(ItemValues.builder().name("Amulet of glory").quantity(1).charges(0).build()));
		assertEquals("2,500", chargesText(ItemValues.builder().name("Crystal bow").quantity(1).charges(2500).build()));
		assertEquals("fixed", chargesText(ItemValues.builder().name("Bones").quantity(1).build()));
	}

	private boolean flagMatches(String type, ItemValues item)
	{
		return matches(item, "{'id': 'test', 'type': '" + type + "'}", "{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void canHaveChargesAndCanDegradeTellTheKindOfItem()
	{
		ItemValues glory = ItemValues.builder().name("Amulet of glory").quantity(1).charges(0).canHaveCharges(true).build();
		ItemValues ahrim = ItemValues.builder().name("Ahrim's robeskirt 75").quantity(1).canHaveCharges(true).canDegrade(true).build();
		ItemValues bones = ItemValues.builder().name("Bones").quantity(1).build();
		assertTrue(flagMatches("item.canHaveCharges", glory));
		assertTrue(flagMatches("item.canHaveCharges", ahrim));
		assertFalse(flagMatches("item.canHaveCharges", bones));
		assertFalse(flagMatches("item.canDegrade", glory));
		assertTrue(flagMatches("item.canDegrade", ahrim));
		assertFalse(flagMatches("item.canDegrade", bones));
	}

	@Test
	public void tradeableIsTrueForAStackOnTheGrandExchangeOnly()
	{
		assertTrue(flagMatches("item.tradeable", ItemValues.builder().name("Nature rune").quantity(1).tradeable(true).build()));
		assertFalse(flagMatches("item.tradeable", ItemValues.builder().name("Bones").quantity(1).build()));
	}

	private boolean hasAValue(String type, ItemValues item)
	{
		return matches(item,
			"{'id': 'test', 'type': '" + type + "'},"
				+ "{'id': 'zero', 'type': 'number', 'value': 0},"
				+ "{'id': 'check', 'type': 'compare.greaterOrEqual'}",
			"{'from': 'test.out', 'to': 'check.left'},"
				+ "{'from': 'zero.out', 'to': 'check.right'},"
				+ "{'from': 'check.out', 'to': 'hit.when'}");
	}

	@Test
	public void aStackWithNoGePriceHasNoGeValue()
	{
		ItemValues bones = ItemValues.builder().name("Bones").quantity(5).haPrice(1).build();
		assertFalse(hasAValue("item.gePrice", bones));
		assertFalse(hasAValue("item.stackGeValue", bones));
		assertTrue(hasAValue("item.haPrice", bones));
	}
}
