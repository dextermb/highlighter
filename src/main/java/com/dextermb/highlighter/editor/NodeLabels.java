package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class NodeLabels
{
	private static final List<String> HEADINGS = Arrays.asList(
		"Place", "Item", "Item lookup", "NPC", "Constant", "Compare", "Logic", "Text", "Math", "State", "Style and menu", "Inventory",
		"NPC style");
	private static final Map<String, String> NAMES = new HashMap<>();
	private static final Map<String, String> SYMBOLS = new HashMap<>();
	private static final List<String> PLACES = Arrays.asList(
		"item.onGround", "item.inBank", "item.inInventory", "item.equipped");
	private static final List<String> NPC_STYLES = Arrays.asList("npc.outline", "npc.tile", "npc.hide");

	static
	{
		name("item.name", "Item name");
		name("item.quantity", "Quantity");
		name("item.id", "Item id");
		name("item.unnotedId", "Unnoted id");
		name("item.noted", "Noted");
		name("item.gePrice", "GE value");
		name("item.haPrice", "HA value");
		name("item.stackGeValue", "Stack GE value");
		name("item.stackHaValue", "Stack HA value");
		name("item.ticksToDespawn", "Despawn ticks");
		name("item.ownership", "Owned by");
		name("item.ownershipText", "Ownership text");
		name("item.onGround", "On ground");
		name("item.inBank", "In bank");
		name("item.inInventory", "In inventory");
		name("item.equipped", "Equipped");
		name("item.charges", "Charges");
		name("item.chargesText", "Charges text");
		name("item.canHaveCharges", "Can have charges");
		name("item.canDegrade", "Can degrade");
		name("item.tradeable", "Tradeable");
		name("lookup.gePrice", "GE value");
		name("lookup.haPrice", "HA value");
		name("lookup.tradeable", "Tradeable");
		name("number", "Number");
		name("text", "Text");
		name("boolean", "Yes / no");
		name("compare.equals", "Equals");
		name("compare.notEquals", "Not equal");
		name("compare.greater", "Greater than");
		name("compare.greaterOrEqual", "At least");
		name("compare.less", "Less than");
		name("compare.lessOrEqual", "At most");
		name("logic.and", "And");
		name("logic.or", "Or");
		name("logic.not", "Not");
		name("text.wildcard", "Wildcard match");
		name("text.regex", "Regex match");
		name("text.regexGroup", "Regex group");
		name("text.toNumber", "Text to number");
		name("text.fromNumber", "Number to text");
		name("text.contains", "Contains");
		name("text.startsWith", "Starts with");
		name("text.endsWith", "Ends with");
		name("text.equals", "Same text");
		name("text.format", "Format text");
		name("math.add", "Add");
		name("math.subtract", "Subtract");
		name("math.multiply", "Multiply");
		name("math.divide", "Divide");
		name("math.minimum", "Min");
		name("math.maximum", "Max");
		name("state.counter", "Counter");
		name("state.variable", "Variable");
		name("style.textColour", "Text colour");
		name("style.textBackground", "Background");
		name("style.border", "Border");
		name("style.groundMarker", "Ground marker");
		name("style.label", "Label");
		name("style.hideLabel", "Hide label");
		name("style.lootBeam", "Beam");
		name("style.icon", "Icon");
		name("style.despawnCountdown", "Despawn countdown");
		name("style.sound", "Sound");
		name("style.notification", "Notification");
		name("menu.deprioritise", "Move down in menu");
		name("menu.prioritise", "Move up in menu");
		name("menu.mute", "Mute menu text");
		name("menu.textColour", "Menu text colour");
		name("inventory.outline", "Inventory outline");
		name("inventory.label", "Inventory label");
		name("npc.name", "NPC name");
		name("npc.id", "NPC id");
		name("npc.level", "NPC level");
		name("npc.size", "NPC size");
		name("npc.follower", "Follower");
		name("npc.dead", "Dead");
		name("npc.slayerTask", "Slayer task");
		name("npc.match", "Match NPC");
		name("npc.outline", "NPC outline");
		name("npc.tile", "NPC tile");
		name("npc.hide", "Hide NPC");
	}

	static
	{
		SYMBOLS.put("compare.equals", "=");
		SYMBOLS.put("compare.notEquals", "!=");
		SYMBOLS.put("compare.greater", ">");
		SYMBOLS.put("compare.greaterOrEqual", ">=");
		SYMBOLS.put("compare.less", "<");
		SYMBOLS.put("compare.lessOrEqual", "<=");
	}

	private NodeLabels()
	{
	}

	private static void name(String type, String name)
	{
		NAMES.put(type, name);
	}

	static String name(String type)
	{
		return NAMES.getOrDefault(type, type);
	}

	static String heading(String type)
	{
		if (PLACES.contains(type))
		{
			return "Place";
		}
		int dot = type.indexOf('.');
		switch (dot < 0 ? "" : type.substring(0, dot))
		{
			case "":
				return "Constant";
			case "item":
				return "Item";
			case "lookup":
				return "Item lookup";
			case "compare":
				return "Compare";
			case "logic":
				return "Logic";
			case "text":
				return "Text";
			case "math":
				return "Math";
			case "state":
				return "State";
			case "inventory":
				return "Inventory";
			case "npc":
				return NPC_STYLES.contains(type) ? "NPC style" : "NPC";
			default:
				return "Style and menu";
		}
	}

	static Map<String, List<String>> palette(Collection<String> types, String query)
	{
		String wanted = query.trim().toLowerCase(Locale.ROOT);
		Map<String, List<String>> palette = new LinkedHashMap<>();
		for (String heading : HEADINGS)
		{
			List<String> found = new ArrayList<>();
			for (String type : types)
			{
				if (heading(type).equals(heading) && name(type).toLowerCase(Locale.ROOT).contains(wanted))
				{
					found.add(type);
				}
			}
			if (!found.isEmpty())
			{
				palette.put(heading, found);
			}
		}
		return palette;
	}

	static String port(String type, String port)
	{
		return NodeCatalog.grows(type) ? port.toUpperCase(Locale.ROOT) : port(port);
	}

	static String port(String port)
	{
		if ("left".equals(port))
		{
			return "A";
		}
		if ("right".equals(port))
		{
			return "B";
		}
		return port.isEmpty() ? port : Character.toUpperCase(port.charAt(0)) + port.substring(1);
	}

	static String output(String type)
	{
		String symbol = SYMBOLS.get(type);
		if (symbol != null)
		{
			return "A " + symbol + " B";
		}
		String heading = heading(type);
		if ("Logic".equals(heading))
		{
			return "Result";
		}
		String outputType = NodeCatalog.outputType(type);
		if ("boolean".equals(outputType) && ("Text".equals(heading) || "item.ownership".equals(type) || "npc.match".equals(type)))
		{
			return "Match";
		}
		if ("text".equals(outputType))
		{
			return "Text";
		}
		if ("number".equals(outputType))
		{
			return "Number";
		}
		return "boolean".equals(outputType) ? "Yes / no" : "";
	}

	static String found(int count, String query)
	{
		String quoted = "\u201c" + query.trim() + "\u201d";
		if (count == 0)
		{
			return "No node has " + quoted + " in the name.";
		}
		return count == 1 ? "1 node has " + quoted + " in the name." : count + " nodes have " + quoted + " in the name.";
	}

	static String typeName(String type)
	{
		if ("text".equals(type))
		{
			return "Text";
		}
		if ("number".equals(type))
		{
			return "Number";
		}
		return "boolean".equals(type) ? "Yes / no" : "Any";
	}

	static String choice(String value)
	{
		if ("start".equals(value))
		{
			return "Start of label";
		}
		if ("end".equals(value))
		{
			return "End of label";
		}
		return port(value.replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT));
	}

	static String setting(String type, String key)
	{
		if ("item.ownership".equals(type) && "group".equals(key))
		{
			return "My group";
		}
		if ("item.ownership".equals(type) && "anyone".equals(key))
		{
			return "Anyone's";
		}
		if (NodeCatalog.NO_VALUE_IS_ZERO.equals(key))
		{
			return "No value gives 0";
		}
		String words = key.replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT);
		return port(words);
	}
}
