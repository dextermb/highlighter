package com.dextermb.highlighter.library;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

class MemoryStore implements FileStore
{
	private final Map<String, String> files = new TreeMap<>();
	private final Map<String, Long> times = new TreeMap<>();
	private long clock;
	private String writeFailure;

	void failWrites(String reason)
	{
		writeFailure = reason;
	}

	void put(String path, String content)
	{
		files.put(path, content);
		times.put(path, ++clock);
	}

	void remove(String path)
	{
		files.remove(path);
		times.remove(path);
	}

	String get(String path)
	{
		return files.get(path);
	}

	@Override
	public List<String> list(String directory)
	{
		List<String> names = new ArrayList<>();
		for (String path : files.keySet())
		{
			if (path.startsWith(directory + "/") && path.indexOf('/', directory.length() + 1) < 0)
			{
				names.add(path.substring(directory.length() + 1));
			}
		}
		return names;
	}

	@Override
	public List<String> folders(String directory)
	{
		List<String> names = new ArrayList<>();
		for (String path : files.keySet())
		{
			int slash = path.indexOf('/', directory.length() + 1);
			if (path.startsWith(directory + "/") && slash > 0)
			{
				String name = path.substring(directory.length() + 1, slash);
				if (!names.contains(name))
				{
					names.add(name);
				}
			}
		}
		return names;
	}

	@Override
	public FileStamp stamp(String path)
	{
		return files.containsKey(path) ? new FileStamp(times.get(path), files.get(path).length()) : null;
	}

	@Override
	public String read(String path) throws FileNotFoundException
	{
		if (!files.containsKey(path))
		{
			throw new FileNotFoundException(path);
		}
		return files.get(path);
	}

	@Override
	public void write(String path, String content) throws IOException
	{
		if (writeFailure != null)
		{
			throw new IOException(writeFailure);
		}
		put(path, content);
	}

	@Override
	public void delete(String path)
	{
		remove(path);
	}
}
