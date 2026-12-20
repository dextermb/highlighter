package com.dextermb.highlighter;

import java.awt.Color;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class MenuTextTest
{
	private static final Color GREY = new Color(0x80, 0x80, 0x80);

	@Test
	public void theItemNameTakesTheNewColourInPlaceOfTheOrange()
	{
		assertEquals("<col=808080>Coins", MenuText.colour("<col=ff9040>Coins", GREY));
	}

	@Test
	public void theTextKeepsNoClosingTagSoTheCorePluginCanStillFindTheColour()
	{
		assertEquals("<col=808080>Coins (5)", MenuText.colour("<col=00ff00>Coins</col> (5)", GREY));
	}

	@Test
	public void theOptionWithNoTagTakesTheNewColour()
	{
		assertEquals("<col=808080>Take", MenuText.colour("Take", GREY));
	}
}
