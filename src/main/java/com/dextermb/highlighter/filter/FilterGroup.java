package com.dextermb.highlighter.filter;

import java.util.List;
import lombok.Value;

@Value
public class FilterGroup
{
	String name;
	List<Filter> filters;
}
