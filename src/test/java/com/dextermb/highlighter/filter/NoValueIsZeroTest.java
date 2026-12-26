package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import java.util.Collections;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class NoValueIsZeroTest
{
	private static final ItemValues BONES = ItemValues.builder().name("Bones").quantity(1).build();

	private final FilterLoader loader = new FilterLoader(new Gson());
	private final FilterEngine engine = new FilterEngine();

	private Filter load(String nodes, String connections)
	{
		String json = ("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [" + nodes + ", {'id': 'yes', 'type': 'boolean', 'value': true},"
			+ "{'id': 'show', 'type': 'text.format', 'template': '{a}'},"
			+ "{'id': 'label', 'type': 'style.label', 'text': 'fixed'}],"
			+ "'connections': [" + (connections.isEmpty() ? "" : connections + ",")
			+ "{'from': 'test.out', 'to': 'show.a'}, {'from': 'yes.out', 'to': 'label.when'},"
			+ "{'from': 'show.out', 'to': 'label.text'}]}").replace('\'', '"');
		LoadResult result = loader.load(json);
		assertEquals("[]", result.getErrors().toString());
		return result.getFilter();
	}

	private String label(Filter filter, ItemValues item)
	{
		return engine.apply(Collections.singletonList(filter), item).getLabel();
	}

	private String shows(ItemValues item, String nodes, String connections)
	{
		return label(load(nodes, connections), item);
	}

	private String itemShows(String type, String setting, ItemValues item)
	{
		return shows(item, "{'id': 'test', 'type': '" + type + "'" + setting + "}", "");
	}

	@Test
	public void chargesWithNoValueIsZeroGivesZeroForAnItemWithNoCount()
	{
		assertEquals("", itemShows("item.charges", "", BONES));
		assertEquals("0", itemShows("item.charges", ", 'noValueIsZero': true", BONES));
		assertEquals("", itemShows("item.charges", ", 'noValueIsZero': false", BONES));
	}

	@Test
	public void chargesWithNoValueIsZeroKeepsNoValueForAnUnlimitedItem()
	{
		ItemValues cloak = ItemValues.builder().name("Ardougne cloak 1").quantity(1).unlimitedCharges(true).build();
		assertEquals("", itemShows("item.charges", ", 'noValueIsZero': true", cloak));
	}

	@Test
	public void chargesTextWithNoValueIsZeroShowsZeroAndKeepsInfinity()
	{
		ItemValues cloak = ItemValues.builder().name("Ardougne cloak 1").quantity(1).unlimitedCharges(true).build();
		assertEquals("0", itemShows("item.chargesText", ", 'noValueIsZero': true", BONES));
		assertEquals("Infinity", itemShows("item.chargesText", ", 'noValueIsZero': true", cloak));
	}

	@Test
	public void theGeValueNodesWithNoValueIsZeroGiveZeroForAnItemWithNoPrice()
	{
		assertEquals("0", itemShows("item.gePrice", ", 'noValueIsZero': true", BONES));
		assertEquals("0", itemShows("item.stackGeValue", ", 'noValueIsZero': true", BONES));
		assertEquals("0", itemShows("lookup.gePrice", ", 'item': 526, 'noValueIsZero': true", BONES));
		assertEquals("", itemShows("lookup.gePrice", ", 'item': 526", BONES));
	}

	@Test
	public void aGeLookupWithNoValueIsZeroStillNamesItsItem()
	{
		Filter filter = load("{'id': 'test', 'type': 'lookup.gePrice', 'item': 561, 'noValueIsZero': true}", "");

		assertEquals(Collections.singleton(561), filter.lookupIds());
	}

	@Test
	public void despawnTicksWithNoValueIsZeroGivesZeroForAStackWithNoTimer()
	{
		assertEquals("0", itemShows("item.ticksToDespawn", ", 'noValueIsZero': true", BONES));
	}

	@Test
	public void aVariableWithNoValueIsZeroGivesZeroBeforeItsFirstSet()
	{
		assertEquals("0", itemShows("state.variable", ", 'noValueIsZero': true", BONES));
	}

	@Test
	public void aVariableWithNoValueIsZeroKeepsTheValueThatAStackSets()
	{
		Filter filter = load("{'id': 'test', 'type': 'state.variable', 'noValueIsZero': true},"
				+ "{'id': 'seven', 'type': 'number', 'value': 7}, {'id': 'on', 'type': 'boolean', 'value': true}",
			"{'from': 'on.out', 'to': 'test.set'}, {'from': 'seven.out', 'to': 'test.value'}");

		engine.appeared(Collections.singletonList(filter), BONES);

		assertEquals("7", label(filter, BONES));
	}

	@Test
	public void textToNumberWithNoValueIsZeroGivesZeroForTextThatIsNotANumber()
	{
		assertEquals("0", shows(BONES, "{'id': 'test', 'type': 'text.toNumber', 'noValueIsZero': true},"
			+ "{'id': 'in', 'type': 'text', 'value': 'abc'}", "{'from': 'in.out', 'to': 'test.text'}"));
	}

	private String mathShows(String type, String rightWire)
	{
		return shows(BONES, "{'id': 'test', 'type': '" + type + "', 'noValueIsZero': true},"
				+ "{'id': 'five', 'type': 'number', 'value': 5}, {'id': 'zero', 'type': 'number', 'value': 0}",
			"{'from': 'five.out', 'to': 'test.left'}" + rightWire);
	}

	@Test
	public void aMathNodeWithNoValueIsZeroGivesZeroWhenAnInputHasNoValue()
	{
		for (String type : new String[]{"math.add", "math.subtract", "math.multiply", "math.minimum", "math.maximum", "math.divide"})
		{
			assertEquals(type, "0", mathShows(type, ""));
		}
		assertEquals("0", mathShows("math.divide", ", {'from': 'zero.out', 'to': 'test.right'}"));
		assertEquals("5", mathShows("math.add", ", {'from': 'zero.out', 'to': 'test.right'}"));
	}

	@Test
	public void numberToTextWithNoValueIsZeroShowsZeroWhenItsInputHasNoValue()
	{
		assertEquals("0", itemShows("text.fromNumber", ", 'noValueIsZero': true", BONES));
	}

	@Test
	public void aNoValueIsZeroThatIsNotTrueOrFalseGivesALoadError()
	{
		LoadResult result = loader.load(("{'format': 1, 'name': 'Bad', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'charges', 'type': 'item.charges', 'noValueIsZero': 'yes'}], 'connections': []}").replace('\'', '"'));

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("charges"));
		assertTrue(error, error.contains("noValueIsZero"));
	}
}
