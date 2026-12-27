package com.dextermb.highlighter.editor;

import java.util.List;
import java.util.Set;

final class NodeNavigation
{
	private NodeNavigation()
	{
	}

	static String next(List<String> ids, Set<String> selection, boolean forward)
	{
		if (ids.isEmpty())
		{
			return null;
		}
		if (selection.isEmpty())
		{
			return forward ? ids.get(0) : ids.get(ids.size() - 1);
		}
		int first = -1;
		int last = -1;
		for (int i = 0; i < ids.size(); i++)
		{
			if (selection.contains(ids.get(i)))
			{
				first = first < 0 ? i : first;
				last = i;
			}
		}
		if (first < 0)
		{
			return forward ? ids.get(0) : ids.get(ids.size() - 1);
		}
		int index = forward ? last + 1 : first - 1;
		return index >= 0 && index < ids.size() ? ids.get(index) : null;
	}
}
