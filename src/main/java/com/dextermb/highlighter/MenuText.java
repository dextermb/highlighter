package com.dextermb.highlighter;

import java.awt.Color;
import java.util.regex.Pattern;
import net.runelite.client.util.ColorUtil;

final class MenuText
{
	private static final Pattern COLOUR_TAGS = Pattern.compile("</?col(=[0-9a-fA-F]{6})?>");

	private MenuText()
	{
	}

	static String colour(String text, Color colour)
	{
		return ColorUtil.prependColorTag(COLOUR_TAGS.matcher(text).replaceAll(""), colour);
	}
}
