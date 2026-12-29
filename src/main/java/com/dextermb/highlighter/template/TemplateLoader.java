package com.dextermb.highlighter.template;

import com.dextermb.highlighter.filter.FilterLoader;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.List;

public class TemplateLoader
{
	private final Gson gson;
	private final FilterLoader filters;

	public TemplateLoader(Gson gson)
	{
		this.gson = gson;
		this.filters = new FilterLoader(gson);
	}

	public TemplateLoad load(String json)
	{
		List<String> errors = new ArrayList<>();
		JsonObject file = parse(json, errors);
		if (file == null)
		{
			return new TemplateLoad("", 0, 0, errors);
		}
		String name = Instances.text(file, "name").trim();
		if (name.isEmpty())
		{
			errors.add("The template has no 'name'");
		}
		JsonElement version = file.get("version");
		boolean whole = version != null && version.isJsonPrimitive() && version.getAsJsonPrimitive().isNumber()
			&& version.getAsDouble() == Math.rint(version.getAsDouble()) && version.getAsDouble() >= 1;
		if (!whole)
		{
			errors.add("The template has a 'version' that is not a whole number above 0");
		}
		for (JsonObject node : Instances.objects(file, "nodes"))
		{
			if (Instances.linkOf(node) != null)
			{
				errors.add("Node '" + Instances.text(node, "id") + "' is part of an instance of another template, and a template cannot hold an instance");
			}
		}
		JsonObject filter = file.deepCopy();
		filter.addProperty("flow", "pass");
		filter.addProperty("stateScope", "logout");
		errors.addAll(filters.load(gson.toJson(filter)).getErrors());
		return new TemplateLoad(name, whole ? version.getAsInt() : 0, Instances.objects(file, "nodes").size(), errors);
	}

	private JsonObject parse(String json, List<String> errors)
	{
		try
		{
			JsonElement parsed = gson.fromJson(json, JsonElement.class);
			if (parsed != null && parsed.isJsonObject())
			{
				return parsed.getAsJsonObject();
			}
			errors.add("The file must hold one JSON object, in { }");
		}
		catch (JsonParseException e)
		{
			errors.add("The file is not valid JSON: " + e.getMessage());
		}
		return null;
	}
}
