package com.dextermb.highlighter.editor;

import java.util.Arrays;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class TabStripTest
{
	private final TabStrip tabs = new TabStrip();

	@Test
	public void theStripStartsWithTheFilterTabActiveAndTheTemplatesTab()
	{
		assertEquals(Arrays.asList(TabStrip.FILTER, TabStrip.TEMPLATES), tabs.tabs());
		assertEquals(TabStrip.FILTER, tabs.active());
	}

	@Test
	public void anOpenAddsOneTabForEachTemplateAndMakesItActive()
	{
		tabs.open("worth.json");
		tabs.open("clues.json");
		tabs.open("worth.json");

		assertEquals(Arrays.asList(TabStrip.FILTER, TabStrip.TEMPLATES, "worth.json", "clues.json"), tabs.tabs());
		assertEquals("worth.json", tabs.active());
		assertTrue(tabs.has("clues.json"));
	}

	@Test
	public void aCloseOfTheActiveTabMakesTheTabOnItsLeftActiveAndTheFixedTabsStay()
	{
		tabs.open("worth.json");
		tabs.open("clues.json");
		tabs.select("worth.json");

		assertTrue(tabs.close("worth.json"));
		assertFalse(tabs.close(TabStrip.FILTER));
		assertFalse(tabs.close(TabStrip.TEMPLATES));

		assertEquals(Arrays.asList(TabStrip.FILTER, TabStrip.TEMPLATES, "clues.json"), tabs.tabs());
		assertEquals(TabStrip.TEMPLATES, tabs.active());
		assertFalse(tabs.has("worth.json"));
	}

	@Test
	public void aCloseOfAnotherTabKeepsTheActiveTab()
	{
		tabs.open("worth.json");
		tabs.open("clues.json");

		tabs.close("worth.json");

		assertEquals("clues.json", tabs.active());
	}

	@Test
	public void nextAndPreviousGoRoundTheStrip()
	{
		tabs.open("worth.json");

		tabs.next();
		assertEquals(TabStrip.FILTER, tabs.active());
		tabs.previous();
		assertEquals("worth.json", tabs.active());
		tabs.previous();
		assertEquals(TabStrip.TEMPLATES, tabs.active());
	}
}
