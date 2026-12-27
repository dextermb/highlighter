package com.dextermb.highlighter.npc;

import com.dextermb.highlighter.filter.NpcValues;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class NpcNames
{
	private final Map<Integer, String> constants;
	private final Map<Integer, NpcName> rows;

	private NpcNames(Map<Integer, String> constants, Map<Integer, NpcName> rows)
	{
		this.constants = constants;
		this.rows = rows;
	}

	public static NpcNames parse(String tsv)
	{
		Map<Integer, String> constants = new TreeMap<>();
		for (String line : tsv.split("\n"))
		{
			int tab = line.indexOf('\t');
			if (tab > 0)
			{
				constants.put(Integer.parseInt(line.substring(0, tab).trim()), line.substring(tab + 1).trim());
			}
		}
		Map<Integer, NpcName> rows = new TreeMap<>();
		constants.forEach((id, constant) -> rows.put(id, new NpcName(id, null, 0, constant)));
		return new NpcNames(constants, rows);
	}

	public static NpcNames load()
	{
		try (InputStream in = NpcNames.class.getResourceAsStream("npcs.tsv"))
		{
			if (in == null)
			{
				log.warn("The NPC names file is not in the plugin jar");
				return parse("");
			}
			return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
		}
		catch (IOException e)
		{
			log.warn("Could not read the NPC names file", e);
			return parse("");
		}
	}

	public NpcNames named(List<NpcName> names)
	{
		Map<Integer, NpcName> given = new HashMap<>();
		names.forEach(name -> given.put(name.getId(), name));
		Map<Integer, NpcName> named = new TreeMap<>();
		constants.forEach((id, constant) ->
		{
			NpcName name = given.get(id);
			if (name != null && hasName(name.getName()))
			{
				named.put(id, new NpcName(id, name.getName(), name.getLevel(), constant));
			}
		});
		return new NpcNames(constants, named);
	}

	private static boolean hasName(String name)
	{
		return name != null && !name.isEmpty() && !"null".equals(name);
	}

	public NpcName row(int id)
	{
		return rows.get(id);
	}

	public List<NpcName> all()
	{
		return Collections.unmodifiableList(new ArrayList<>(rows.values()));
	}

	public List<Integer> ids()
	{
		return new ArrayList<>(constants.keySet());
	}

	public List<NpcName> search(String query, int limit)
	{
		String text = query.trim().toLowerCase(Locale.ROOT);
		if (text.isEmpty())
		{
			return new ArrayList<>();
		}
		boolean digits = text.matches("\\d+");
		List<NpcName> exact = new ArrayList<>();
		List<NpcName> starts = new ArrayList<>();
		List<NpcName> holds = new ArrayList<>();
		for (NpcName row : rows.values())
		{
			String id = String.valueOf(row.getId());
			String name = words(row.getName());
			String constant = words(row.getConstant());
			if (digits ? id.equals(text) : name.equals(text) || constant.equals(text))
			{
				exact.add(row);
			}
			else if (digits ? id.startsWith(text) : name.startsWith(text) || constant.startsWith(text))
			{
				starts.add(row);
			}
			else if (!digits && (name.contains(text) || constant.contains(text)))
			{
				holds.add(row);
			}
		}
		exact.addAll(starts);
		exact.addAll(holds);
		return exact.subList(0, Math.min(limit, exact.size()));
	}

	public List<NpcName> scene(List<NpcValues> scene, String query)
	{
		String text = query.trim().toLowerCase(Locale.ROOT);
		boolean digits = text.matches("\\d+");
		Map<Integer, NpcName> found = new LinkedHashMap<>();
		for (NpcValues npc : scene)
		{
			NpcName row = new NpcName(npc.getId(), npc.getName(), npc.getLevel(), constants.get(npc.getId()));
			boolean wanted = text.isEmpty()
				|| (digits ? String.valueOf(npc.getId()).startsWith(text)
				: words(row.getName()).contains(text) || words(row.getConstant()).contains(text));
			if (wanted)
			{
				found.putIfAbsent(npc.getId(), row);
			}
		}
		return Collections.unmodifiableList(new ArrayList<>(found.values()));
	}

	private static String words(String value)
	{
		return value == null ? "" : value.replace('_', ' ').toLowerCase(Locale.ROOT);
	}
}
