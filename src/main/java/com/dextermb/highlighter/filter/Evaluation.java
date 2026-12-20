package com.dextermb.highlighter.filter;

class Evaluation
{
	private final Filter filter;
	private final String nodeId;
	private final ItemValues item;

	Evaluation(Filter filter, String nodeId, ItemValues item)
	{
		this.filter = filter;
		this.nodeId = nodeId;
		this.item = item;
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

	Object input(String port)
	{
		String source = filter.source(nodeId, port);
		if (source == null)
		{
			return null;
		}
		return filter.node(source).output(new Evaluation(filter, source, item));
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
