package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class OwnershipRuleTest
{
	@Test
	public void mineLetsThroughTheStacksOfThePlayerOnly()
	{
		assertTrue(OwnershipRule.MINE.allows(Ownership.SELF));
		assertFalse(OwnershipRule.MINE.allows(Ownership.GROUP));
		assertFalse(OwnershipRule.MINE.allows(Ownership.OTHER));
		assertFalse(OwnershipRule.MINE.allows(Ownership.NONE));
	}

	@Test
	public void mineAndMyGroupLetsThroughTheStacksOfThePlayerAndTheGroup()
	{
		assertTrue(OwnershipRule.MINE_AND_GROUP.allows(Ownership.SELF));
		assertTrue(OwnershipRule.MINE_AND_GROUP.allows(Ownership.GROUP));
		assertFalse(OwnershipRule.MINE_AND_GROUP.allows(Ownership.OTHER));
		assertFalse(OwnershipRule.MINE_AND_GROUP.allows(Ownership.NONE));
	}

	@Test
	public void anyonesLetsThroughEveryStack()
	{
		for (Ownership ownership : Ownership.values())
		{
			assertTrue(OwnershipRule.ANYONE.allows(ownership));
		}
	}

	@Test
	public void eachOptionLetsThroughAnItemWithNoOwnershipValue()
	{
		for (OwnershipRule rule : OwnershipRule.values())
		{
			assertTrue(rule.allows(null));
		}
	}

	@Test
	public void theDropdownShowsTheWordsOfTheOwnedByNode()
	{
		assertEquals("Mine", OwnershipRule.MINE.toString());
		assertEquals("Mine and my group", OwnershipRule.MINE_AND_GROUP.toString());
		assertEquals("Anyone's", OwnershipRule.ANYONE.toString());
	}
}
