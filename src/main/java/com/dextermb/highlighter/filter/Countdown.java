package com.dextermb.highlighter.filter;

import java.awt.Color;
import lombok.Value;

@Value
public class Countdown
{
	CountdownShow show;
	CountdownPosition position;
	Color colour;
}
