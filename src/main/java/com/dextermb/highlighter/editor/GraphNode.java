package com.dextermb.highlighter.editor;

import com.google.gson.JsonObject;
import lombok.Value;

@Value
public class GraphNode
{
	String id;
	String type;
	int x;
	int y;
	JsonObject settings;
	String instance;
}
