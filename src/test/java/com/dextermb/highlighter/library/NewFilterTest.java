package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.LoadResult;
import com.google.gson.Gson;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class NewFilterTest
{
	@Test
	public void aNewFilterLoadsWithNoErrorsAndKeepsItsName()
	{
		LoadResult result = new FilterLoader(new Gson()).load(NewFilter.json(new Gson(), "My \"best\" loot"));

		assertTrue(result.getErrors().toString(), result.getErrors().isEmpty());
		assertEquals("My \"best\" loot", result.getFilter().getName());
	}
}
