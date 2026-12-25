package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.Filter;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterGroup;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.LoadResult;
import com.dextermb.highlighter.filter.Place;
import com.google.gson.Gson;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class InventoryStylesTest
{
	private final FilterLoader loader = new FilterLoader(new Gson());
	private final List<Integer> loads = new ArrayList<>();
	private final InventoryStyles styles = new InventoryStyles(new FilterEngine(), (id, quantity, place) ->
	{
		loads.add(id);
		return ItemValues.builder().name(id == 561 ? "Nature rune" : "Bones").quantity(quantity).place(place).build();
	});

	private Filter load(String json)
	{
		LoadResult result = loader.load(json.replace('\'', '"'));
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return result.getFilter();
	}

	private List<FilterGroup> outlineRunes()
	{
		Filter filter = load("{'format': 1, 'name': 'Runes', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'name', 'type': 'item.name'}, {'id': 'rune', 'type': 'text.wildcard', 'pattern': '*rune*'},"
			+ "{'id': 'outline', 'type': 'inventory.outline', 'colour': '#AA00FF'}],"
			+ "'connections': [{'from': 'name.out', 'to': 'rune.text'}, {'from': 'rune.out', 'to': 'outline.when'}]}");
		return Collections.singletonList(new FilterGroup("Filters", Collections.singletonList(filter)));
	}

	@Test
	public void anInventoryItemGetsTheResultOfTheFilters()
	{
		styles.setGroups(outlineRunes());

		assertEquals(new Color(0xAA, 0x00, 0xFF), styles.display(561, 10, Place.INVENTORY).getInventoryOutline());
		assertEquals(null, styles.display(526, 1, Place.INVENTORY).getInventoryOutline());
	}

	@Test
	public void theSameItemAndQuantityInTwoPlacesGetsTheResultOfEachPlace()
	{
		Filter filter = load("{'format': 1, 'name': 'Bank', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'bank', 'type': 'item.inBank'},"
			+ "{'id': 'outline', 'type': 'inventory.outline', 'colour': '#AA00FF'}],"
			+ "'connections': [{'from': 'bank.out', 'to': 'outline.when'}]}");
		styles.setGroups(Collections.singletonList(new FilterGroup("Filters", Collections.singletonList(filter))));

		assertEquals(new Color(0xAA, 0x00, 0xFF), styles.display(561, 10, Place.BANK).getInventoryOutline());
		assertEquals(null, styles.display(561, 10, Place.INVENTORY).getInventoryOutline());
	}

	@Test
	public void aSecondLookupOfTheSameItemAndQuantityUsesTheKeptResult()
	{
		styles.setGroups(outlineRunes());

		styles.display(561, 10, Place.INVENTORY);
		styles.display(561, 10, Place.INVENTORY);
		styles.display(561, 11, Place.INVENTORY);

		assertEquals(2, loads.size());
	}

	@Test
	public void aClearOrNewFiltersMakeTheNextLookupRunTheFiltersAgain()
	{
		styles.setGroups(Collections.emptyList());
		assertEquals(null, styles.display(561, 10, Place.INVENTORY).getInventoryOutline());

		styles.setGroups(outlineRunes());
		assertEquals(new Color(0xAA, 0x00, 0xFF), styles.display(561, 10, Place.INVENTORY).getInventoryOutline());

		styles.clear();
		styles.display(561, 10, Place.INVENTORY);

		assertEquals(3, loads.size());
	}

	@Test
	public void theKeptResultsClearWhenTheyReachTheLimit()
	{
		styles.setGroups(outlineRunes());
		for (int id = 0; id < 2048; id++)
		{
			styles.display(id, 1, Place.INVENTORY);
		}
		styles.display(0, 1, Place.INVENTORY);
		assertEquals(2048, loads.size());

		styles.display(2048, 1, Place.INVENTORY);
		styles.display(0, 1, Place.INVENTORY);

		assertEquals(2050, loads.size());
	}

	@Test
	public void aLookupInTheInventoryDoesNotChangeACounter()
	{
		Filter counted = load("{'format': 1, 'name': 'Count', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true}, {'id': 'count', 'type': 'state.counter'},"
			+ "{'id': 'format', 'type': 'text.format', 'template': '{a}'},"
			+ "{'id': 'tag', 'type': 'inventory.label', 'text': 'x', 'colour': '#FFFFFF', 'position': 'bottomLeft'}],"
			+ "'connections': [{'from': 'yes.out', 'to': 'count.count'}, {'from': 'yes.out', 'to': 'tag.when'},"
			+ "{'from': 'count.out', 'to': 'format.a'}, {'from': 'format.out', 'to': 'tag.text'}]}");
		styles.setGroups(Collections.singletonList(new FilterGroup("Filters", Collections.singletonList(counted))));

		styles.display(561, 10, Place.INVENTORY);
		styles.clear();

		assertEquals("0", styles.display(561, 10, Place.INVENTORY).getInventoryLabel().getText());
	}
}
