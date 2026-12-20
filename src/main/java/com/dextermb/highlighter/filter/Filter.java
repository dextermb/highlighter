package com.dextermb.highlighter.filter;

import java.util.Map;

public class Filter
{
	private final boolean stops;
	private final Map<String, Node> nodes;
	private final Map<String, String> sources;

	Filter(boolean stops, Map<String, Node> nodes, Map<String, String> sources)
	{
		this.stops = stops;
		this.nodes = nodes;
		this.sources = sources;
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
