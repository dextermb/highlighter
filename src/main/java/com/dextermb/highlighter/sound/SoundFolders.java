package com.dextermb.highlighter.sound;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.DBTableID;

public final class SoundFolders
{
	public static final String NO_FOLDER = "No folder";

	private static final int MAX_TUPLES = 5000;

	private final SoundFolder top;

	private SoundFolders(SoundFolder top)
	{
		this.top = top;
	}

	public static SoundFolders read(List<Integer> rows, DbField field, SoundNames names)
	{
		Map<Integer, SoundFolder> folders = new HashMap<>();
		Map<Integer, List<Integer>> children = new HashMap<>();
		List<Integer> roots = new ArrayList<>();
		for (int row : rows)
		{
			Object[] name = value(field, row, DBTableID.Synth.COL_NAME, 0);
			SoundFolder folder = new SoundFolder(name != null && name.length > 0 ? String.valueOf(name[0]) : "");
			for (int id : soundIds(field, row))
			{
				folder.sounds().add(sound(names, id));
			}
			folder.sounds().sort(Comparator.comparingInt(Sound::getId));
			folders.put(row, folder);
			Object[] parent = value(field, row, DBTableID.Synth.COL_PARENT_DIRECTORY, 0);
			if (parent != null && parent.length > 0 && parent[0] instanceof Integer)
			{
				children.computeIfAbsent((Integer) parent[0], key -> new ArrayList<>()).add(row);
			}
			else
			{
				roots.add(row);
			}
		}
		SoundFolder top = new SoundFolder("");
		if (roots.isEmpty())
		{
			return new SoundFolders(top);
		}
		Set<Integer> placed = new HashSet<>();
		for (int root : roots)
		{
			placed.add(root);
			top.sounds().addAll(folders.get(root).sounds());
			attach(top, root, folders, children, placed);
		}
		top.sounds().sort(Comparator.comparingInt(Sound::getId));
		top.folders().sort(Comparator.comparing(SoundFolder::getName));
		SoundFolder none = new SoundFolder(NO_FOLDER);
		Set<Integer> held = new HashSet<>();
		collect(top, held);
		for (Sound sound : names.all())
		{
			if (!held.contains(sound.getId()))
			{
				none.sounds().add(sound);
			}
		}
		if (!none.sounds().isEmpty())
		{
			top.folders().add(none);
		}
		return new SoundFolders(top);
	}

	private static void attach(SoundFolder into, int row, Map<Integer, SoundFolder> folders, Map<Integer, List<Integer>> children, Set<Integer> placed)
	{
		for (int child : children.getOrDefault(row, new ArrayList<>()))
		{
			if (placed.add(child))
			{
				SoundFolder folder = folders.get(child);
				into.folders().add(folder);
				attach(folder, child, folders, children, placed);
			}
		}
		into.folders().sort(Comparator.comparing(SoundFolder::getName));
	}

	private static void collect(SoundFolder folder, Set<Integer> held)
	{
		folder.getSounds().forEach(sound -> held.add(sound.getId()));
		folder.getFolders().forEach(each -> collect(each, held));
	}

	private static Set<Integer> soundIds(DbField field, int row)
	{
		Set<Integer> ids = new LinkedHashSet<>();
		for (int tuple = 0; tuple < MAX_TUPLES; tuple++)
		{
			Object[] values = value(field, row, DBTableID.Synth.COL_SYNTH, tuple);
			if (values == null || values.length == 0)
			{
				break;
			}
			int before = ids.size();
			for (Object id : values)
			{
				if (id instanceof Integer)
				{
					ids.add((Integer) id);
				}
			}
			if (tuple > 0 && ids.size() == before)
			{
				break;
			}
		}
		return ids;
	}

	private static Object[] value(DbField field, int row, int column, int tupleIndex)
	{
		try
		{
			return field.get(row, column, tupleIndex);
		}
		catch (RuntimeException e)
		{
			return null;
		}
	}

	private static Sound sound(SoundNames names, int id)
	{
		String name = names.name(id);
		return new Sound(id, name == null ? "No name" : name);
	}

	public SoundFolder top()
	{
		return top;
	}

	public List<SoundFolder> path(int soundId)
	{
		List<SoundFolder> path = new ArrayList<>();
		for (SoundFolder folder : top.getFolders())
		{
			if (find(folder, soundId, path))
			{
				return path;
			}
		}
		return path;
	}

	private static boolean find(SoundFolder folder, int soundId, List<SoundFolder> path)
	{
		path.add(folder);
		for (Sound sound : folder.getSounds())
		{
			if (sound.getId() == soundId)
			{
				return true;
			}
		}
		for (SoundFolder child : folder.getFolders())
		{
			if (find(child, soundId, path))
			{
				return true;
			}
		}
		path.remove(path.size() - 1);
		return false;
	}

	public boolean isEmpty()
	{
		return top.getFolders().isEmpty() && top.getSounds().isEmpty();
	}
}
