package com.dextermb.highlighter;

import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.assertArrayEquals;
import org.junit.Test;

public class MenuOrderTest
{
	private final Map<String, Integer> priorities = new HashMap<>();

	private String[] sort(String... entries)
	{
		return MenuOrder.sortItemRuns(entries, entry -> entry.startsWith("item"),
			entry -> priorities.getOrDefault(entry, 0));
	}

	@Test
	public void aPrioritisedItemGoesToTheTopOfItsRun()
	{
		priorities.put("item-b", 5);

		assertArrayEquals(new String[]{"walk", "item-a", "item-c", "item-b"},
			sort("walk", "item-a", "item-b", "item-c"));
	}

	@Test
	public void itemsWithTheSamePriorityKeepTheOrderOfTheClient()
	{
		priorities.put("item-a", 3);
		priorities.put("item-c", 3);

		assertArrayEquals(new String[]{"item-b", "item-a", "item-c"},
			sort("item-a", "item-b", "item-c"));
	}

	@Test
	public void eachRunIsSortedOnItsOwn()
	{
		priorities.put("item-a1", 5);
		priorities.put("item-b1", 5);

		assertArrayEquals(new String[]{"item-a2", "item-a1", "npc", "item-b2", "item-b1"},
			sort("item-a1", "item-a2", "npc", "item-b1", "item-b2"));
	}

	@Test
	public void anItemNeverMovesAcrossAnotherEntry()
	{
		priorities.put("item-a", 9);

		assertArrayEquals(new String[]{"walk", "item-a", "npc", "item-b"},
			sort("walk", "item-a", "npc", "item-b"));
	}
}
