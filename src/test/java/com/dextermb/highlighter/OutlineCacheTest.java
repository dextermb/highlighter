package com.dextermb.highlighter;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import org.junit.Test;

public class OutlineCacheTest
{
	private final List<Integer> loads = new ArrayList<>();
	private final OutlineCache cache = new OutlineCache((id, quantity, colour) ->
	{
		loads.add(id);
		return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
	});

	@Test
	public void aSecondCallForTheSameOutlineDoesNotLoadAgain()
	{
		BufferedImage first = cache.outline(561, 10, Color.YELLOW);
		BufferedImage second = cache.outline(561, 10, Color.YELLOW);

		assertSame(first, second);
		assertEquals(1, loads.size());
	}

	@Test
	public void aNewColourOrQuantityLoadsAgain()
	{
		cache.outline(561, 10, Color.YELLOW);
		cache.outline(561, 10, Color.RED);
		cache.outline(561, 11, Color.YELLOW);

		assertEquals(3, loads.size());
	}

	@Test
	public void pastTheLimitTheImageUsedLongestAgoGoesFirst()
	{
		for (int id = 0; id < 1024; id++)
		{
			cache.outline(id, 1, Color.YELLOW);
		}
		cache.outline(0, 1, Color.YELLOW);

		cache.outline(1024, 1, Color.YELLOW);
		cache.outline(0, 1, Color.YELLOW);
		assertEquals(1025, loads.size());

		cache.outline(1, 1, Color.YELLOW);
		assertEquals(1026, loads.size());
	}

	@Test
	public void aClearMakesTheNextCallLoadAgain()
	{
		cache.outline(561, 10, Color.YELLOW);
		cache.clear();
		cache.outline(561, 10, Color.YELLOW);

		assertEquals(2, loads.size());
	}
}
