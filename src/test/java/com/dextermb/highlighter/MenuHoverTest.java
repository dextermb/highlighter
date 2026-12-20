package com.dextermb.highlighter;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class MenuHoverTest
{
	private static final int MENU_X = 100;
	private static final int MENU_Y = 200;
	private static final int MENU_WIDTH = 150;
	private static final int ENTRIES = 3;

	private static int hovered(int mouseX, int mouseY)
	{
		return MenuHover.index(MENU_X, MENU_Y, MENU_WIDTH, ENTRIES, mouseX, mouseY);
	}

	@Test
	public void theFirstRowUnderTheHeaderIsTheLastEntryOfTheArray()
	{
		assertEquals(2, hovered(150, 224));
	}

	@Test
	public void theHeaderHoversNoEntry()
	{
		assertEquals(MenuHover.NONE, hovered(150, 210));
	}

	@Test
	public void theLastRowIsTheFirstEntryAndBelowItIsNoEntry()
	{
		assertEquals(0, hovered(150, 263));
		assertEquals(MenuHover.NONE, hovered(150, 264));
		assertEquals(MenuHover.NONE, hovered(150, 280));
	}

	@Test
	public void aMouseBesideTheMenuHoversNoEntry()
	{
		assertEquals(MenuHover.NONE, hovered(100, 224));
		assertEquals(MenuHover.NONE, hovered(250, 224));
		assertEquals(2, hovered(101, 224));
		assertEquals(2, hovered(249, 224));
	}
}
