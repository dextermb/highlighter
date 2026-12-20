package com.dextermb.highlighter.filter;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ItemValues
{
	String name;
	int quantity;
}
