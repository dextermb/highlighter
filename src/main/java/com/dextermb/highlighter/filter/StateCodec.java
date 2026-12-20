package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Map;

public class StateCodec
{
	private final Gson gson;

	public StateCodec(Gson gson)
	{
		this.gson = gson;
	}

	public String write(FilterState state)
	{
		JsonObject file = new JsonObject();
		file.addProperty("format", 1);
		file.add("counters", gson.toJsonTree(state.counters()));
		file.add("variables", gson.toJsonTree(state.variables()));
		return gson.toJson(file);
	}

	public FilterState read(String json)
	{
		try
		{
			JsonElement parsed = gson.fromJson(json, JsonElement.class);
			FilterState state = new FilterState();
			if (parsed == null || !parsed.isJsonObject())
			{
				return state;
			}
			JsonObject file = parsed.getAsJsonObject();
			for (Map.Entry<String, JsonElement> entry : section(file, "counters").entrySet())
			{
				state.counters().put(entry.getKey(), entry.getValue().getAsLong());
			}
			for (Map.Entry<String, JsonElement> entry : section(file, "variables").entrySet())
			{
				state.setVariable(entry.getKey(), entry.getValue().getAsLong());
			}
			return state;
		}
		catch (JsonParseException | IllegalStateException | UnsupportedOperationException | NumberFormatException e)
		{
			return new FilterState();
		}
	}

	private static JsonObject section(JsonObject file, String field)
	{
		JsonElement section = file.get(field);
		return section != null && section.isJsonObject() ? section.getAsJsonObject() : new JsonObject();
	}
}
