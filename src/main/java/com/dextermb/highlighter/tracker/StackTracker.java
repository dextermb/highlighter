package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.Filter;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterGroup;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.OwnershipRule;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StackTracker<K, L>
{
	private final FilterEngine engine;
	private final Map<K, TrackedStack<K, L>> stacks = new LinkedHashMap<>();
	private List<FilterGroup> groups = Collections.emptyList();
	private List<Filter> filters = Collections.emptyList();
	private int tick;
	private Alerts alerts = new Alerts()
	{
		@Override
		public void sound(int soundId, int volume)
		{
		}

		@Override
		public void notify(String message)
		{
		}
	};

	public StackTracker(FilterEngine engine)
	{
		this.engine = engine;
	}

	public void setAlerts(Alerts alerts)
	{
		this.alerts = alerts;
	}

	public void setOwnershipRule(OwnershipRule rule)
	{
		engine.setOwnershipRule(rule);
		runAll();
	}

	public void filtersChanged(List<Filter> filters)
	{
		groupsChanged(Collections.singletonList(new FilterGroup("", filters)));
	}

	public void groupsChanged(List<FilterGroup> groups)
	{
		this.groups = groups;
		List<Filter> all = new ArrayList<>();
		for (FilterGroup group : groups)
		{
			all.addAll(group.getFilters());
		}
		filters = all;
		runAll();
	}

	public void spawned(K key, int worldViewId, L location, ItemValues values, int despawnTick, int tick)
	{
		this.tick = tick;
		TrackedStack<K, L> stack = new TrackedStack<>(key, worldViewId, location, despawnTick, tick, values);
		stacks.put(key, stack);
		engine.appeared(filters, now(stack));
		runAll();
	}

	public void quantityChanged(K key, int quantity)
	{
		TrackedStack<K, L> stack = stacks.get(key);
		if (stack == null)
		{
			return;
		}
		stack.setValues(stack.getValues().toBuilder().quantity(quantity).build());
		run(stack);
	}

	public void despawned(K key)
	{
		stacks.remove(key);
	}

	public void worldViewUnloaded(int worldViewId)
	{
		stacks.values().removeIf(stack -> stack.getWorldViewId() == worldViewId);
	}

	public void tick(int tick)
	{
		this.tick = tick;
		runAll();
	}

	private void runAll()
	{
		for (TrackedStack<K, L> stack : stacks.values())
		{
			run(stack);
		}
	}

	private void run(TrackedStack<K, L> stack)
	{
		stack.setDisplay(engine.applyGroups(groups, now(stack)), alerts);
	}

	private ItemValues now(TrackedStack<K, L> stack)
	{
		return stack.getValues().toBuilder().ticksToDespawn(ticksLeft(stack)).build();
	}

	public Integer ticksLeft(TrackedStack<K, L> stack)
	{
		return stack.getDespawnTick() == Despawn.NO_TIMER ? null : Math.max(0, stack.getDespawnTick() - tick);
	}

	public List<ItemValues> currentValues()
	{
		List<ItemValues> values = new java.util.ArrayList<>();
		for (TrackedStack<K, L> stack : stacks.values())
		{
			values.add(now(stack));
		}
		return values;
	}

	public Collection<TrackedStack<K, L>> stacks()
	{
		return Collections.unmodifiableCollection(stacks.values());
	}
}
