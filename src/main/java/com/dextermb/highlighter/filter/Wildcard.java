package com.dextermb.highlighter.filter;

import java.util.Locale;

final class Wildcard
{
	private final String pattern;

	Wildcard(String pattern)
	{
		this.pattern = pattern.toLowerCase(Locale.ROOT);
	}

	boolean matches(String input)
	{
		String text = input.toLowerCase(Locale.ROOT);
		int t = 0;
		int p = 0;
		int star = -1;
		int resume = 0;
		while (t < text.length())
		{
			if (p < pattern.length() && (pattern.charAt(p) == '?' || pattern.charAt(p) == text.charAt(t)))
			{
				t++;
				p++;
			}
			else if (p < pattern.length() && pattern.charAt(p) == '*')
			{
				star = p++;
				resume = t;
			}
			else if (star >= 0)
			{
				p = star + 1;
				t = ++resume;
			}
			else
			{
				return false;
			}
		}
		while (p < pattern.length() && pattern.charAt(p) == '*')
		{
			p++;
		}
		return p == pattern.length();
	}
}
