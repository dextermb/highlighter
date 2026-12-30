package com.dextermb.highlighter.filter;

import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Charges
{
	private static final Pattern AT_END = Pattern.compile("\\((\\d+)\\)$");

	private Charges()
	{
	}

	public static Integer of(int id, String name)
	{
		Integer known = KnownCharges.COUNTS.get(id);
		if (known != null)
		{
			return known;
		}
		Integer wiki = WikiCharges.COUNTS.get(id);
		return wiki != null ? wiki : of(name);
	}

	public static boolean unlimited(int id)
	{
		return KnownCharges.UNLIMITED.contains(id);
	}

	public static boolean canHave(int id, String name, boolean wearTracked, Predicate<ChargedItem> tracked)
	{
		return of(id, name) != null || unlimited(id) || canDegrade(id, wearTracked)
			|| ChargedItem.of(id) != null && tracked.test(ChargedItem.of(id));
	}

	public static boolean canDegrade(int id, boolean wearTracked)
	{
		return wearTracked && BarrowsPiece.of(id) != null;
	}

	private static Integer of(String name)
	{
		if (name == null)
		{
			return null;
		}
		Matcher matcher = AT_END.matcher(name);
		if (!matcher.find())
		{
			return null;
		}
		try
		{
			return Integer.valueOf(matcher.group(1));
		}
		catch (NumberFormatException e)
		{
			return null;
		}
	}
}
