package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class FilterLoaderTest
{
	private final FilterLoader loader = new FilterLoader(new Gson());

	@Test
	public void anUnknownNodeTypeGivesAnErrorThatNamesTheNode()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Sparkles\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"shiny\", \"type\": \"style.sparkle\"}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("shiny"));
		assertTrue(error, error.contains("style.sparkle"));
	}
}
