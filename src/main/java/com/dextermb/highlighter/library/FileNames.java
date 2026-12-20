package com.dextermb.highlighter.library;

import java.util.Collection;
import java.util.Locale;

public final class FileNames
{
	private FileNames()
	{
	}

	public static String free(String name, Collection<String> taken)
	{
		String base = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
		if (base.isEmpty())
		{
			base = "filter";
		}
		String file = base + ".json";
		for (int n = 2; taken.contains(file); n++)
		{
			file = base + "-" + n + ".json";
		}
		return file;
	}
}
