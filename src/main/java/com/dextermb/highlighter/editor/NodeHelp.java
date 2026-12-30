package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;

final class NodeHelp
{
	private static final String ZERO = "When No value gives 0 is ticked, the node gives 0 in place of no value.";

	private NodeHelp()
	{
	}

	static String summary(String type)
	{
		String help = full(type);
		if (help == null)
		{
			return null;
		}
		int end = help.indexOf(". ");
		return end < 0 ? help : help.substring(0, end + 1);
	}

	static String more(String type)
	{
		String help = full(type);
		int end = help == null ? -1 : help.indexOf(". ");
		return end < 0 ? null : help.substring(end + 2);
	}

	private static String full(String type)
	{
		String help = typeHelp(type);
		if (!NodeCatalog.defaults(type).has(NodeCatalog.NO_VALUE_IS_ZERO))
		{
			return help;
		}
		return help == null ? ZERO : help + " " + ZERO;
	}

	private static String typeHelp(String type)
	{
		switch (type)
		{
			case "text.wildcard":
				return "* matches any text. ? matches one character. Upper and lower case are the same. The input is usually the item name,"
					+ " so *rune* matches Nature rune and Rune scimitar.";
			case "text.regex":
				return "A Java regular expression. A slow pattern stops at the step limit.";
			case "text.regexGroup":
				return "Gives the text of one group of the pattern. Group 0 is the whole match, and 1 is the first group in ( )."
					+ " No match gives no value.";
			case "text.toNumber":
				return "Reads a whole number, such as 75 or 1,234. Any other text gives no value.";
			case "text.fromNumber":
				return "Shows the number with digit groups, for example 1,234, as Format text does. No value gives no value.";
			case "item.charges":
				return "The charges of one item, for example 4 for Amulet of glory(4) and 0 for Amulet of glory."
					+ " A Barrows piece gives its charges after you click Check on it."
					+ " A Giantsoul amulet or a Chronicle gives its charges after a game message tells them."
					+ " An item with unlimited charges, or with no known count, gives no value."
					+ " An item with unlimited charges gives no value also when No value gives 0 is ticked.";
			case "item.canHaveCharges":
				return "Yes for an item that has charges, even 0 or unlimited charges, for example Amulet of glory and Prayer potion(3)."
					+ " A Barrows piece, a Giantsoul amulet, and a Chronicle give yes also before you click Check on it.";
			case "item.canDegrade":
				return "Yes for an item that degrades, for example each form of a Barrows piece, from repaired to broken."
					+ " When Track Barrows wear is off in the settings, a Barrows piece gives no.";
			case "item.chargesText":
				return "Gives Infinity for an item with unlimited charges, or the charges as text, for example 2,500."
					+ " Wire it into the Text input of a label.";
			case "item.gePrice":
			case "item.stackGeValue":
				return "An item with no Grand Exchange price gives no value, so no compare matches it.";
			case "item.tradeable":
			case "lookup.tradeable":
				return "Yes for an item that you can sell on the Grand Exchange. A noted item gives the answer for the item itself.";
			case "lookup.gePrice":
				return "The Grand Exchange price of the chosen item, for example Nature rune for the profit of High Alchemy."
					+ " An item with no price gives no value. A noted item gives the price of the item itself.";
			case "lookup.haPrice":
				return "The High Alchemy price of the chosen item. A noted item gives the price of the item itself.";
			case "text.format":
				return "Write {a}, {b}, {c} or {d} in the template. Each one shows the value on that input."
					+ " A number shows with digit groups, for example 1,234.";
			case "item.ownership":
				return "Yes when one of the ticked owners owns the stack. Anyone's also matches a stack with no owner.";
			case "item.ownershipText":
				return "Gives Mine, My group, Other player or No owner. Wire it into Format text to show it in a label.";
			case "style.sound":
				return "Search by name, or type an ID. The sound plays also when game sounds are muted."
					+ " The volume applies only when game sounds are muted. When they are on, the game volume applies.";
			case "style.despawnCountdown":
				return "A stack with no timer shows no countdown.";
			case "style.label":
			case "style.notification":
				return "A text wired into the input Text, for example from Format text, replaces the fixed text.";
			default:
				return null;
		}
	}
}
