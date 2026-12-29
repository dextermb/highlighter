package com.dextermb.highlighter.template;

import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class TemplateLoaderTest
{
	private final TemplateLoader loader = new TemplateLoader(new Gson());

	private static String json(String text)
	{
		return text.replace('\'', '"');
	}

	private static final String WORTH = json("{'format':1,'name':'Worth 100k+','version':4,'nodes':["
		+ "{'id':'price','type':'item.gePrice','x':0,'y':0},"
		+ "{'id':'min','type':'number','value':250000,'x':0,'y':120},"
		+ "{'id':'big','type':'compare.greater','x':216,'y':40}],"
		+ "'connections':[{'from':'price.out','to':'big.left'},{'from':'min.out','to':'big.right'}]}");

	@Test
	public void aTemplateWithNoNameAndNoPositiveVersionGivesAnErrorForEach()
	{
		TemplateLoad load = loader.load(json("{'version':0,'nodes':[],'connections':[]}"));

		assertEquals(Arrays.asList("The template has no 'name'", "The template has a 'version' that is not a whole number above 0"), load.getErrors());
	}

	@Test
	public void theNodesAndWiresOfATemplateHaveTheChecksOfAFilter()
	{
		TemplateLoad load = loader.load(json("{'name':'Bad','version':1,'nodes':["
			+ "{'id':'odd','type':'item.nothing'},"
			+ "{'id':'qty','type':'item.quantity'},"
			+ "{'id':'has','type':'text.contains'}],"
			+ "'connections':[{'from':'qty.out','to':'has.text'}]}"));

		assertEquals(Arrays.asList("Node 'odd' has an unknown type 'item.nothing'", "Wire into 'has.text' does not fit an input of that node"), load.getErrors());
	}

	@Test
	public void aTemplateCannotHoldALinkedNode()
	{
		TemplateLoad load = loader.load(json("{'name':'Nested','version':1,'nodes':["
			+ "{'id':'qty','type':'item.quantity','link':{'template':'other.json','instance':'i1','node':'qty','version':1}}],"
			+ "'connections':[]}"));

		assertEquals(Collections.singletonList("Node 'qty' is part of an instance of another template, and a template cannot hold an instance"), load.getErrors());
	}

	@Test
	public void aGoodTemplateLoadsWithItsNameItsVersionAndNoErrors()
	{
		TemplateLoad load = loader.load(WORTH);

		assertEquals("Worth 100k+", load.getName());
		assertEquals(4, load.getVersion());
		assertEquals(3, load.getNodes());
		assertEquals(Collections.emptyList(), load.getErrors());
	}
}
