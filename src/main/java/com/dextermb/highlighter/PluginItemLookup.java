package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.ItemLookup;
import net.runelite.api.Client;
import net.runelite.api.ItemComposition;
import net.runelite.client.game.ItemManager;

final class PluginItemLookup implements ItemLookup
{
	private final Client client;
	private final ItemManager itemManager;

	PluginItemLookup(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
	}

	@Override
	public long gePrice(int id)
	{
		ItemComposition item = unnoted(id);
		return item == null ? 0 : itemManager.getItemPrice(item.getId());
	}

	@Override
	public int haPrice(int id)
	{
		ItemComposition item = unnoted(id);
		return item == null ? 0 : item.getHaPrice();
	}

	@Override
	public boolean tradeable(int id)
	{
		ItemComposition item = unnoted(id);
		return item != null && item.isGeTradeable();
	}

	String name(int id)
	{
		ItemComposition item = unnoted(id);
		return item == null ? null : item.getName();
	}

	private ItemComposition unnoted(int id)
	{
		if (id < 0 || id >= client.getItemCount())
		{
			return null;
		}
		ItemComposition item = itemManager.getItemComposition(id);
		return item.getNote() == -1 ? item : itemManager.getItemComposition(item.getLinkedNoteId());
	}
}
