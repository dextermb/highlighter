package com.dextermb.highlighter.editor;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class NodeNavigationTest
{
	private final List<String> ids = Arrays.asList("a", "b", "c");

	private static HashSet<String> set(String... ids)
	{
		return new HashSet<>(Arrays.asList(ids));
	}

	@Test
	public void withNoSelectionTabSelectsTheFirstNodeAndShiftTabTheLast()
	{
		assertEquals("a", NodeNavigation.next(ids, set(), true));
		assertEquals("c", NodeNavigation.next(ids, set(), false));
	}

	@Test
	public void tabSelectsTheNextNodeAndShiftTabThePreviousNodeInFileOrder()
	{
		assertEquals("b", NodeNavigation.next(ids, set("a"), true));
		assertEquals("a", NodeNavigation.next(ids, set("b"), false));
	}

	@Test
	public void thereIsNoNodeAfterTheLastNodeOrBeforeTheFirstNode()
	{
		assertEquals(null, NodeNavigation.next(ids, set("c"), true));
		assertEquals(null, NodeNavigation.next(ids, set("a"), false));
		assertEquals(null, NodeNavigation.next(Collections.emptyList(), set(), true));
	}

	@Test
	public void fromAGroupTabSelectsTheNodeAfterItsLastNodeAndShiftTabTheNodeBeforeItsFirst()
	{
		assertEquals("c", NodeNavigation.next(ids, set("a", "b"), true));
		assertEquals("a", NodeNavigation.next(ids, set("b", "c"), false));
		assertEquals(null, NodeNavigation.next(ids, set("a", "c"), true));
	}
}
