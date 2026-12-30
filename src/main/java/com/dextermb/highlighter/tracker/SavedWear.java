package com.dextermb.highlighter.tracker;

import java.util.Map;
import lombok.Value;

@Value
public class SavedWear
{
	String account;
	Map<String, Integer> points;
	Map<String, Integer> charges;
}
