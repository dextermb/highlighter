package com.dextermb.highlighter.library;

import java.util.List;
import lombok.Value;

@Value
class OrderGroup
{
	String name;
	boolean collapsed;
	List<OrderEntry> filters;
}
