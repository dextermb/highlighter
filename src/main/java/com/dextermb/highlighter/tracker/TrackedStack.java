package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.ItemValues;
import lombok.Getter;

@Getter
public class TrackedStack<K, L>
{
	private final K key;
	private final int worldViewId;
	private final L location;
	private final int despawnTick;
	private ItemValues values;
	private Display display = new Display();

	TrackedStack(K key, int worldViewId, L location, int despawnTick, ItemValues values)
	{
		this.key = key;
		this.worldViewId = worldViewId;
		this.location = location;
		this.despawnTick = despawnTick;
		this.values = values;
	}

	void setValues(ItemValues values)
	{
		this.values = values;
	}

	void setDisplay(Display display)
	{
		this.display = display;
	}
}
