package com.dextermb.highlighter.editor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class TabStrip
{
	static final String FILTER = "filter";
	static final String TEMPLATES = "templates";

	private final List<String> tabs = new ArrayList<>(Arrays.asList(FILTER, TEMPLATES));
	private String active = FILTER;

	List<String> tabs()
	{
		return new ArrayList<>(tabs);
	}

	String active()
	{
		return active;
	}

	void open(String templateFile)
	{
		if (!tabs.contains(templateFile))
		{
			tabs.add(templateFile);
		}
		active = templateFile;
	}

	boolean has(String templateFile)
	{
		return !fixed(templateFile) && tabs.contains(templateFile);
	}

	void select(String tab)
	{
		if (tabs.contains(tab))
		{
			active = tab;
		}
	}

	boolean close(String tab)
	{
		int index = tabs.indexOf(tab);
		if (index < 0 || fixed(tab))
		{
			return false;
		}
		tabs.remove(index);
		if (tab.equals(active))
		{
			active = tabs.get(index - 1);
		}
		return true;
	}

	void next()
	{
		step(1);
	}

	void previous()
	{
		step(-1);
	}

	private void step(int places)
	{
		int size = tabs.size();
		active = tabs.get(((tabs.indexOf(active) + places) % size + size) % size);
	}

	private static boolean fixed(String tab)
	{
		return FILTER.equals(tab) || TEMPLATES.equals(tab);
	}
}
