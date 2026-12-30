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
		file.add("points", gson.toJsonTree(new HashMap<>(saved.getPoints())));
		file.add("charges", gson.toJsonTree(new HashMap<>(saved.getCharges())));
		store.write(WEAR + "/" + name(saved.getAccount()), gson.toJson(file));
	}

	public SavedWear load(String account) throws IOException
	{
		String name = name(account);
		if (!store.list(WEAR).contains(name))
		{
			return new SavedWear(account, Collections.emptyMap(), Collections.emptyMap());
		}
		JsonObject file = parse(store.read(WEAR + "/" + name));
		return new SavedWear(account, counts(file, "points"), counts(file, "charges"));
	}

	private JsonObject parse(String text)
	{
		try
		{
			JsonElement parsed = gson.fromJson(text, JsonElement.class);
			return parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
		}
		catch (JsonParseException e)
		{
			return null;
		}
	}

	private static Map<String, Integer> counts(JsonObject file, String key)
	{
		JsonElement counts = file == null ? null : file.get(key);
		if (counts == null || !counts.isJsonObject())
		{
			return Collections.emptyMap();
		}
		try
		{
			Map<String, Integer> loaded = new HashMap<>();
			for (Map.Entry<String, JsonElement> entry : counts.getAsJsonObject().entrySet())
			{
				loaded.put(entry.getKey(), entry.getValue().getAsInt());
			}
			return loaded;
		}
		catch (IllegalStateException | UnsupportedOperationException | NumberFormatException e)
		{
			return Collections.emptyMap();
		}
	}

	private static String name(String account)
	{
		return account.replaceAll("[^A-Za-z0-9._-]", "_") + ".json";
	}
}
