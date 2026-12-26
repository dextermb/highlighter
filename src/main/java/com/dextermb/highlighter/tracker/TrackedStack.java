package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.sound.SoundVolume;
import lombok.AccessLevel;
import lombok.Getter;

@Getter
public class TrackedStack<K, L>
{
	private final K key;
	private final int worldViewId;
	private final L location;
	private final int despawnTick;
	private final int firstTick;
	private ItemValues values;
	private Display display = new Display();
	@Getter(AccessLevel.NONE)
	private boolean sounded;
	@Getter(AccessLevel.NONE)
	private boolean notified;

	TrackedStack(K key, int worldViewId, L location, int despawnTick, int firstTick, ItemValues values)
	{
		this.key = key;
		this.worldViewId = worldViewId;
		this.location = location;
		this.despawnTick = despawnTick;
		this.firstTick = firstTick;
		this.values = values;
	}

	void setValues(ItemValues values)
	{
		this.values = values;
	}

	void setDisplay(Display display, Alerts alerts)
	{
		this.display = display;
		if (display.getSound() != null && !sounded)
		{
			sounded = true;
			alerts.sound(display.getSound().getId(), SoundVolume.toClient(display.getSound().getPercent()));
		}
		if (display.getNotification() != null && !notified)
		{
			notified = true;
			alerts.notify(display.getNotification());
		}
	}
}
