package com.dextermb.highlighter.filter;

import java.util.HashMap;
import java.util.Map;

public class FilterState
{
	private final Map<String, Long> counters = new HashMap<>();
	private final Map<String, Long> variables = new HashMap<>();

	Map<String, Long> counters()
	{
		return counters;
	}

	Map<String, Long> variables()
	{
		return variables;
	}

	FilterState copy()
	{
		FilterState copy = new FilterState();
		copy.counters.putAll(counters);
		copy.variables.putAll(variables);
		return copy;
	}

	void addSaved(FilterState saved)
	{
		saved.counters.forEach((id, count) -> counters.merge(id, count, Long::sum));
		saved.variables.forEach(variables::putIfAbsent);
	}

	void clear()
	{
		counters.clear();
		variables.clear();
	}

	long counter(String nodeId)
	{
		return counters.getOrDefault(nodeId, 0L);
	}

	void addToCounter(String nodeId)
	{
		counters.merge(nodeId, 1L, Long::sum);
	}

	Long variable(String nodeId)
	{
		return variables.get(nodeId);
	}

	void setVariable(String nodeId, long value)
	{
		variables.put(nodeId, value);
	}
}
