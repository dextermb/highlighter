package com.dextermb.highlighter.filter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Value;

@Value
public class BarrowsCheck
{
	private static final Pattern MESSAGE = Pattern.compile("^.+: (\\d{1,3})% remaining until the next degradation\\.$");
	private static final Pattern TIER = Pattern.compile(" \\d+$");

	BarrowsPiece piece;
	int points;

	public static BarrowsCheck parse(String target, String message)
	{
		if (target == null || message == null)
		{
			return null;
		}
		Matcher matcher = MESSAGE.matcher(message);
		if (!matcher.matches())
		{
			return null;
		}
		int percent = Integer.parseInt(matcher.group(1));
		BarrowsPiece piece = BarrowsPiece.named(TIER.matcher(target.trim()).replaceFirst(""));
		if (piece == null || percent > 100)
		{
			return null;
		}
		return new BarrowsCheck(piece, percent * Wear.QUARTER / 100);
	}
}
