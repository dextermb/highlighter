package com.dextermb.highlighter.filter;

import java.awt.Color;
import lombok.Value;

@Value
public class InventoryLabel
{
	String text;
	Color colour;
	LabelPosition position;
}
