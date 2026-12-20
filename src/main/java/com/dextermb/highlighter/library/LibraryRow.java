package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.Filter;
import java.util.List;
import lombok.Value;

@Value
public class LibraryRow
{
	String file;
	String title;
	boolean enabled;
	String flow;
	String error;

	public static LibraryRow of(LibraryEntry entry)
	{
		Filter filter = entry.getFilter();
		String title = filter != null && filter.getName() != null ? filter.getName() : entry.getFile();
		List<String> errors = entry.getErrors();
		if (errors != null && !errors.isEmpty())
		{
			return new LibraryRow(entry.getFile(), title, entry.isEnabled(), "error", errors.get(0));
		}
		return new LibraryRow(entry.getFile(), title, entry.isEnabled(), filter.stops() ? "stop" : "pass", null);
	}
}
