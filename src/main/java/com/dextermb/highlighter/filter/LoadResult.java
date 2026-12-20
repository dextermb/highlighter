package com.dextermb.highlighter.filter;

import java.util.List;
import lombok.Value;

@Value
public class LoadResult
{
	Filter filter;
	List<String> errors;
}
