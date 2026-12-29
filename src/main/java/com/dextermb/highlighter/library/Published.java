package com.dextermb.highlighter.library;

import java.util.List;
import java.util.Map;
import lombok.Value;

@Value
public class Published
{
	String template;
	Map<String, String> filters;
	List<String> refused;
}
