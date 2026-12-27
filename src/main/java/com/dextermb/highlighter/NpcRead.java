package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.NpcValues;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.client.util.Text;

final class NpcRead
{
	private NpcRead()
	{
	}

	static NpcValues values(NPC npc, boolean slayerTask)
	{
		NPCComposition composition = composition(npc);
		return values(npc.getId(), npc.getName(), npc.getCombatLevel(), size(npc),
			composition != null && composition.isFollower(), npc.isDead(), slayerTask);
	}

	static int size(NPC npc)
	{
		NPCComposition composition = composition(npc);
		return composition == null ? 1 : composition.getSize();
	}

	private static NPCComposition composition(NPC npc)
	{
		NPCComposition transformed = npc.getTransformedComposition();
		return transformed != null ? transformed : npc.getComposition();
	}

	static NpcValues values(int id, String name, int level, int size, boolean follower, boolean dead, boolean slayerTask)
	{
		String plain = name == null ? "" : Text.removeTags(name);
		return NpcValues.builder()
			.id(id)
			.name(plain.isEmpty() || "null".equals(plain) ? null : plain)
			.level(level)
			.size(size)
			.follower(follower)
			.dead(dead)
			.slayerTask(slayerTask)
			.build();
	}
}
