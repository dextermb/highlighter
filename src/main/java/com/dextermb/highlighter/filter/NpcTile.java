package com.dextermb.highlighter.filter;

import java.awt.Color;
import lombok.Value;

@Value
public class NpcTile
{
	NpcTileShape shape;
	Color outlineColour;
	Color fillColour;
	int width;
}
