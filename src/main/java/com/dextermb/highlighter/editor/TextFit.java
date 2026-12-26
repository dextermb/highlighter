package com.dextermb.highlighter.editor;

import java.util.function.ToIntFunction;

final class TextFit
{
	private TextFit()
	{
	}

	static final String ELLIPSIS = "\u2026";

	static String fit(String text, ToIntFunction<String> measure, int width)
	{
		if (measure.applyAsInt(text) <= width)
		{
			return text;
		}
		for (int end = text.length() - 1; end > 0; end--)
		{
			String cut = text.substring(0, end).trim() + ELLIPSIS;
			if (measure.applyAsInt(cut) <= width)
			{
				return cut;
			}
		}
		return ELLIPSIS;
	}
}
