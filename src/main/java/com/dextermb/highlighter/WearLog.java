package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.ChargedItem;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Hitsplat;
import net.runelite.api.Item;
import net.runelite.api.NPC;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.util.Text;

@Slf4j
class WearLog
{
	private static final Map<Integer, String> CHARGE_VARBITS = new LinkedHashMap<>();

	static
	{
		CHARGE_VARBITS.put(VarbitID.CHARGES_ARCLIGHT_SYNAPSE_PROGRESS, "CHARGES_ARCLIGHT_SYNAPSE_PROGRESS");
		CHARGE_VARBITS.put(VarbitID.CHARGES_BOW_OF_FAERDHINEN_CORRUPTION, "CHARGES_BOW_OF_FAERDHINEN_CORRUPTION");
		CHARGE_VARBITS.put(VarbitID.CHARGES_BLADE_OF_SAELDOR_CORRUPTION, "CHARGES_BLADE_OF_SAELDOR_CORRUPTION");
		CHARGE_VARBITS.put(VarbitID.CHARGES_DIZANAS_QUIVER_BLESSING, "CHARGES_DIZANAS_QUIVER_BLESSING");
		CHARGE_VARBITS.put(VarbitID.CHARGES_TRIDENT_OF_THE_SEAS_QUANTITY, "CHARGES_TRIDENT_OF_THE_SEAS_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_DIZANAS_QUIVER_QUANTITY, "CHARGES_DIZANAS_QUIVER_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_SERPENTINE_HELM_QUANTITY, "CHARGES_SERPENTINE_HELM_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_TOXIC_STAFF_OF_THE_DEAD_QUANTITY, "CHARGES_TOXIC_STAFF_OF_THE_DEAD_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_BOW_OF_FAERDHINEN_QUANTITY, "CHARGES_BOW_OF_FAERDHINEN_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_BLADE_OF_SAELDOR_QUANTITY, "CHARGES_BLADE_OF_SAELDOR_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_ARCLIGHT_QUANTITY, "CHARGES_ARCLIGHT_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_WILDERNESS_WEAPON_QUANTITY, "CHARGES_WILDERNESS_WEAPON_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_BONECRUSHER_QUANTITY, "CHARGES_BONECRUSHER_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_ASH_SANCTIFIER_QUANTITY, "CHARGES_ASH_SANCTIFIER_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_CIRCLET_OF_WATER_QUANTITY, "CHARGES_CIRCLET_OF_WATER_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_BRYOPHYTAS_STAFF_QUANTITY, "CHARGES_BRYOPHYTAS_STAFF_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_CRYSTAL_ARMOUR_QUANTITY, "CHARGES_CRYSTAL_ARMOUR_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_SANGUINESTI_STAFF_QUANTITY, "CHARGES_SANGUINESTI_STAFF_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_RING_OF_SUFFERING_QUANTITY, "CHARGES_RING_OF_SUFFERING_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_XERICS_TALISMAN_QUANTITY, "CHARGES_XERICS_TALISMAN_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_VENATOR_BOW_QUANTITY, "CHARGES_VENATOR_BOW_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_TOXIC_BLOWPIPE_QUANTITY, "CHARGES_TOXIC_BLOWPIPE_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_CRYSTAL_TOOLS_QUANTITY, "CHARGES_CRYSTAL_TOOLS_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_BLOOD_FURY_QUANTITY, "CHARGES_BLOOD_FURY_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_TOME_OF_WATER_QUANTITY, "CHARGES_TOME_OF_WATER_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_TOME_OF_FIRE_QUANTITY, "CHARGES_TOME_OF_FIRE_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_RING_OF_SHADOWS_QUANTITY, "CHARGES_RING_OF_SHADOWS_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_WARPED_SCEPTRE_QUANTITY, "CHARGES_WARPED_SCEPTRE_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_TUMEKENS_SHADOW_QUANTITY, "CHARGES_TUMEKENS_SHADOW_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_ECHO_BOOTS_QUANTITY, "CHARGES_ECHO_BOOTS_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_SOUL_BEARER_QUANTITY, "CHARGES_SOUL_BEARER_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_TONALZTICS_OF_RALOS_QUANTITY, "CHARGES_TONALZTICS_OF_RALOS_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_BRACELET_OF_ETHEREUM_QUANTITY, "CHARGES_BRACELET_OF_ETHEREUM_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_CELESTIAL_RING_QUANTITY, "CHARGES_CELESTIAL_RING_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_TRIDENT_OF_THE_SEAS_E_QUANTITY, "CHARGES_TRIDENT_OF_THE_SEAS_E_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_TOME_OF_EARTH_QUANTITY, "CHARGES_TOME_OF_EARTH_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_CRYSTAL_WEAK_QUANTITY, "CHARGES_CRYSTAL_WEAK_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_ALCHEMISTS_AMULET_QUANTITY, "CHARGES_ALCHEMISTS_AMULET_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_GIANTSOUL_AMULET_QUANTITY, "CHARGES_GIANTSOUL_AMULET_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_PENDANT_OF_ATES_QUANTITY, "CHARGES_PENDANT_OF_ATES_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_ARCHIVISTS_FOLIO_QUANTITY, "CHARGES_ARCHIVISTS_FOLIO_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_OBLIGATOR_QUANTITY, "CHARGES_OBLIGATOR_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_ZORYAS_TOME_QUANTITY, "CHARGES_ZORYAS_TOME_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_EYE_OF_AYAK_QUANTITY, "CHARGES_EYE_OF_AYAK_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_SAILORS_AMULET_QUANTITY, "CHARGES_SAILORS_AMULET_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_HORN_OF_PLENTY_QUANTITY, "CHARGES_HORN_OF_PLENTY_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.CHARGES_COWBELL_AMULET_QUANTITY, "CHARGES_COWBELL_AMULET_QUANTITY");
		CHARGE_VARBITS.put(VarbitID.ENAKH_CAMULET_CHARGE, "ENAKH_CAMULET_CHARGE");
		CHARGE_VARBITS.put(VarbitID.RING_OF_THE_ELEMENTS_CHARGES, "RING_OF_THE_ELEMENTS_CHARGES");
	}

