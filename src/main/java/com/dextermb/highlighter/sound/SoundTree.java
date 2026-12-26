package com.dextermb.highlighter.sound;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import lombok.Value;

public final class SoundTree
{
	@Value
	public static class Row
	{
		int depth;
		SoundFolder folder;
		Sound sound;
	}

	private final SoundFolders folders;
	private final Set<SoundFolder> open = Collections.newSetFromMap(new IdentityHashMap<>());
	private List<Row> rows;

	public SoundTree(SoundFolders folders)
	{
		this.folders = folders;
	}

	public List<Row> rows()
	{
		if (rows == null)
		{
			rows = new ArrayList<>();
			add(folders.top(), 0);
		}
		return Collections.unmodifiableList(rows);
	}

	private void add(SoundFolder folder, int depth)
	{
		for (SoundFolder child : folder.getFolders())
		{
			rows.add(new Row(depth, child, null));
			if (open.contains(child))
			{
				add(child, depth + 1);
			}
		}
		for (Sound sound : folder.getSounds())
		{
			rows.add(new Row(depth, null, sound));
		}
	}

	public boolean isOpen(SoundFolder folder)
	{
		return open.contains(folder);
	}

	public int showSound(int soundId)
	{
		List<SoundFolder> path = folders.path(soundId);
		open.clear();
		open.addAll(path);
		rows = null;
		List<Row> shown = rows();
		for (int i = 0; i < shown.size(); i++)
		{
			Row row = shown.get(i);
			if (row.getSound() != null && row.getSound().getId() == soundId && row.getDepth() == path.size())
			{
				return i;
			}
		}
		return -1;
	}

	public int parent(int index)
	{
		List<Row> shown = rows();
		int depth = shown.get(index).getDepth();
		for (int i = index - 1; i >= 0; i--)
		{
			if (shown.get(i).getDepth() < depth)
			{
				return i;
			}
		}
		return -1;
	}

	public int firstChild(int index)
	{
		List<Row> shown = rows();
		Row row = shown.get(index);
		if (row.getFolder() == null || !open.contains(row.getFolder()) || index + 1 >= shown.size()
			|| shown.get(index + 1).getDepth() <= row.getDepth())
		{
			return -1;
		}
		return index + 1;
	}

	public void toggle(SoundFolder folder)
	{
		if (!open.remove(folder))
		{
			open.add(folder);
		}
		rows = null;
	}
}
