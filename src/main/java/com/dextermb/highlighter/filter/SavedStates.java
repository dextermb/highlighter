package com.dextermb.highlighter.filter;

import java.util.Map;
import lombok.Value;

@Value
public class SavedStates
{
	String account;
	Map<String, FilterState> states;
}
