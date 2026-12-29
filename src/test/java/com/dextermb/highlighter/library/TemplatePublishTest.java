package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.template.Instances;
import com.dextermb.highlighter.template.TemplateUpdates;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Before;
import org.junit.Test;

public class TemplatePublishTest
{
	private final Gson gson = new Gson();
	private final MemoryStore store = new MemoryStore();
	private final FilterLibrary filters = new FilterLibrary(store, new FilterLoader(gson), gson);
	private final TemplateLibrary templates = new TemplateLibrary(store, gson);
	private final TemplatePublish publish = new TemplatePublish(store, filters, templates, new FilterLoader(gson), gson);
	private String worth;

	private JsonObject json(String text)
	{
		return gson.fromJson(text.replace('\'', '"'), JsonObject.class);
	}

	private JsonObject template(int min)
	{
		return json("{'format':1,'name':'Worth','version':1,'nodes':["
			+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
			+ "{'id':'min','type':'number','value':" + min + ",'x':0,'y':120},"
			+ "{'id':'big','type':'compare.greater','x':216,'y':40}],"
			+ "'connections':[{'from':'price.out','to':'big.left'},{'from':'min.out','to':'big.right'}]}");
	}

	private void filter(String file, int instances, boolean broken)
	{
		JsonObject filter = json("{'format':1,'name':'" + file + "','flow':'pass','stateScope':'logout','nodes':[],'connections':[]}");
		for (int i = 0; i < instances; i++)
		{
			Instances.insert(filter, worth, template(100), i * 400, 0);
		}
		if (broken)
		{
			filter.getAsJsonArray("nodes").add(json("{'id':'odd','type':'item.nothing'}"));
		}
		store.put("filters/" + file, gson.toJson(filter));
	}

	private JsonObject stored(String file)
	{
		return json(store.get("filters/" + file));
	}

	@Before
	public void setUp() throws IOException
	{
		worth = templates.create("Worth", template(100));
		filter("one.json", 1, false);
		filter("two.json", 2, false);
		filter("none.json", 0, false);
		filter("broken.json", 1, true);
		filters.poll();
	}

	@Test
	public void aPlanNamesEachFilterThatHoldsAnInstanceWithItsCount()
	{
		Map<String, Integer> expected = new LinkedHashMap<>();
		expected.put("broken.json", 1);
		expected.put("one.json", 1);
		expected.put("two.json", 2);

		assertEquals(expected, publish.plan(worth));
	}

	private int min(JsonObject filter)
	{
		for (int i = 0; i < filter.getAsJsonArray("nodes").size(); i++)
		{
			JsonObject node = filter.getAsJsonArray("nodes").get(i).getAsJsonObject();
			if (node.get("id").getAsString().equals("number"))
			{
				return node.get("value").getAsInt();
			}
		}
		return -1;
	}

	@Test
	public void aPublishWritesTheNextVersionAndUpdatesEachFilterThatIsNotSkippedAndLoads() throws IOException
	{
		String twoBefore = store.get("filters/two.json");

		Published published = publish.publish(worth, gson.toJson(template(500)), Collections.singleton("two.json"));

		assertEquals(2, json(published.getTemplate()).get("version").getAsInt());
		assertEquals(Collections.singleton("one.json"), published.getFilters().keySet());
		assertEquals(published.getFilters().get("one.json"), store.get("filters/one.json"));
		assertEquals(500, min(stored("one.json")));
		assertEquals(twoBefore, store.get("filters/two.json"));
		assertEquals(Collections.singletonList("broken.json"), published.getRefused());
		assertEquals(100, min(stored("broken.json")));
	}

	@Test
	public void aDeleteDecouplesEachInstanceThatIsNotSkippedAndThenRemovesTheTemplate() throws IOException
	{
		Map<String, String> written = publish.delete(worth, Collections.singleton("two.json"));

		assertEquals(Collections.singleton("one.json"), written.keySet());
		assertEquals(0, TemplateUpdates.count(stored("one.json"), worth));
		assertEquals(1, TemplateUpdates.count(stored("broken.json"), worth));
		assertEquals(2, TemplateUpdates.count(stored("two.json"), worth));
		assertNull(store.get("templates/" + worth));
		assertNull(templates.entry(worth));
	}

	@Test
	public void theUsageNamesEachFilterThatUsesATemplateWithItsCountOfInstances() throws IOException
	{
		String other = templates.create("Other", template(1));
		JsonObject drops = json("{'format':1,'name':'Big drops','flow':'pass','stateScope':'logout','nodes':[],'connections':[]}");
		Instances.insert(drops, worth, template(100), 0, 0);
		store.put("filters/zz-drops.json", gson.toJson(drops));

		Map<String, List<FilterUse>> usage = publish.usage();

		assertEquals(Arrays.asList(new FilterUse("zz-drops.json", "Big drops", 1), new FilterUse("broken.json", "broken.json", 1),
			new FilterUse("one.json", "one.json", 1), new FilterUse("two.json", "two.json", 2)), usage.get(worth));
		assertNull(usage.get(other));
	}
}
