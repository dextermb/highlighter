package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.NpcValues;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public class NpcReadTest
{
	@Test
	public void theNameLosesItsColourTags()
	{
		NpcValues values = NpcRead.values(3028, "<col=ffff00>Goblin</col>", 2, 1, false, false, false);

		assertEquals(NpcValues.builder().id(3028).name("Goblin").level(2).size(1).build(), values);
	}

	@Test
	public void anEmptyNameOrTheNameNullGivesNoName()
	{
		assertNull(NpcRead.values(1, null, 0, 1, false, false, false).getName());
		assertNull(NpcRead.values(1, "null", 0, 1, false, false, false).getName());
		assertNull(NpcRead.values(1, "", 0, 1, false, false, false).getName());
	}

	@Test
	public void theFlagsAndTheSizePassThrough()
	{
		NpcValues values = NpcRead.values(8029, "Vorki", 0, 1, true, true, false);

		assertEquals(true, values.isFollower());
		assertEquals(true, values.isDead());
		assertEquals(1, values.getSize());
	}

	@Test
	public void theSlayerTaskFlagPassesThrough()
	{
		assertEquals(true, NpcRead.values(3028, "Goblin", 2, 1, false, false, true).isSlayerTask());
		assertEquals(false, NpcRead.values(3028, "Goblin", 2, 1, false, false, false).isSlayerTask());
	}
}
