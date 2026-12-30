package com.dextermb.highlighter.filter;

import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Value;

@Value
public class ChargeMessage
{
	private static final Pattern LINE_BREAK = Pattern.compile("<br>", Pattern.CASE_INSENSITIVE);
	private static final Pattern TAG = Pattern.compile("<[^>]*>");

	ChargedItem item;
	int charges;

	public static ChargeMessage parse(String message, Predicate<ChargedItem> carried)
	{
		if (message == null)
		{
			return null;
		}
		String text = TAG.matcher(LINE_BREAK.matcher(message).replaceAll(" ")).replaceAll("").replaceAll("\\s+", " ").trim();
		ChargeMessage found = null;
		for (ChargedItem item : ChargedItem.values())
		{
			for (ChargedItem.Rule rule : item.rules())
			{
				Matcher matcher = rule.pattern.matcher(text);
				if (matcher.matches() && carried.test(item))
				{
					if (found != null)
					{
						return null;
					}
					found = new ChargeMessage(item, rule.fixed != null ? rule.fixed : count(matcher.group("n")));
					break;
				}
			}
		}
		return found;
	}

	private static int count(String count)
	{
		return "one".equalsIgnoreCase(count) ? 1 : Integer.parseInt(count.replace(",", ""));
	}
}