	private final Client client;
	private final ItemManager itemManager;
	private boolean dumpVarbits = true;
	private boolean dialogOpened;
	private int[] worn;

	@Inject
	WearLog(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			dumpVarbits = true;
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		int tick = client.getTickCount();
		if (dumpVarbits && log.isDebugEnabled())
		{
			dumpVarbits = false;
			CHARGE_VARBITS.forEach((id, name) ->
			{
				int value = client.getVarbitValue(id);
				if (value != 0)
				{
					log.debug("varbit {} = {} tick={}", name, value, tick);
				}
			});
		}
		dumpVarbits = false;
		if (dialogOpened && log.isDebugEnabled())
		{
			for (int component : new int[]{InterfaceID.Objectbox.TEXT, InterfaceID.ObjectboxDouble.TEXT,
				InterfaceID.Messagebox.TEXT})
			{
				Widget widget = client.getWidget(component);
				if (widget != null && !widget.isHidden())
				{
					log.debug("dialog text={} tick={}", widget.getText(), tick);
				}
			}
		}
		dialogOpened = false;
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		int group = event.getGroupId();
		dialogOpened |= group == InterfaceID.OBJECTBOX || group == InterfaceID.OBJECTBOX_DOUBLE
			|| group == InterfaceID.MESSAGEBOX;
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		String name = CHARGE_VARBITS.get(event.getVarbitId());
		if (name != null && log.isDebugEnabled())
		{
			log.debug("varbit {} -> {} tick={}", name, event.getValue(), client.getTickCount());
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		ChatMessageType type = event.getType();
		if (log.isDebugEnabled() && (type == ChatMessageType.GAMEMESSAGE || type == ChatMessageType.SPAM || type == ChatMessageType.MESBOX))
		{
			log.debug("chat type={} tick={} message={}", type, client.getTickCount(), event.getMessage());
		}
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		String option = Text.removeTags(event.getMenuOption());
		if (log.isDebugEnabled() && (option.contains("Check")
			|| ChargedItem.teleportedBy(Text.removeTags(event.getMenuTarget()), option) != null))
		{
			log.debug("clicked {} itemId={} target={} tick={}", option, event.getItemId(),
				Text.removeTags(event.getMenuTarget()), client.getTickCount());
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		Hitsplat hitsplat = event.getHitsplat();
		Actor actor = event.getActor();
		boolean onMe = actor == client.getLocalPlayer();
		if (!log.isDebugEnabled() || !hitsplat.isMine() && !onMe)
		{
			return;
		}
		String target = onMe ? "me" : actor instanceof NPC ? "npc " + ((NPC) actor).getId() : "other player";
		log.debug("hitsplat mine={} target={} type={} amount={} tick={}", hitsplat.isMine(), target,
			hitsplat.getHitsplatType(), hitsplat.getAmount(), client.getTickCount());
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() != InventoryID.WORN || !log.isDebugEnabled())
		{
			return;
		}
		int[] next = Arrays.stream(event.getItemContainer().getItems()).mapToInt(Item::getId).toArray();
		if (worn == null)
		{
			log.debug("worn {} tick={}", describe(next), client.getTickCount());
		}
		else
		{
			for (int slot = 0; slot < Math.max(worn.length, next.length); slot++)
			{
				int before = slot < worn.length ? worn[slot] : -1;
				int after = slot < next.length ? next[slot] : -1;
				if (before != after)
				{
					log.debug("worn slot {} {} -> {} tick={}", slot, name(before), name(after), client.getTickCount());
				}
			}
		}
		worn = next;
	}

	private String describe(int[] ids)
	{
		if (ids == null)
		{
			return "unknown";
		}
		StringBuilder text = new StringBuilder();
		for (int id : ids)
		{
			if (id > 0)
			{
				text.append(text.length() == 0 ? "" : ", ").append(name(id));
			}
		}
		return text.toString();
	}

	private String name(int id)
	{
		return id <= 0 ? "empty" : id + " " + itemManager.getItemComposition(id).getName();
	}
}
