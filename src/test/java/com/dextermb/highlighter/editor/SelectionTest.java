package com.dextermb.highlighter.editor;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class SelectionTest
{
	private final Selection selection = new Selection();

	private static Set<String> set(String... ids)
	{
		return new LinkedHashSet<>(Arrays.asList(ids));
	}

	@Test
	public void aClickSelectsOneNodeAndAShiftClickAddsOrRemovesIt()
	{
		selection.press("a", false);
		assertEquals(set("a"), selection.ids());

		selection.press("b", false);
		assertEquals(set("b"), selection.ids());

		selection.press("c", true);
		selection.press("a", true);
		assertEquals(set("b", "c", "a"), selection.ids());

		selection.press("c", true);
		assertEquals(set("b", "a"), selection.ids());
	}

	@Test
	public void aClickOnANodeOfTheGroupKeepsTheGroupSoThatADragMovesAllOfIt()
	{
		selection.press("a", false);
		selection.press("b", true);

		selection.press("a", false);

		assertEquals(set("a", "b"), selection.ids());
	}

	@Test
	public void aClickOnTheEmptyCanvasClearsTheSelectionButAShiftClickKeepsIt()
	{
		selection.press("a", false);
		selection.press("b", true);

		selection.press(null, true);
		assertEquals(set("a", "b"), selection.ids());

		selection.press(null, false);
		assertEquals(Collections.emptySet(), selection.ids());
	}

	@Test
	public void aBoxReplacesTheSelectionAndAShiftBoxAddsToItOnlyWhenItIsApplied()
	{
		selection.press("a", false);

		Set<String> box = selection.withBox(set("b", "c"), false);
		assertEquals(set("b", "c"), box);
		assertEquals(set("a"), selection.ids());

		Set<String> shiftBox = selection.withBox(set("c", "a"), true);
		assertEquals(set("a", "c"), shiftBox);

		selection.replace(box);
		assertEquals(set("b", "c"), selection.ids());
	}
}
