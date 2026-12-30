package com.dextermb.highlighter.filter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;

public enum ChargedItem
{
	GIANTSOUL_AMULET(new Spec(ItemID.GIANTSOUL_AMULET_CHARGED).tested()
		.animation(AnimationID.HUMAN_TELEPORT_GIANTSOUL_AMULET_01)
		.count("Your Giantsoul amulet has (?<n>[\\d,]+) charges? left powering it\\.")
		.count("You add [\\d,]+ charges? to your Giantsoul amulet, giving it a total of (?<n>[\\d,]+) charges?\\.")
		.fixed("You have no remaining charges in your Giantsoul amulet\\.", 0)),
	CHRONICLE(new Spec(ItemID.CHRONICLE).tested()
		.count("Your book has (?<n>[\\d,]+) charges left\\.")
		.count("You have (?<n>[\\d,]+|one) charges? left in your book\\.")
		.count("You add (?:a single charge|[\\d,]+ charges) to your book\\. It now has (?<n>[\\d,]+|one) charges?\\.")
		.count("Your book is fully charged! It has (?<n>[\\d,]+) charges already\\.")
		.fixed("Your book has run out of charges\\.", 0)
		.fixed("Your book does not have any charges\\..*", 0)),
	XERIC_TALISMAN(new Spec(ItemID.XERIC_TALISMAN)
		.teleports("Xeric's talisman", "Rub", "Xeric's Lookout", "Xeric's Glade", "Xeric's Inferno", "Xeric's Heart",
			"Xeric's Honour")
		.count("The talisman has (?<n>[\\d,]+|one) charges?\\.")
		.fixed("The talisman has no charges\\.", 0)
		.count("Your talisman now has (?<n>[\\d,]+) charges?\\.")
		.fixed("The talisman is full\\.", 1000)
		.fixed("You remove (?:a|[\\d,]+) lizard fangs? from your talisman\\.", 0)),
	PENDANT_OF_ATES(new Spec(ItemID.PENDANT_OF_ATES)
		.teleports("Pendant of Ates", "Rub", "Darkfrost", "Twilight Temple", "Ralos' Rise", "North Aldarin", "Kastori",
			"Nemus Retreat")
		.fixed("The pendant has no charges\\.", 0)
		.count("The pendant has (?<n>[\\d,]+) charges?\\.")
		.count("Your? add [\\d,]+ frozen tears? to your pendant\\. It now has (?<n>[\\d,]+) charges?\\.")
		.fixed("The pendant is already fully charged\\.", 1000)
		.fixed("You uncharge your pendant by removing [\\d,]+ frozen tears? from it\\.", 0)),
	RING_OF_SHADOWS(new Spec(ItemID.RING_OF_SHADOWS)
		.teleports("Ring of shadows", "Teleport", "Ancient Vault", "Ghorrock Dungeon", "The Scar", "Lassar Undercity",
			"The Stranglewood")
		.count("Your ring of shadows has (?<n>[\\d,]+) charges? remaining\\.")
		.count("You add [\\d,]+ charges? to the ring of shadows\\. It now has (?<n>[\\d,]+) charges?\\.")
		.count("You add (?<n>[\\d,]+) charges? to the ring of shadows\\.")
		.fixed("The ring of shadows is already fully charged\\.", 1000)
		.fixed("You fully uncharge your ring of shadows.*", 0)),
	PHARAOHS_SCEPTRE(new Spec(ItemID.PHARAOHS_SCEPTRE_CHARGED, ItemID.PHARAOHS_SCEPTRE_CHARGED_INITIAL)
		.teleports("Pharaoh's sceptre", "Teleport", "Last-Teleport", "Jalsavrah", "Jaleustrophos", "Jaldraocht",
			"Jaltevas")
		.count("Your sceptre has (?<n>[\\d,]+) charges? left\\.")
		.fixed("Your sceptre has run out of charges\\..*", 0)),
	SAILORS_AMULET(new Spec(ItemID.SAILORS_AMULET)
		.teleports("Sailors' amulet", "Teleport", "The Pandemonium", "Port Roberts", "Red Rock", "Deepfin Point")
		.count("The amulet has (?<n>[\\d,]+) charges?\\.")
		.count("You add [\\d,]+ charges? to your amulet\\. It now has (?<n>[\\d,]+) charges?\\.")),
	COWBELL_AMULET(new Spec(ItemID.COWBELL_AMULET)
		.teleports("Cowbell amulet", "Teleport")
		.count("The amulet has (?<n>[\\d,]+) charges?\\.")
		.count("You add [\\d,]+ air runes? to your amulet\\. It now has (?<n>[\\d,]+) charges?\\.")
		.fixed("Your amulet has run out of charges\\.", 0)
		.fixed("You uncharge your amulet by removing [\\d,]+ air runes? from it\\.", 0)),
	CAMULET(new Spec(ItemID.CAMULET).varbit(VarbitID.ENAKH_CAMULET_CHARGE)),
	RING_OF_THE_ELEMENTS(new Spec(ItemID.RING_OF_ELEMENTS_CHARGED).varbit(VarbitID.RING_OF_THE_ELEMENTS_CHARGES));

	private final Spec spec;

	ChargedItem(Spec spec)
	{
		this.spec = spec;
	}

	public static ChargedItem of(int id)
	{
		for (ChargedItem item : values())
		{
			for (int each : item.spec.ids)
			{
				if (each == id)
				{
					return item;
				}
			}
		}
		return null;
	}

	public static ChargedItem usedBy(int animation)
	{
		for (ChargedItem item : values())
		{
			if (animation != -1 && item.spec.animation == animation)
			{
				return item;
			}
		}
		return null;
	}

	public static ChargedItem teleportedBy(String name, String option)
	{
		for (ChargedItem item : values())
		{
			if (item.spec.name != null && item.spec.name.equalsIgnoreCase(name)
				&& item.spec.teleports.stream().anyMatch(each -> each.equalsIgnoreCase(option)))
			{
				return item;
			}
		}
		return null;
	}

	public boolean isExperimental()
	{
		return !spec.tested;
	}

	public boolean isTracked(boolean messages, boolean experimental)
	{
		return messages && (spec.tested || experimental);
	}

	public int getVarbit()
	{
		return spec.varbit;
	}

	public int getId()
	{
		return spec.ids[0];
	}

	List<Rule> rules()
	{
		return Collections.unmodifiableList(spec.rules);
	}

	static final class Rule
	{
		final Pattern pattern;
		final Integer fixed;

		private Rule(String pattern, Integer fixed)
		{
			this.pattern = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
			this.fixed = fixed;
		}
	}

	private static final class Spec
	{
		private final int[] ids;
		private int animation = -1;
		private int varbit = -1;
		private boolean tested;
		private String name;
		private List<String> teleports = Collections.emptyList();
		private final List<Rule> rules = new ArrayList<>();

		private Spec(int... ids)
		{
			this.ids = ids;
		}

		private Spec animation(int animation)
		{
			this.animation = animation;
			return this;
		}

		private Spec tested()
		{
			tested = true;
			return this;
		}

		private Spec varbit(int varbit)
		{
			this.varbit = varbit;
			return this;
		}

		private Spec teleports(String name, String... options)
		{
			this.name = name;
			teleports = Arrays.asList(options);
			return this;
		}

		private Spec count(String pattern)
		{
			rules.add(new Rule(pattern, null));
			return this;
		}

		private Spec fixed(String pattern, int charges)
		{
			rules.add(new Rule(pattern, charges));
			return this;
		}
	}
}
