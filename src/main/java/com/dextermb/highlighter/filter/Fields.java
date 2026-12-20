package com.dextermb.highlighter.filter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

final class Fields
{
	private Fields()
	{
	}

	static String text(JsonObject json, String field)
	{
		JsonElement value = present(json, field);
		if (!value.isJsonPrimitive())
		{
			throw new BadField("has a '" + field + "' that is not text: " + value);
		}
		return value.getAsString();
	}

	static long number(JsonObject json, String field)
	{
		JsonElement value = present(json, field);
		try
		{
			if (value.isJsonPrimitive())
			{
				return value.getAsLong();
			}
		}
		catch (NumberFormatException e)
		{
		}
		throw new BadField("has a '" + field + "' that is not a number: " + value);
	}

	static int range(JsonObject json, String field, int min, int max)
	{
		long value = number(json, field);
		if (value < min || value > max)
		{
			throw new BadField("has a '" + field + "' that is not from " + min + " to " + max + ": " + value);
		}
		return (int) value;
	}

	static boolean bool(JsonObject json, String field)
	{
		JsonElement value = present(json, field);
		if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean())
		{
			throw new BadField("has a '" + field + "' that is not true or false: " + value);
		}
		return value.getAsBoolean();
	}

	static Pattern pattern(JsonObject json, String field)
	{
		String value = text(json, field);
		try
		{
			return Pattern.compile(value, Pattern.CASE_INSENSITIVE);
		}
		catch (PatternSyntaxException e)
		{
			throw new BadField("has a '" + field + "' that is not a regular expression: " + e.getDescription());
		}
	}

	static Color colour(JsonObject json, String field)
	{
		String value = text(json, field);
		try
		{
			return Color.decode(value);
		}
		catch (NumberFormatException e)
		{
			throw new BadField("has a '" + field + "' that is not a colour: '" + value + "'");
		}
	}

	private static JsonElement present(JsonObject json, String field)
	{
		JsonElement value = json.get(field);
		if (value == null || value.isJsonNull())
		{
			throw new BadField("has no '" + field + "'");
		}
		return value;
	}
}
