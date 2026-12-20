package com.dextermb.highlighter.filter;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ItemValues
{
	int id;
	String name;
	int quantity;
	int unnotedId;
	boolean noted;
	int gePrice;
	int haPrice;
	Ownership ownership;
}
