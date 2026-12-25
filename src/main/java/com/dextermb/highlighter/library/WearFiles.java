package com.dextermb.highlighter.library;

import com.dextermb.highlighter.tracker.SavedWear;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class WearFiles
{
	private static final String WEAR = "wear";

	private final FileStore store;
	private final Gson gson;

	public WearFiles(FileStore store, Gson gson)
	{
		this.store = store;
		this.gson = gson;
	}

	public void save(SavedWear saved) throws IOException
	{
		JsonObject file = new JsonObject();
		file.addProperty("format", 1);
		file.add("points", gson.toJsonTree(saved.getPoints()));
		store.write(WEAR + "/" + name(saved.getAccount()), gson.toJson(file));
	}

	public Map<String, Integer> load(String account) throws IOException
	{
		String name = name(account);
		if (!store.list(WEAR).contains(name))
		{
			return Collections.emptyMap();
		}
		try
		{
			JsonElement parsed = gson.fromJson(store.read(WEAR + "/" + name), JsonElement.class);
			JsonElement points = parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject().get("points") : null;
			if (points == null || !points.isJsonObject())
			{
				return Collections.emptyMap();
			}
			Map<String, Integer> loaded = new HashMap<>();
			for (Map.Entry<String, JsonElement> entry : points.getAsJsonObject().entrySet())
			{
				loaded.put(entry.getKey(), entry.getValue().getAsInt());
			}
			return loaded;
		}
		catch (JsonParseException | IllegalStateException | UnsupportedOperationException | NumberFormatException e)
		{
			return Collections.emptyMap();
		}
	}

	private static String name(String account)
	{
		return account.replaceAll("[^A-Za-z0-9._-]", "_") + ".json";
	}
}
