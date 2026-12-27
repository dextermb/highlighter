package com.dextermb.highlighter.editor;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

class PaletteFolds
{
	private final Set<String> folded = new HashSet<>();

	boolean isOpen(String group)
	{
		return !folded.contains(group);
	}

	void toggle(String group)
	{
		if (!folded.remove(group))
		{
			folded.add(group);
		}
	}

	void found(Collection<String> groups)
	{
		folded.removeAll(groups);
	}
}
