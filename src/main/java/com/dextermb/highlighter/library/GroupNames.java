package com.dextermb.highlighter.library;

import java.util.Collection;

public final class GroupNames
{
	private static final int MAXIMUM = 40;

	private GroupNames()
	{
	}

	public static String problem(String name, Collection<String> taken)
	{
		return problem(name, taken, "group");
	}

	public static String problem(String name, Collection<String> taken, String noun)
	{
		if (name == null || name.trim().isEmpty())
		{
			return "Type a name for the " + noun + ".";
		}
		if (name.trim().length() > MAXIMUM)
		{
			return "The name can have " + MAXIMUM + " characters at most.";
		}
		for (String other : taken)
		{
			if (other.equalsIgnoreCase(name.trim()))
			{
				return "A " + noun + " with this name exists.";
			}
		}
		return null;
	}

	public static String free(String base, Collection<String> taken)
	{
		String name = base;
		for (int number = 2; problem(name, taken) != null; number++)
		{
			name = base + " " + number;
		}
		return name;
	}
}
