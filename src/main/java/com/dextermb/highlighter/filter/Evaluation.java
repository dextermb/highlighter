package com.dextermb.highlighter.filter;

import java.util.List;

class Evaluation
{
	private final Filter filter;
	private final String nodeId;
	private final ItemValues item;
	private final NpcValues npc;
	private final ItemLookup lookup;

	Evaluation(Filter filter, String nodeId, ItemValues item, NpcValues npc, ItemLookup lookup)
	{
		this.filter = filter;
		this.nodeId = nodeId;
		this.item = item;
		this.npc = npc;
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

	Subject subject()
	{
		return npc == null ? Subject.ITEM : Subject.NPC;
	}

	NpcValues npc()
	{
		return npc;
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
		return filter.node(source).output(new Evaluation(filter, source, item, npc, lookup));
	}

	void error(String message)
	{
		filter.addRuntimeError("Node '" + nodeId + "' " + message);
	}

	List<String> wiredPorts()
	{
		return filter.wiredPorts(nodeId);
	}

	boolean isTrue(String port)
	{
		return Boolean.TRUE.equals(input(port));
	}
}
