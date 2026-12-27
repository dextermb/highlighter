package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterGroup;
import com.dextermb.highlighter.filter.NpcValues;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public class NpcTracker<K>
{
	private final FilterEngine engine;
	private final Map<K, Tracked> npcs = new LinkedHashMap<>();
	private final Map<K, Display> styled = new LinkedHashMap<>();
	private final Set<K> hidden = new HashSet<>();
	private List<FilterGroup> groups = Collections.emptyList();

	public NpcTracker(FilterEngine engine)
	{
		this.engine = engine;
	}

	public void groupsChanged(List<FilterGroup> groups)
	{
		this.groups = groups;
		npcs.forEach(this::run);
	}

	public void spawned(K key, int worldViewId, NpcValues values)
	{
		Tracked npc = new Tracked(worldViewId, values);
		npcs.put(key, npc);
		run(key, npc);
	}

	public void changed(K key, NpcValues values)
	{
		Tracked npc = npcs.get(key);
		if (npc == null)
		{
			return;
		}
		npc.values = values;
		run(key, npc);
	}

	public void tick(Function<K, NpcValues> read)
	{
		npcs.forEach((key, npc) ->
		{
			NpcValues values = read.apply(key);
			if (values != null)
			{
				npc.values = values;
			}
			run(key, npc);
		});
	}

	public void despawned(K key)
	{
		npcs.remove(key);
		styled.remove(key);
		hidden.remove(key);
	}

	public void worldViewUnloaded(int worldViewId)
	{
		List<K> gone = new ArrayList<>();
		npcs.forEach((key, npc) ->
		{
			if (npc.worldViewId == worldViewId)
			{
				gone.add(key);
			}
		});
		gone.forEach(this::despawned);
	}

	public void clear()
	{
		npcs.clear();
		styled.clear();
		hidden.clear();
	}

	public List<NpcValues> currentValues()
	{
		List<NpcValues> values = new ArrayList<>();
		npcs.values().forEach(npc -> values.add(npc.values));
		return values;
	}

	public Map<K, Display> styled()
	{
		return Collections.unmodifiableMap(styled);
	}

	public boolean isHidden(K key)
	{
		return hidden.contains(key);
	}

	private void run(K key, Tracked npc)
	{
		Display display = engine.applyGroups(groups, npc.values);
		if (display.getNpcOutline() != null || display.getNpcTile() != null)
		{
			styled.put(key, display);
		}
		else
		{
			styled.remove(key);
		}
		if (display.isNpcHidden())
		{
			hidden.add(key);
		}
		else
		{
			hidden.remove(key);
		}
	}

	private static final class Tracked
	{
		private final int worldViewId;
		private NpcValues values;

		private Tracked(int worldViewId, NpcValues values)
		{
			this.worldViewId = worldViewId;
			this.values = values;
		}
	}
}
