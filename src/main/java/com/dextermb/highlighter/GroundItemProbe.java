package com.dextermb.highlighter;

import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.ItemComposition;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.WorldView;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.events.ItemQuantityChanged;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.events.WorldViewUnloaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.game.ItemManager;

@Slf4j
class GroundItemProbe
{
	private final Client client;
	private final ItemManager itemManager;

	@Inject
	GroundItemProbe(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned event)
	{
		if (log.isDebugEnabled())
		{
			log.debug("spawned {}", describe(event.getTile(), event.getItem()));
		}
	}

	@Subscribe
	public void onItemDespawned(ItemDespawned event)
	{
		if (log.isDebugEnabled())
		{
			log.debug("despawned {}", describe(event.getTile(), event.getItem()));
		}
	}

	@Subscribe
	public void onItemQuantityChanged(ItemQuantityChanged event)
	{
		if (log.isDebugEnabled())
		{
			log.debug("quantity {} -> {} {}", event.getOldQuantity(), event.getNewQuantity(),
				describe(event.getTile(), event.getItem()));
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		log.debug("game state {} tick={} accountType={}", event.getGameState(), client.getTickCount(),
			client.getVarbitValue(VarbitID.IRONMAN));
	}

	@Subscribe
	public void onWorldViewUnloaded(WorldViewUnloaded event)
	{
		WorldView worldView = event.getWorldView();
		log.debug("world view unloaded id={} topLevel={} tick={}", worldView.getId(), worldView.isTopLevel(),
			client.getTickCount());
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		log.debug("profile changed previousKnown={} newKnown={}", event.getPreviousProfile() != null,
			event.getNewProfile() != null);
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		int group = event.getGroupId();
		if (group == InterfaceID.BANKMAIN || group == InterfaceID.BANK_DEPOSITBOX || group == InterfaceID.SHARED_BANK)
		{
			log.debug("bank interface loaded group={} tick={}", group, client.getTickCount());
		}
	}

	private String describe(Tile tile, TileItem item)
	{
		ItemComposition composition = itemManager.getItemComposition(item.getId());
		int tick = client.getTickCount();
		return String.format(
			"item=%d '%s' noted=%b qty=%d ownership=%s private=%b visibleIn=%d despawnIn=%d"
				+ " visibleTime=%d despawnTime=%d tick=%d worldView=%d at=%s",
			item.getId(), composition.getName(), composition.getNote() != -1, item.getQuantity(),
			ownershipName(item.getOwnership()), item.isPrivate(),
			item.getVisibleTime() - tick, item.getDespawnTime() - tick,
			item.getVisibleTime(), item.getDespawnTime(), tick,
			tile.getLocalLocation().getWorldView(), tile.getWorldLocation());
	}

	private static String ownershipName(int ownership)
	{
		switch (ownership)
		{
			case TileItem.OWNERSHIP_NONE:
				return "none";
			case TileItem.OWNERSHIP_SELF:
				return "self";
			case TileItem.OWNERSHIP_OTHER:
				return "other";
			case TileItem.OWNERSHIP_GROUP:
				return "group";
			default:
				return "unknown(" + ownership + ")";
		}
	}
}
