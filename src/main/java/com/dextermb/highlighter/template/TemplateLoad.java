package com.dextermb.highlighter.template;

import java.util.List;
import lombok.Value;

@Value
public class TemplateLoad
{
	String name;
	int version;
	int nodes;
	List<String> errors;
}
