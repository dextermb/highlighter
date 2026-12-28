package com.dextermb.highlighter.template;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.util.Arrays;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class InstancesTest
{
	private final Gson gson = new Gson();

	private JsonObject json(String text)
	{
		return gson.fromJson(text.replace('\'', '"'), JsonObject.class);
	}

	private JsonObject rares()
	{
		return json("{'format':1,'name':'Rares','flow':'pass','stateScope':'logout','nodes':["
			+ "{'id':'price','type':'item.gePrice','x':100,'y':60},"
			+ "{'id':'min','type':'number','value':100000,'x':100,'y':180},"
			+ "{'id':'big','type':'compare.greater','x':316,'y':100},"
			+ "{'id':'and','type':'logic.and','x':520,'y':120}],"
			+ "'connections':["
			+ "{'from':'price.out','to':'big.left'},"
			+ "{'from':'min.out','to':'big.right'},"
			+ "{'from':'big.out','to':'and.a'}]}");
	}

	private String link(JsonObject filter, String id)
	{
		for (JsonObject node : Instances.objects(filter, "nodes"))
		{
			if (Instances.text(node, "id").equals(id))
			{
				return node.has("link") ? node.get("link").toString() : null;
			}
		}
		throw new AssertionError("no node " + id);
	}

	@Test
	public void linkedNodesGetTheTemplateAFreeInstanceIdTheirOwnIdAsTheNodeAndTheVersion()
	{
		JsonObject filter = rares();

		assertEquals("i1", Instances.link(filter, Arrays.asList("price", "min"), "worth-100k.json", 1));
		assertEquals("i2", Instances.link(filter, Arrays.asList("big"), "other.json", 3));

		assertEquals("{\"template\":\"worth-100k.json\",\"instance\":\"i1\",\"node\":\"min\",\"version\":1}", link(filter, "min"));
		assertEquals("{\"template\":\"other.json\",\"instance\":\"i2\",\"node\":\"big\",\"version\":3}", link(filter, "big"));
		assertEquals(null, link(filter, "and"));
	}

	@Test
	public void aTemplateHoldsNoLinkOfALinkedNodeInTheSelection()
	{
		JsonObject filter = rares();
		Instances.link(filter, Arrays.asList("price"), "old.json", 2);

		JsonObject template = Instances.template(filter, Arrays.asList("price"), "Price");

		assertEquals(json("{'id':'price','type':'item.gePrice','x':0,'y':0}"), template.getAsJsonArray("nodes").get(0));
	}

	@Test
	public void aSelectionBecomesATemplateWithItsInnerWiresAndPlacesFromTheTopLeftNode()
	{
		JsonObject template = Instances.template(rares(), Arrays.asList("price", "min", "big"), "Worth 100k+");

		assertEquals(json("{'format':1,'name':'Worth 100k+','version':1,'nodes':["
			+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
			+ "{'id':'min','type':'number','value':100000,'x':0,'y':120},"
			+ "{'id':'big','type':'compare.greater','x':216,'y':40}],"
			+ "'connections':["
			+ "{'from':'price.out','to':'big.left'},"
			+ "{'from':'min.out','to':'big.right'}]}"), template);
	}
}
