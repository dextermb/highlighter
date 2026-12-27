package com.dextermb.highlighter.filter;

import com.dextermb.highlighter.sound.SoundVolume;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SoundEffectID;

public final class NodeCatalog
{
	public static final String ANY = Nodes.ANY;
	public static final String NO_VALUE_IS_ZERO = Nodes.NO_VALUE_IS_ZERO;

	private static final Map<String, JsonObject> DEFAULTS = new HashMap<>();
	private static final Map<String, List<String>> CHOICES = new HashMap<>();
	private static final Map<String, SettingRange> RANGES = new HashMap<>();

	static
	{
		settings("item.ownership", "mine", true, "group", true, "anyone", false);
		settings("lookup.gePrice", "item", ItemID.NATURERUNE);
		settings("lookup.haPrice", "item", ItemID.NATURERUNE);
		settings("lookup.tradeable", "item", ItemID.NATURERUNE);
		settings("number", "value", 0);
		settings("boolean", "value", true);
		settings("text", "value", "");
		settings("text.regex", "pattern", ".*");
		settings("text.regexGroup", "pattern", "\\((\\d+)\\)$", "group", 1);
		settings("text.wildcard", "pattern", "*");
		settings("text.format", "template", "{a}");
		settings("style.textColour", "colour", "#FFFF00");
		settings("style.textBackground", "colour", "#000000", "opacity", 50);
		settings("style.border", "colour", "#FFFF00", "width", 1);
		settings("style.groundMarker", "fillColour", "#FFFF00", "fillOpacity", 30, "outlineColour", "#FFFF00");
		settings("style.label", "text", "Label");
		settings("style.hideLabel", "hide", "label");
		settings("style.lootBeam", "colour", "#FFFF00");
		settings("style.despawnCountdown", "show", "seconds", "position", "end", "colour", "#FFFF00");
		RANGES.put("style.textBackground.opacity", new SettingRange(0, 100));
		RANGES.put("style.groundMarker.fillOpacity", new SettingRange(0, 100));
		RANGES.put("style.border.width", new SettingRange(1, 10));
		RANGES.put("style.sound.volume", new SettingRange(1, 100));
		RANGES.put("menu.prioritise.priority", new SettingRange(1, 100));
		RANGES.put("npc.outline.width", new SettingRange(1, 10));
		RANGES.put("npc.outline.feather", new SettingRange(0, 4));
		RANGES.put("npc.tile.fillOpacity", new SettingRange(0, 100));
		RANGES.put("npc.tile.width", new SettingRange(1, 10));
		CHOICES.put("style.hideLabel.hide", Arrays.asList("label", "labelAndBeam"));
		CHOICES.put("style.despawnCountdown.show", Arrays.asList("seconds", "ticks", "pie"));
		CHOICES.put("style.despawnCountdown.position", Arrays.asList("start", "end"));
		CHOICES.put("inventory.label.position", Arrays.asList("bottomLeft", "bottomRight", "topRight"));
		settings("style.sound", "soundId", SoundEffectID.GE_TRADE_OK, "volume", SoundVolume.DEFAULT_PERCENT);
		settings("style.notification", "message", "A highlighted item appeared");
		settings("menu.textColour", "colour", "#FFFF00");
		settings("inventory.outline", "colour", "#FFFF00");
		settings("inventory.label", "text", "Label", "colour", "#FFFF00", "position", "bottomLeft");
		settings("menu.prioritise", "priority", 1);
		settings("npc.match", "npc", NpcID.MAN);
		settings("npc.outline", "colour", "#FFFF00", "width", 2, "feather", 0);
		settings("npc.tile", "shape", "tile", "outlineColour", "#FFFF00", "fillColour", "#FFFF00", "fillOpacity", 20, "width", 2);
		CHOICES.put("npc.tile.shape", Arrays.asList("tile", "trueTile", "southWestTile", "southWestTrueTile"));
		for (String type : Nodes.noValueIsZeroTypes())
		{
			DEFAULTS.computeIfAbsent(type, key -> new JsonObject()).addProperty(NO_VALUE_IS_ZERO, false);
		}
	}

	private NodeCatalog()
	{
	}

	private static void settings(String type, Object... pairs)
	{
		JsonObject json = new JsonObject();
		for (int i = 0; i < pairs.length; i += 2)
		{
			String key = (String) pairs[i];
			Object value = pairs[i + 1];
			if (value instanceof Boolean)
			{
				json.addProperty(key, (Boolean) value);
			}
			else if (value instanceof Number)
			{
				json.addProperty(key, (Number) value);
			}
			else
			{
				json.addProperty(key, (String) value);
			}
		}
		DEFAULTS.put(type, json);
	}

	public static List<String> types()
	{
		return new ArrayList<>(Nodes.types());
	}

	public static String outputType(String type)
	{
		return Nodes.outputType(type);
	}

	public static Map<String, String> inputs(String type)
	{
		return Nodes.inputs(type);
	}

	public static String inputType(String type, String port)
	{
		return Nodes.inputType(type, port);
	}

	public static boolean grows(String type)
	{
		return Nodes.grows(type);
	}

	public static List<String> choices(String type, String key)
	{
		return CHOICES.getOrDefault(type + "." + key, Collections.emptyList());
	}

	public static SettingRange range(String type, String key)
	{
		return RANGES.get(type + "." + key);
	}

	public static JsonObject defaults(String type)
	{
		JsonObject json = DEFAULTS.get(type);
		return json == null ? new JsonObject() : json.deepCopy();
	}
}
