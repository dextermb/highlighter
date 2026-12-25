package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.Place;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetUtil;

final class Places
{
	private Places()
	{
	}

	static Place of(int componentId)
	{
		switch (WidgetUtil.componentToInterface(componentId))
		{
			case InterfaceID.BANKMAIN:
			case InterfaceID.SHARED_BANK:
				return Place.BANK;
			case InterfaceID.WORNITEMS:
				return Place.EQUIPMENT;
			default:
				return Place.INVENTORY;
		}
	}
}
