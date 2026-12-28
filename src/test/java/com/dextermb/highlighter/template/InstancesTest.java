package com.dextermb.highlighter.template;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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

	private JsonObject worth(int version, int min)
	{
		return json("{'format':1,'name':'Worth 100k+','version':" + version + ",'nodes':["
			+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
			+ "{'id':'min','type':'number','value':" + min + ",'x':0,'y':120},"
			+ "{'id':'big','type':'compare.greater','x':216,'y':40}],"
			+ "'connections':[{'from':'price.out','to':'big.left'},{'from':'min.out','to':'big.right'}]}");
	}

	private JsonObject node(JsonObject filter, String id)
	{
		for (JsonObject node : Instances.objects(filter, "nodes"))
		{
			if (Instances.text(node, "id").equals(id))
			{
				return node;
			}
		}
		return null;
	}

	private String wires(JsonObject filter)
	{
		StringBuilder text = new StringBuilder();
		for (JsonObject wire : Instances.objects(filter, "connections"))
		{
			text.append(Instances.text(wire, "from")).append(">").append(Instances.text(wire, "to")).append(" ");
		}
		return text.toString().trim();
	}

	@Test
	public void anInsertGivesNewIdsTheInnerWiresAPlaceFromThePointAndALinkOnEachNode()
	{
		JsonObject filter = rares();

		Instance instance = Instances.insert(filter, "worth-100k.json", worth(3, 250000), 300, 400);

		assertEquals("i1", instance.getId());
		assertEquals("worth-100k.json", instance.getTemplate());
		assertEquals(3, instance.getVersion());
		assertEquals(Arrays.asList("gePrice", "number", "greater"), instance.getNodes());
		assertEquals(json("{'id':'number','type':'number','value':250000,'x':300,'y':520,"
			+ "'link':{'template':'worth-100k.json','instance':'i1','node':'min','version':3}}"), node(filter, "number"));
		assertEquals("price.out>big.left min.out>big.right big.out>and.a gePrice.out>greater.left number.out>greater.right", wires(filter));
		assertEquals(Arrays.asList("i1"), new java.util.ArrayList<>(Instances.instances(filter).keySet()));
	}

	@Test
	public void aDecoupleRemovesTheLinkOfOneInstanceAndKeepsItsNodesAndWires()
	{
		JsonObject filter = rares();
		Instances.insert(filter, "worth-100k.json", worth(3, 250000), 300, 400);
		Instances.insert(filter, "worth-100k.json", worth(3, 250000), 600, 400);
		String before = wires(filter);

		Instances.decouple(filter, "i1");

		assertEquals(json("{'id':'number','type':'number','value':250000,'x':300,'y':520}"), node(filter, "number"));
		assertEquals(before, wires(filter));
		assertEquals(Arrays.asList("i2"), new java.util.ArrayList<>(Instances.instances(filter).keySet()));
	}

	private void move(JsonObject filter, String id, int x, int y)
	{
		node(filter, id).addProperty("x", x);
		node(filter, id).addProperty("y", y);
	}

	private void connect(JsonObject filter, String from, String to)
	{
		Instances.array(filter, "connections").add(json("{'from':'" + from + "','to':'" + to + "'}"));
	}

	@Test
	public void anUpdateCopiesTheSettingsAndKeepsEachIdPlaceAndOutsideWire()
	{
		JsonObject filter = rares();
		Instances.insert(filter, "worth-100k.json", worth(3, 250000), 300, 400);
		move(filter, "number", 50, 50);
		connect(filter, "greater.out", "and.b");

		List<DroppedWire> dropped = Instances.update(filter, "i1", worth(4, 500000));

		assertEquals(Collections.emptyList(), dropped);
		assertEquals(json("{'id':'number','type':'number','value':500000,'x':50,'y':50,"
			+ "'link':{'template':'worth-100k.json','instance':'i1','node':'min','version':4}}"), node(filter, "number"));
		assertEquals("price.out>big.left min.out>big.right big.out>and.a greater.out>and.b gePrice.out>greater.left number.out>greater.right", wires(filter));
		assertEquals(4, Instances.instances(filter).get("i1").getVersion());
	}

	@Test
	public void anUpdateAddsANewNodeFromTheTopLeftOfTheInstanceAndRemovesAGoneNodeWithItsWires()
	{
		JsonObject filter = rares();
		Instances.insert(filter, "worth-100k.json", worth(3, 250000), 300, 400);
		connect(filter, "gePrice.out", "and.b");
		JsonObject next = json("{'format':1,'name':'Worth 100k+','version':5,'nodes':["
			+ "{'id':'min','type':'number','value':250000,'x':0,'y':120},"
			+ "{'id':'big','type':'compare.greater','x':216,'y':40},"
			+ "{'id':'qty','type':'item.quantity','x':0,'y':240}],"
			+ "'connections':[{'from':'min.out','to':'big.right'},{'from':'qty.out','to':'big.left'}]}");

		List<DroppedWire> dropped = Instances.update(filter, "i1", next);

		assertEquals(Collections.singletonList(new DroppedWire("gePrice", "and", "b")), dropped);
		assertEquals(null, node(filter, "gePrice"));
		assertEquals(json("{'id':'quantity','type':'item.quantity','x':300,'y':640,"
			+ "'link':{'template':'worth-100k.json','instance':'i1','node':'qty','version':5}}"), node(filter, "quantity"));
		assertEquals("price.out>big.left min.out>big.right big.out>and.a number.out>greater.right quantity.out>greater.left", wires(filter));
	}

	private JsonObject half(int version)
	{
		return json("{'format':1,'name':'Half','version':" + version + ",'nodes':["
			+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
			+ "{'id':'big','type':'compare.greater','x':216,'y':40}],"
			+ "'connections':[{'from':'price.out','to':'big.left'}]}");
	}

	@Test
	public void anOutsideWireIntoAnInputThatTheTemplateNowWiresGoesAway()
	{
		JsonObject filter = rares();
		Instances.insert(filter, "half.json", half(1), 300, 400);
		connect(filter, "min.out", "greater.right");
		JsonObject next = worth(2, 1);

		List<DroppedWire> dropped = Instances.update(filter, "i1", next);

		assertEquals(Collections.singletonList(new DroppedWire("min", "greater", "right")), dropped);
		assertEquals("price.out>big.left min.out>big.right big.out>and.a gePrice.out>greater.left number.out>greater.right", wires(filter));
	}

	@Test
	public void anOutsideWireWhoseTypeNoLongerFitsGoesAway()
	{
		JsonObject filter = rares();
		Instances.insert(filter, "half.json", half(1), 300, 400);
		connect(filter, "greater.out", "and.b");
		JsonObject next = json("{'format':1,'name':'Half','version':2,'nodes':["
			+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
			+ "{'id':'big','type':'math.add','x':216,'y':40}],"
			+ "'connections':[{'from':'price.out','to':'big.left'}]}");

		List<DroppedWire> dropped = Instances.update(filter, "i1", next);

		assertEquals(Collections.singletonList(new DroppedWire("greater", "and", "b")), dropped);
	}

	@Test
	public void anOutsideWireThatMakesACycleWithTheNewInnerWiresGoesAway()
	{
		JsonObject filter = rares();
		JsonObject apart = json("{'format':1,'name':'Sums','version':1,'nodes':["
			+ "{'id':'first','type':'math.add','x':0,'y':0},"
			+ "{'id':'second','type':'math.add','x':216,'y':0}],'connections':[]}");
		Instances.insert(filter, "sums.json", apart, 300, 400);
		Instances.array(filter, "nodes").add(json("{'id':'times','type':'math.multiply','x':600,'y':400}"));
		connect(filter, "add-2.out", "times.left");
		connect(filter, "times.out", "add.left");
		JsonObject joined = apart.deepCopy();
		joined.addProperty("version", 2);
		joined.add("connections", json("{'list':[{'from':'first.out','to':'second.left'}]}").get("list"));

		List<DroppedWire> dropped = Instances.update(filter, "i1", joined);

		assertEquals(Collections.singletonList(new DroppedWire("times", "add", "left")), dropped);
		assertEquals("price.out>big.left min.out>big.right big.out>and.a add-2.out>times.left add.out>add-2.left", wires(filter));
	}

	@Test
	public void aDroppedWireIntoAGrowingNodeClosesTheGapInItsLetterPorts()
	{
		JsonObject filter = rares();
		Instances.insert(filter, "half.json", half(1), 300, 400);
		connect(filter, "greater.out", "and.b");
		connect(filter, "big.out", "and.c");
		JsonObject next = json("{'format':1,'name':'Half','version':2,'nodes':["
			+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
			+ "{'id':'big','type':'math.add','x':216,'y':40}],"
			+ "'connections':[{'from':'price.out','to':'big.left'}]}");

		Instances.update(filter, "i1", next);

		assertEquals("price.out>big.left min.out>big.right big.out>and.a big.out>and.b gePrice.out>greater.left", wires(filter));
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
