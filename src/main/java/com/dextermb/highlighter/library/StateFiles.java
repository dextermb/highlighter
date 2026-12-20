package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.FilterState;
import com.dextermb.highlighter.filter.SavedStates;
import com.dextermb.highlighter.filter.StateCodec;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class StateFiles
{
	private static final String STATE = "state";

	private final FileStore store;
	private final StateCodec codec;

	public StateFiles(FileStore store, StateCodec codec)
	{
		this.store = store;
		this.codec = codec;
	}

	public void save(SavedStates saved) throws IOException
	{
		String directory = directory(saved.getAccount());
		for (Map.Entry<String, FilterState> entry : saved.getStates().entrySet())
		{
			store.write(directory + "/" + entry.getKey(), codec.write(entry.getValue()));
		}
	}

	public Map<String, FilterState> load(String account) throws IOException
	{
		String directory = directory(account);
		Map<String, FilterState> states = new HashMap<>();
		for (String file : store.list(directory))
		{
			states.put(file, codec.read(store.read(directory + "/" + file)));
		}
		return states;
	}

	public void delete(String file) throws IOException
	{
		for (String account : store.folders(STATE))
		{
			store.delete(STATE + "/" + account + "/" + file);
		}
	}

	private static String directory(String account)
	{
		return STATE + "/" + account.replaceAll("[^A-Za-z0-9._-]", "_");
	}
}
