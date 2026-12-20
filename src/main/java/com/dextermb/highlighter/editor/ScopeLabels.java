package com.dextermb.highlighter.editor;

import java.util.LinkedHashMap;
import java.util.Map;

final class ScopeLabels
{
	private static final Map<String, String> LABELS = new LinkedHashMap<>();

	static
	{
		LABELS.put("logout", "At logout");
		LABELS.put("bank", "At the bank");
		LABELS.put("session", "When RuneLite closes");
		LABELS.put("persisted", "Never (saved)");
	}

	private ScopeLabels()
	{
	}

	static String[] labels()
	{
		return LABELS.values().toArray(new String[0]);
	}

	static String label(String value)
	{
		return LABELS.getOrDefault(value, value);
	}

	static String value(String label)
	{
		for (Map.Entry<String, String> entry : LABELS.entrySet())
		{
			if (entry.getValue().equals(label))
			{
				return entry.getKey();
			}
		}
		return label;
	}
}
