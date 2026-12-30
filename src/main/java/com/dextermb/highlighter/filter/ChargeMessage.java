package com.dextermb.highlighter.filter;

import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Value;

@Value
public class ChargeMessage
{
	ChargedItem item;
	int charges;

	public static ChargeMessage parse(String message, Predicate<ChargedItem> carried)
	{
		if (message == null)
		{
			return null;
		}
		for (ChargedItem item : ChargedItem.values())
		{
			for (Pattern pattern : item.messages())
			{
				Matcher matcher = pattern.matcher(message);
				if (matcher.matches() && carried.test(item))
				{
					return new ChargeMessage(item, count(pattern, matcher));
				}
			}
		}
		return null;
	}

	private static int count(Pattern pattern, Matcher matcher)
	{
		if (!pattern.pattern().contains("(?<n>"))
		{
			return 0;
		}
		String count = matcher.group("n");
		return "one".equalsIgnoreCase(count) ? 1 : Integer.parseInt(count.replace(",", ""));
	}
}
