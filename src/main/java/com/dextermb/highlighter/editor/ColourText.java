package com.dextermb.highlighter.editor;

import java.awt.Color;

final class ColourText
{
	private ColourText()
	{
	}

	static String of(Color colour)
	{
		return String.format("#%06X", colour.getRGB() & 0xFFFFFF);
	}
}
