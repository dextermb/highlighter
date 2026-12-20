package com.dextermb.highlighter.filter;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Filter
{
	private final boolean stops;
	private final Map<String, Node> nodes;
	private final Map<String, String> sources;
	private final Set<String> runtimeErrors = ConcurrentHashMap.newKeySet();

	Filter(boolean stops, Map<String, Node> nodes, Map<String, String> sources)
	{
		this.stops = stops;
		this.nodes = nodes;
		this.sources = sources;
	}

	public Set<String> getRuntimeErrors()
	{
		return Collections.unmodifiableSet(runtimeErrors);
	}

	void addRuntimeError(String error)
	{
		runtimeErrors.add(error);
	}

	boolean stops()
	{
		return stops;
	}

	Node node(String id)
	{
		return nodes.get(id);
	}

	String source(String nodeId, String port)
	{
		return sources.get(nodeId + "." + port);
	}

	boolean style(ItemValues item, Display display)
	{
		boolean matched = false;
		for (Map.Entry<String, Node> entry : nodes.entrySet())
		{
			matched |= entry.getValue().style(new Evaluation(this, entry.getKey(), item), display);
		}
		return matched;
	}
}
