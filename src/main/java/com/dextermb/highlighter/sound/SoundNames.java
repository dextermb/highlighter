package com.dextermb.highlighter.sound;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class SoundNames
{
	private final Map<Integer, String> names;
	private final List<Sound> sounds = new ArrayList<>();

	private SoundNames(Map<Integer, String> names)
	{
		this.names = names;
		names.forEach((id, name) -> sounds.add(new Sound(id, name)));
	}

	public static SoundNames parse(String tsv)
	{
		Map<Integer, String> names = new TreeMap<>();
		for (String line : tsv.split("\n"))
		{
			int tab = line.indexOf('\t');
			if (tab < 0)
			{
				continue;
			}
			names.put(Integer.parseInt(line.substring(0, tab).trim()), readable(line.substring(tab + 1).trim()));
		}
		return new SoundNames(names);
	}

	public static SoundNames load()
	{
		try (InputStream in = SoundNames.class.getResourceAsStream("sounds.tsv"))
		{
			if (in == null)
			{
				log.warn("The sound names file is not in the plugin jar");
				return parse("");
			}
			return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
		}
		catch (IOException e)
		{
			log.warn("Could not read the sound names file", e);
			return parse("");
		}
	}

	public static String readable(String constant)
	{
		String words = constant.replaceAll("^_+", "").replace('_', ' ').toLowerCase(Locale.ROOT);
		if (words.isEmpty())
		{
			return words;
		}
		return Character.toUpperCase(words.charAt(0)) + words.substring(1);
	}

	public String name(int id)
	{
		return names.get(id);
	}

	public List<Sound> all()
	{
		return Collections.unmodifiableList(sounds);
	}

	public int position(int id)
	{
		int low = 0;
		int high = sounds.size() - 1;
		while (low <= high)
		{
			int middle = (low + high) >>> 1;
			int here = sounds.get(middle).getId();
			if (here == id)
			{
				return middle;
			}
			if (here < id)
			{
				low = middle + 1;
			}
			else
			{
				high = middle - 1;
			}
		}
		return -1;
	}

	public int size()
	{
		return names.size();
	}

	public List<Sound> search(String query, int limit)
	{
		String text = query.trim().toLowerCase(Locale.ROOT);
		if (text.isEmpty())
		{
			return new ArrayList<>();
		}
		boolean digits = text.matches("\\d+");
		List<Sound> exact = new ArrayList<>();
		List<Sound> starts = new ArrayList<>();
		List<Sound> holds = new ArrayList<>();
		for (Map.Entry<Integer, String> entry : names.entrySet())
		{
			String id = String.valueOf(entry.getKey());
			String name = entry.getValue().toLowerCase(Locale.ROOT);
			if (digits && id.equals(text))
			{
				exact.add(new Sound(entry.getKey(), entry.getValue()));
			}
			else if (digits && id.startsWith(text))
			{
				starts.add(new Sound(entry.getKey(), entry.getValue()));
			}
			else if (!digits && name.startsWith(text))
			{
				starts.add(new Sound(entry.getKey(), entry.getValue()));
			}
			else if (name.contains(text))
			{
				holds.add(new Sound(entry.getKey(), entry.getValue()));
			}
		}
		exact.addAll(starts);
		exact.addAll(holds);
		return exact.subList(0, Math.min(limit, exact.size()));
	}
}
