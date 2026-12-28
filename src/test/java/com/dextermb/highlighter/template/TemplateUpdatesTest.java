package com.dextermb.highlighter.template;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class TemplateUpdatesTest
{
	private final Gson gson = new Gson();

	private JsonObject json(String text)
	{
		return gson.fromJson(text.replace('\'', '"'), JsonObject.class);
	}

	private JsonObject worth(int version, int min)
	{
		return json("{'format':1,'name':'Worth 100k+','version':" + version + ",'nodes':["
			+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
			+ "{'id':'min','type':'number','value':" + min + ",'x':0,'y':120},"
			+ "{'id':'big','type':'compare.greater','x':216,'y':40}],"
			+ "'connections':[{'from':'price.out','to':'big.left'},{'from':'min.out','to':'big.right'}]}");
	}

	private JsonObject filter()
	{
		JsonObject filter = json("{'format':1,'name':'Rares','flow':'pass','stateScope':'logout','nodes':[],'connections':[]}");
		Instances.insert(filter, "worth.json", worth(1, 100), 0, 0);
		Instances.insert(filter, "worth.json", worth(1, 100), 400, 0);
		Instances.insert(filter, "other.json", worth(1, 100), 800, 0);
		return filter;
	}

	private int value(JsonObject filter, String id)
	{
		for (JsonObject node : Instances.objects(filter, "nodes"))
		{
			if (Instances.text(node, "id").equals(id))
			{
				return node.get("value").getAsInt();
			}
		}
		return -1;
	}

	@Test
	public void anApplyUpdatesEachInstanceOfTheTemplateAndNoOther()
	{
		JsonObject filter = filter();

		assertEquals(2, TemplateUpdates.apply(filter, "worth.json", worth(2, 999)));

		assertEquals(999, value(filter, "number"));
		assertEquals(999, value(filter, "number-2"));
		assertEquals(100, value(filter, "number-3"));
		assertEquals(0, TemplateUpdates.apply(filter, "worth.json", worth(2, 999)));
	}

	@Test
	public void aCountGivesTheInstancesOfOneTemplate()
	{
		assertEquals(2, TemplateUpdates.count(filter(), "worth.json"));
		assertEquals(0, TemplateUpdates.count(filter(), "none.json"));
	}

	@Test
	public void aDecoupleOfAllRemovesTheLinkOfEachInstanceOfTheTemplateOnly()
	{
		JsonObject filter = filter();

		assertEquals(2, TemplateUpdates.decoupleAll(filter, "worth.json"));

		assertEquals(0, TemplateUpdates.count(filter, "worth.json"));
		assertEquals(1, TemplateUpdates.count(filter, "other.json"));
	}
}
