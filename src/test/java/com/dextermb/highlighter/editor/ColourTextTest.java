package com.dextermb.highlighter.editor;

import java.awt.Color;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class ColourTextTest
{
	@Test
	public void aChosenColourIsWrittenAsAnUpperCaseHexCode()
	{
		assertEquals("#1A2BFC", ColourText.of(new Color(0x1a, 0x2b, 0xfc)));
	}
}
