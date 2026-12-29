package com.dextermb.highlighter.library;

import java.util.Map;
import java.util.Set;
import lombok.Value;

@Value
public class PublishPlan
{
	Map<String, Integer> filters;
	Set<String> skipped;
}
