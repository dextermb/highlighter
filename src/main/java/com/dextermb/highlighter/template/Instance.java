package com.dextermb.highlighter.template;

import java.util.List;
import lombok.Value;

@Value
public class Instance
{
	String id;
	String template;
	int version;
	List<String> nodes;
}
