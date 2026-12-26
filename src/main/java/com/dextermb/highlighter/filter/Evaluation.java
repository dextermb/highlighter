package com.dextermb.highlighter.filter;

class Evaluation
{
	private final Filter filter;
	private final String nodeId;
	private final ItemValues item;
	private final ItemLookup lookup;

	Evaluation(Filter filter, String nodeId, ItemValues item, ItemLookup lookup)
	{
		this.filter = filter;
		this.nodeId = nodeId;
		this.item = item;
		this.lookup = lookup;
	}

	FilterState state()
	{
		return filter.getState();
	}

	String nodeId()
	{
		return nodeId;
	}

	ItemValues item()
	{
		return item;
	}

	ItemLookup lookup()
	{
		return lookup;
	}

	Object input(String port)
	{
		String source = filter.source(nodeId, port);
		if (source == null)
		{
			return null;
		}
		return filter.node(source).output(new Evaluation(filter, source, item, lookup));
	}

	void error(String message)
	{
		filter.addRuntimeError("Node '" + nodeId + "' " + message);
	}

	boolean isTrue(String port)
	{
		return Boolean.TRUE.equals(input(port));
	}
}
