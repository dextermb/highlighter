package com.dextermb.highlighter.item;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class ItemNamesTest
{
	private static ItemNames names()
	{
		Map<Integer, String> names = new HashMap<>();
		names.put(536, "Dragon bones");
		names.put(526, "Bones");
		names.put(532, "Big bones");
		names.put(561, "Nature rune");
		names.put(554, "Fire rune");
		names.put(5, "Bronze 5 sword");
		return ItemNames.of(names);
	}

	@Test
	public void anItemIdGivesItsNameAndAnUnknownIdGivesNone()
	{
		assertEquals("Nature rune", names().name(561));
		assertNull(names().name(999));
	}

	private static List<Integer> ids(List<ItemName> items)
	{
		return items.stream().map(ItemName::getId).collect(Collectors.toList());
	}

	@Test
	public void aSearchGivesTheNamesThatStartWithTheTextFirstThenTheNamesThatHoldIt()
	{
		assertEquals(Arrays.asList(526, 532, 536), ids(names().search("BONES", 500)));
		assertEquals(Arrays.asList(554, 561), ids(names().search("rune", 500)));
		assertEquals(Arrays.asList(526, 532), ids(names().search("bones", 2)));
	}

	@Test
	public void aSearchWithDigitsGivesTheExactIdFirstThenTheIdsThatStartWithThem()
	{
		assertEquals(Arrays.asList(5, 526, 532, 536, 554, 561), ids(names().search("5", 500)));
		assertEquals(Arrays.asList(532, 536), ids(names().search("53", 500)));
	}

	@Test
	public void anEmptySearchGivesNoItems()
	{
		assertTrue(names().search("  ", 500).isEmpty());
	}

	@Test
	public void theFullListGivesEachItemInIdOrder()
	{
		assertEquals(Arrays.asList(5, 526, 532, 536, 554, 561), ids(names().all()));
		assertEquals(6, names().size());
	}

	@Test
	public void anItemHasAPositionInTheFullListAndAnUnknownIdHasNone()
	{
		assertEquals(5, names().position(561));
		assertEquals(0, names().position(5));
		assertEquals(-1, names().position(999));
	}
}
