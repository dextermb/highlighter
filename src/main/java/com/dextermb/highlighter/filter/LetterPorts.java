package com.dextermb.highlighter.filter;

import java.util.regex.Pattern;

public final class LetterPorts
{
	private static final Pattern LETTERS = Pattern.compile("[a-z]{1,4}");

	private LetterPorts()
	{
	}

	public static String name(int index)
	{
		StringBuilder name = new StringBuilder();
		for (int rest = index + 1; rest > 0; rest = (rest - 1) / 26)
		{
			name.insert(0, (char) ('a' + (rest - 1) % 26));
		}
		return name.toString();
	}

	public static int index(String name)
	{
		if (!LETTERS.matcher(name).matches())
		{
			return -1;
		}
		int index = 0;
		for (char letter : name.toCharArray())
		{
			index = index * 26 + letter - 'a' + 1;
		}
		return index - 1;
	}
}
