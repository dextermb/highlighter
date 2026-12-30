package com.dextermb.highlighter.filter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Filter
{
	private final String name;
	private final boolean stops;
	private final StateScope stateScope;
	private final Map<String, Node> nodes;
	private final Map<String, String> sources;
	private final boolean readsOwnership;
	private final Map<String, List<String>> wiredPorts = new HashMap<>();
	private final Set<String> runtimeErrors = ConcurrentHashMap.newKeySet();
	private FilterState state = new FilterState();

	Filter(String name, boolean stops, StateScope stateScope, Map<String, Node> nodes, Map<String, String> sources,
		boolean readsOwnership)
	{
		this.name = name;
		this.readsOwnership = readsOwnership;
		this.stops = stops;
		this.stateScope = stateScope;
		this.nodes = nodes;
		this.sources = sources;
		sources.keySet().forEach(target ->
		{
			int dot = target.indexOf('.');
			wiredPorts.computeIfAbsent(target.substring(0, dot), id -> new ArrayList<>()).add(target.substring(dot + 1));
		});
	}

	public Set<String> getRuntimeErrors()
	{
		return Collections.unmodifiableSet(runtimeErrors);
	}

	void addRuntimeError(String error)
	{
		runtimeErrors.add(error);
	}

	public boolean readsOwnership()
	{
		return readsOwnership;
	}

	public StateScope getStateScope()
	{
		return stateScope;
	}

	public String getName()
	{
		return name;
	}

	public FilterState getState()
	{
		return state;
	}

	public void setState(FilterState state)
	{
		this.state = state;
	}

	void appeared(ItemValues item, ItemLookup lookup)
	{
		List<Runnable> changes = new ArrayList<>();
		for (Map.Entry<String, Node> entry : nodes.entrySet())
		{
			Runnable change = entry.getValue().appeared(new Evaluation(this, entry.getKey(), item, null, lookup));
			if (change != null)
			{
				changes.add(change);
			}
		}
		changes.forEach(Runnable::run);
	}

	public Set<Integer> lookupIds()
	{
		Set<Integer> ids = new HashSet<>();
		for (Node node : nodes.values())
		{
			Integer id = node.lookupId();
			if (id != null)
			{
				ids.add(id);
			}
		}
		return ids;
	}

	public boolean stops()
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

	List<String> wiredPorts(String nodeId)
	{
		return wiredPorts.getOrDefault(nodeId, Collections.emptyList());
	}

	boolean style(ItemValues item, Display display, ItemLookup lookup)
	{
		return style(item, null, display, lookup);
	}

	boolean style(NpcValues npc, Display display, ItemLookup lookup)
	{
		return style(null, npc, display, lookup);
	}

	private boolean style(ItemValues item, NpcValues npc, Display display, ItemLookup lookup)
	{
		boolean matched = false;
		for (Map.Entry<String, Node> entry : nodes.entrySet())
		{
			matched |= entry.getValue().style(new Evaluation(this, entry.getKey(), item, npc, lookup), display);
		}
		return matched;
	}
}
