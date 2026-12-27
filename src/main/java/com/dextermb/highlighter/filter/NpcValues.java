package com.dextermb.highlighter.filter;

import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class NpcValues
{
	int id;
	String name;
	int level;
	int size;
	boolean follower;
	boolean dead;
	boolean slayerTask;
}
