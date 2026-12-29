package com.dextermb.highlighter.library;

import java.util.List;
import lombok.Value;

@Value
public class TemplateEntry
{
	String file;
	String name;
	int version;
	String json;
	List<String> errors;
}
