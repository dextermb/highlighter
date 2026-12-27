package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NpcValues;
import com.dextermb.highlighter.npc.NpcName;
import com.dextermb.highlighter.npc.NpcNames;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Value;

@Value
final class NpcRows
{
	@Value
	static class Row
	{
		String heading;
		NpcName npc;
	}

	List<Row> rows;
	int selected;
	String total;

	static final String UNKNOWN = "Unknown NPC";
	static final int SEARCH_LIMIT = 500;

	static NpcRows of(NpcNames names, List<NpcValues> scene, String query, int chosen)
	{
		String text = query.trim();
		List<NpcName> near = names.scene(scene, text);
		List<NpcName> all = text.isEmpty() ? names.all() : names.search(text, SEARCH_LIMIT);
		List<Row> rows = new ArrayList<>();
		Integer wanted = text.isEmpty() ? Integer.valueOf(chosen) : number(text);
		if (wanted != null && !holds(near, wanted) && (text.isEmpty() ? !holds(all, wanted) : all.isEmpty() || all.get(0).getId() != wanted))
		{
			rows.add(new Row(null, new NpcName(wanted, UNKNOWN, 0, null)));
		}
		if (!near.isEmpty())
		{
			rows.add(new Row("In the scene", null));
			near.forEach(npc -> rows.add(new Row(null, npc)));
			rows.add(new Row("All NPCs", null));
		}
		all.forEach(npc -> rows.add(new Row(null, npc)));
		String total = all.size() >= SEARCH_LIMIT ? "First " + SEARCH_LIMIT + " NPCs"
			: all.size() == 1 ? "1 NPC" : String.format("%,d NPCs", all.size());
		if (!near.isEmpty())
		{
			total += ", " + near.size() + " in the scene";
		}
		return new NpcRows(Collections.unmodifiableList(rows), selected(rows, text.isEmpty() ? chosen : null), total);
	}

	private static int selected(List<Row> rows, Integer chosen)
	{
		for (int i = 0; i < rows.size(); i++)
		{
			NpcName npc = rows.get(i).getNpc();
			if (npc != null && (chosen == null || npc.getId() == chosen))
			{
				return i;
			}
		}
		return -1;
	}

	private static boolean holds(List<NpcName> npcs, int id)
	{
		for (NpcName npc : npcs)
		{
			if (npc.getId() == id)
			{
				return true;
			}
		}
		return false;
	}

	static Integer number(String text)
	{
		return text.matches("\\d{1,9}") ? Integer.parseInt(text) : null;
	}
}
