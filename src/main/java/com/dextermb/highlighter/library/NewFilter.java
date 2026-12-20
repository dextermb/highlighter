package com.dextermb.highlighter.library;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public final class NewFilter
{
	private NewFilter()
	{
	}

	public static String json(Gson gson, String name)
	{
		JsonObject filter = new JsonObject();
		filter.addProperty("format", 1);
		filter.addProperty("name", name);
		filter.addProperty("flow", "pass");
		filter.addProperty("stateScope", "session");
		filter.add("nodes", new JsonArray());
		filter.add("connections", new JsonArray());
		return gson.newBuilder().setPrettyPrinting().create().toJson(filter);
	}
}
