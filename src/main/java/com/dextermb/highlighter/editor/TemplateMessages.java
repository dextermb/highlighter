package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.Published;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

final class TemplateMessages
{
	private TemplateMessages()
	{
	}

	static String confirm(String name, int instances, int filters)
	{
		return "Save '" + name + "' and update " + count(instances, "instance") + " in " + count(filters, "filter") + "?";
	}

	static String published(Published published, Set<String> skipped)
	{
		JsonObject template = new JsonParser().parse(published.getTemplate()).getAsJsonObject();
		int updated = published.getFilters().size();
		StringBuilder text = new StringBuilder("Saved as version " + template.get("version").getAsInt() + ". Updated "
			+ (updated == 0 ? "no filter" : count(updated, "filter")) + ".");
		if (!skipped.isEmpty())
		{
			List<String> names = new ArrayList<>(skipped);
			names.sort(String::compareTo);
			text.append(" Not updated, because it has unsaved changes: ").append(String.join(", ", names)).append(".");
		}
		if (!published.getRefused().isEmpty())
		{
			text.append(" Not updated, because it does not load: ").append(String.join(", ", published.getRefused())).append(".");
		}
		return text.toString();
	}

	static String delete(String name, int filters)
	{
		return "Delete the template '" + name + "'? " + (filters == 0 ? "No filter uses it."
			: "The instances in " + count(filters, "filter") + " become plain nodes.") + " You cannot undo this.";
	}

	private static String count(int number, String noun)
	{
		return number + " " + noun + (number == 1 ? "" : "s");
	}
}
