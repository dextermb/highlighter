package com.dextermb.highlighter.library;

import java.util.List;
import lombok.Value;

@Value
public class LibraryGroup
{
	String name;
	boolean collapsed;
	List<LibraryEntry> entries;
}
