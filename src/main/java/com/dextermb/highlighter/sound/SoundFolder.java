package com.dextermb.highlighter.sound;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SoundFolder
{
	private final String name;
	private final List<SoundFolder> folders = new ArrayList<>();
	private final List<Sound> sounds = new ArrayList<>();
	private int count = -1;

	SoundFolder(String name)
	{
		this.name = name;
	}

	public String getName()
	{
		return name;
	}

	public int getCount()
	{
		if (count < 0)
		{
			count = sounds.size();
			folders.forEach(folder -> count += folder.getCount());
		}
		return count;
	}

	public List<SoundFolder> getFolders()
	{
		return Collections.unmodifiableList(folders);
	}

	public List<Sound> getSounds()
	{
		return Collections.unmodifiableList(sounds);
	}

	List<SoundFolder> folders()
	{
		return folders;
	}

	List<Sound> sounds()
	{
		return sounds;
	}
}
