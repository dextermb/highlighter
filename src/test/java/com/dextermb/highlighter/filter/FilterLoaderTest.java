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

	@Test
	public void aGraphWithACycleGivesAnError()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Loop\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"first\",  \"type\": \"logic.and\"},"
			+ "  {\"id\": \"second\", \"type\": \"logic.and\"},"
			+ "  {\"id\": \"style\",  \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"first.out\",  \"to\": \"second.a\"},"
			+ "  {\"from\": \"second.out\", \"to\": \"first.a\"},"
			+ "  {\"from\": \"first.out\",  \"to\": \"style.when\"}"
			+ "]}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("cycle"));
		assertTrue(error, error.contains("first"));
	}

	@Test
	public void aWireFromAnOutputThatTheNodeDoesNotHaveGivesAnError()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad port\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
			+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"*\"}"
			+ "],"
			+ "\"connections\": [{\"from\": \"name.colour\", \"to\": \"match.text\"}]}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("name.colour"));
	}

	@Test
	public void aWireFromANumberIntoATextInputGivesAnError()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad type\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"qty\",   \"type\": \"item.quantity\"},"
			+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"*\"}"
			+ "],"
			+ "\"connections\": [{\"from\": \"qty.out\", \"to\": \"match.text\"}]}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("match.text"));
	}
}
