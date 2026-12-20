package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.Filter;
import java.util.List;
import lombok.Value;

@Value
public class LibraryEntry
{
	String file;
	boolean enabled;
	Filter filter;
	List<String> errors;
}
