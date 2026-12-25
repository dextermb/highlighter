package com.dextermb.highlighter;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Value;

public class OutlineCache
{
	private static final int LIMIT = 1024;

	public interface Loader
	{
		BufferedImage load(int id, int quantity, Color colour);
	}

	@Value
	private static class Key
	{
		int id;
		int quantity;
		int rgb;
	}

	private final Loader loader;
	private final Map<Key, BufferedImage> images = new LinkedHashMap<Key, BufferedImage>(16, 0.75f, true)
	{
		@Override
		protected boolean removeEldestEntry(Map.Entry<Key, BufferedImage> eldest)
		{
			return size() > LIMIT;
		}
	};

	public OutlineCache(Loader loader)
	{
		this.loader = loader;
	}

	public BufferedImage outline(int id, int quantity, Color colour)
	{
		return images.computeIfAbsent(new Key(id, quantity, colour.getRGB()), key -> loader.load(id, quantity, colour));
	}

	public void clear()
	{
		images.clear();
	}
}
