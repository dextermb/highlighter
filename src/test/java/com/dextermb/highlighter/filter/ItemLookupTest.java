package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class ItemLookupTest
{
	private static final ItemValues BONES = ItemValues.builder().name("Bones").quantity(1).build();

	private final FilterLoader loader = new FilterLoader(new Gson());

	private static class FixedLookup implements ItemLookup
	{
		private final Map<Integer, Long> gePrices = new HashMap<>();
		private final Map<Integer, Integer> haPrices = new HashMap<>();
		private final Set<Integer> tradeable = new HashSet<>();

		FixedLookup ge(int id, long price)
		{
			gePrices.put(id, price);
			return this;
		}

		FixedLookup ha(int id, int price)
		{
			haPrices.put(id, price);
			return this;
		}

		@Override
		public long gePrice(int id)
		{
			return gePrices.getOrDefault(id, 0L);
		}

		FixedLookup canTrade(int id)
		{
			tradeable.add(id);
			return this;
		}

		@Override
		public int haPrice(int id)
		{
			return haPrices.getOrDefault(id, 0);
		}

		@Override
		public boolean tradeable(int id)
		{
			return tradeable.contains(id);
		}
	}

	private boolean matches(ItemLookup lookup, String nodes, String connections)
	{
		String json = ("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [" + nodes + ", {'id': 'hit', 'type': 'style.label', 'text': 'hit'}],"
			+ "'connections': [" + connections + "]}").replace('\'', '"');
		LoadResult result = loader.load(json);
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		Display display = new FilterEngine(lookup).apply(Collections.singletonList(result.getFilter()), BONES);
		return "hit".equals(display.getLabel());
	}

	private boolean gives(ItemLookup lookup, String type, int item, long expected)
	{
		return matches(lookup,
			"{'id': 'test', 'type': '" + type + "', 'item': " + item + "},"
				+ "{'id': 'expected', 'type': 'number', 'value': " + expected + "},"
				+ "{'id': 'check', 'type': 'compare.equals'}",
			"{'from': 'test.out', 'to': 'check.left'},"
				+ "{'from': 'expected.out', 'to': 'check.right'},"
				+ "{'from': 'check.out', 'to': 'hit.when'}");
	}

	@Test
	public void geValueGivesTheGrandExchangePriceOfTheNamedItem()
	{
		ItemLookup prices = new FixedLookup().ge(561, 105);
		assertTrue(gives(prices, "lookup.gePrice", 561, 105));
	}

	private boolean hasAValue(ItemLookup lookup, String type, int item)
	{
		return matches(lookup,
			"{'id': 'test', 'type': '" + type + "', 'item': " + item + "},"
				+ "{'id': 'zero', 'type': 'number', 'value': 0},"
				+ "{'id': 'check', 'type': 'compare.greaterOrEqual'}",
			"{'from': 'test.out', 'to': 'check.left'},"
				+ "{'from': 'zero.out', 'to': 'check.right'},"
				+ "{'from': 'check.out', 'to': 'hit.when'}");
	}

	@Test
	public void geValueOfAnItemWithNoPriceGivesNoValue()
	{
		ItemLookup prices = new FixedLookup().ge(561, 105);
		assertTrue(hasAValue(prices, "lookup.gePrice", 561));
		assertFalse(hasAValue(prices, "lookup.gePrice", 526));
	}

	@Test
	public void haValueGivesTheHighAlchemyPriceOfTheNamedItem()
	{
		ItemLookup prices = new FixedLookup().ha(1747, 1650);
		assertTrue(gives(prices, "lookup.haPrice", 1747, 1650));
	}

	private boolean isTrue(ItemLookup lookup, String type, int item)
	{
		return matches(lookup,
			"{'id': 'test', 'type': '" + type + "', 'item': " + item + "}",
			"{'from': 'test.out', 'to': 'hit.when'}");
	}

	@Test
	public void tradeableIsTrueForAnItemOnTheGrandExchangeOnly()
	{
		ItemLookup items = new FixedLookup().canTrade(561);
		assertTrue(isTrue(items, "lookup.tradeable", 561));
		assertFalse(isTrue(items, "lookup.tradeable", 526));
	}

	@Test
	public void aFilterGivesTheItemsThatItsLookupNodesName()
	{
		String json = ("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'logout',"
			+ "'nodes': [{'id': 'nature', 'type': 'lookup.gePrice', 'item': 561},"
			+ "{'id': 'alch', 'type': 'lookup.haPrice', 'item': 561},"
			+ "{'id': 'bones', 'type': 'lookup.tradeable', 'item': 526},"
			+ "{'id': 'name', 'type': 'item.name'}],"
			+ "'connections': []}").replace('\'', '"');

		Filter filter = loader.load(json).getFilter();

		assertEquals(new HashSet<>(Arrays.asList(561, 526)), filter.lookupIds());
	}

	@Test
	public void aSnapshotKeepsTheValuesOfItsItemsAndNoOthers()
	{
		FixedLookup live = new FixedLookup().ge(561, 105).ha(561, 108).canTrade(561).ge(526, 90);

		ItemLookup snapshot = ItemLookup.snapshot(live, Collections.singleton(561));
		live.ge(561, 200);

		assertEquals(105, snapshot.gePrice(561));
		assertEquals(108, snapshot.haPrice(561));
		assertTrue(snapshot.tradeable(561));
		assertEquals(0, snapshot.gePrice(526));
		assertFalse(snapshot.tradeable(526));
	}
}
