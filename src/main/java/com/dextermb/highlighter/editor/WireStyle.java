package com.dextermb.highlighter.editor;

import java.util.Set;
import lombok.Value;

@Value
class WireStyle
{
	float width;
	float opacity;

	static WireStyle of(Wire wire, Set<String> selection, Wire hover)
	{
		if (wire.equals(hover))
		{
			return new WireStyle(3, 1);
		}
		if (selection.isEmpty())
		{
			return new WireStyle(2, 1);
		}
		boolean touches = selection.contains(wire.getFromNode()) || selection.contains(wire.getToNode());
		return touches ? new WireStyle(3, 1) : new WireStyle(2, 0.35f);
	}
}
