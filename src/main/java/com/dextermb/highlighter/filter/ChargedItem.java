package com.dextermb.highlighter.filter;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.ItemID;

public enum ChargedItem
{
	GIANTSOUL_AMULET(ItemID.GIANTSOUL_AMULET_CHARGED, AnimationID.HUMAN_TELEPORT_GIANTSOUL_AMULET_01,
		"Your Giantsoul amulet has (?<n>[\\d,]+) charges? left powering it\\.",
		"You add [\\d,]+ charges? to your Giantsoul amulet, giving it a total of (?<n>[\\d,]+) charges?\\.",
		"You have no remaining charges in your Giantsoul amulet\\."),
	CHRONICLE(ItemID.CHRONICLE, -1,
		"Your book has (?<n>[\\d,]+) charges left\\.",
		"You have (?<n>[\\d,]+|one) charges? left in your book\\.",
		"You add (?:a single charge|[\\d,]+ charges) to your book\\. It now has (?<n>[\\d,]+|one) charges?\\.",
		"Your book is fully charged! It has (?<n>[\\d,]+) charges already\\.",
		"Your book has run out of charges\\.",
		"Your book does not have any charges\\..*");

	private final int id;
	private final int useAnimation;
	private final List<Pattern> messages;

	ChargedItem(int id, int useAnimation, String... messages)
	{
		this.id = id;
		this.useAnimation = useAnimation;
		this.messages = Arrays.stream(messages)
			.map(message -> Pattern.compile(message, Pattern.CASE_INSENSITIVE))
			.collect(Collectors.toList());
	}

	public static ChargedItem of(int id)
	{
		for (ChargedItem item : values())
		{
			if (item.id == id)
			{
				return item;
			}
		}
		return null;
	}

	public static ChargedItem usedBy(int animation)
	{
		for (ChargedItem item : values())
		{
			if (animation != -1 && item.useAnimation == animation)
			{
				return item;
			}
		}
		return null;
	}

	public int getId()
	{
		return id;
	}

	List<Pattern> messages()
	{
		return messages;
	}
}
