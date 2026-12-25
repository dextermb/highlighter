package com.dextermb.highlighter.library;

import java.util.ArrayList;
import java.util.List;
import lombok.Value;

@Value
public class GroupRow
{
	String name;
	boolean collapsed;
	List<LibraryRow> rows;

	public static GroupRow of(LibraryGroup group)
	{
		List<LibraryRow> rows = new ArrayList<>();
		for (LibraryEntry entry : group.getEntries())
		{
			rows.add(LibraryRow.of(entry));
		}
		return new GroupRow(group.getName(), group.isCollapsed(), rows);
	}
}
