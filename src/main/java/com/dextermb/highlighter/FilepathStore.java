package com.dextermb.highlighter;

import com.dextermb.highlighter.library.FileStamp;
import com.dextermb.highlighter.library.FileStore;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.runelite.client.util.Filepath;

class FilepathStore implements FileStore
{
	private final Filepath root;

	FilepathStore(Filepath root)
	{
		this.root = root;
	}

	private Filepath resolve(String path)
	{
		Filepath file = root;
		for (String segment : path.split("/"))
		{
			file = file.joinSegment(segment);
		}
		return file;
	}

	@Override
	public List<String> list(String directory) throws IOException
	{
		Filepath folder = resolve(directory);
		if (!folder.isDirectory())
		{
			return java.util.Collections.emptyList();
		}
		try (Stream<Filepath> files = folder.walk(1))
		{
			return files.filter(file -> !file.equals(folder) && file.isFile() && file.getFileName().endsWith(".json"))
				.map(Filepath::getFileName)
				.sorted()
				.collect(Collectors.toList());
		}
	}

	@Override
	public List<String> folders(String directory) throws IOException
	{
		Filepath folder = resolve(directory);
		if (!folder.isDirectory())
		{
			return Collections.emptyList();
		}
		try (Stream<Filepath> found = folder.walk(1))
		{
			return found.filter(file -> !file.equals(folder) && file.isDirectory())
				.map(Filepath::getFileName)
				.sorted()
				.collect(Collectors.toList());
		}
	}

	@Override
	public FileStamp stamp(String path) throws IOException
	{
		Filepath file = resolve(path);
		if (!file.isFile())
		{
			return null;
		}
		return new FileStamp(file.getLastModifiedTime().toMillis(), file.size());
	}

	@Override
	public String read(String path) throws IOException
	{
		StringBuilder text = new StringBuilder();
		char[] buffer = new char[8192];
		try (Reader reader = resolve(path).openReader())
		{
			for (int count = reader.read(buffer); count >= 0; count = reader.read(buffer))
			{
				text.append(buffer, 0, count);
			}
		}
		return text.toString();
	}

	@Override
	public void delete(String path) throws IOException
	{
		resolve(path).deleteIfExists();
	}

	@Override
	public void write(String path, String content) throws IOException
	{
		Filepath file = resolve(path);
		file.getParent().createDirectories();
		Filepath part = file.getParent().joinSegment(file.getFileName() + ".part");
		part.write(content);
		try
		{
			part.moveTo(file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		}
		catch (AtomicMoveNotSupportedException e)
		{
			part.moveTo(file, StandardCopyOption.REPLACE_EXISTING);
		}
	}
}
