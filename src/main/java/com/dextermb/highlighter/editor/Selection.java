package com.dextermb.highlighter.editor;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

final class Selection
{
	private final Set<String> ids = new LinkedHashSet<>();

	Set<String> ids()
	{
		return Collections.unmodifiableSet(new LinkedHashSet<>(ids));
	}

	void press(String id, boolean shift)
	{
		if (shift)
		{
			if (id != null && !ids.remove(id))
			{
				ids.add(id);
			}
			return;
		}
		if (id == null || !ids.contains(id))
		{
			ids.clear();
		}
		if (id != null)
		{
			ids.add(id);
		}
	}

	Set<String> withBox(Collection<String> boxed, boolean shift)
	{
		Set<String> next = new LinkedHashSet<>();
		if (shift)
		{
			next.addAll(ids);
		}
		next.addAll(boxed);
		return next;
	}

	void replace(Collection<String> next)
	{
		ids.clear();
		ids.addAll(next);
	}
}
