package com.dextermb.highlighter.filter;

import java.util.HashSet;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class KnownChargesTest
{
	@Test
	public void eachItemHasOneRow()
	{
		assertEquals(KnownCharges.ROWS.size(), new HashSet<>(KnownCharges.ROWS).size());
	}

	@Test
	public void noItemIsBothACountAndUnlimited()
	{
		for (Integer id : KnownCharges.UNLIMITED)
		{
			assertFalse("item " + id, KnownCharges.COUNTS.containsKey(id));
		}
	}

	@Test
	public void eachCountIsZeroOrMore()
	{
		for (Map.Entry<Integer, Integer> row : KnownCharges.COUNTS.entrySet())
		{
			assertTrue("item " + row.getKey(), row.getValue() >= 0);
		}
	}
}
