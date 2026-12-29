package com.dextermb.highlighter.template;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

public final class TemplateUpdates
{
	private TemplateUpdates()
	{
	}

	public static int apply(JsonObject filter, String templateFile, JsonObject template)
	{
		int version = Instances.number(template, "version");
		int updated = 0;
		for (Instance instance : of(filter, templateFile))
		{
			if (instance.getVersion() != version)
			{
				Instances.update(filter, instance.getId(), template);
				updated++;
			}
		}
		return updated;
	}

	public static int count(JsonObject filter, String templateFile)
	{
		return of(filter, templateFile).size();
	}

	public static int decoupleAll(JsonObject filter, String templateFile)
	{
		List<Instance> instances = of(filter, templateFile);
		for (Instance instance : instances)
		{
			Instances.decouple(filter, instance.getId());
		}
		return instances.size();
	}

	private static List<Instance> of(JsonObject filter, String templateFile)
	{
		List<Instance> instances = new ArrayList<>();
		for (Instance instance : Instances.instances(filter).values())
		{
			if (templateFile.equals(instance.getTemplate()))
			{
				instances.add(instance);
			}
		}
		return instances;
	}
}
