package com.dextermb.highlighter.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.dextermb.highlighter.tracker.SavedWear;
import com.google.gson.Gson;
import java.util.Collections;
import org.junit.Test;

public class WearFilesTest
{
	private final MemoryStore store = new MemoryStore();
	private final WearFiles files = new WearFiles(store, new Gson());

	@Test
	public void thePointsOfAnAccountLoadAsTheyWereSaved() throws Exception
	{
		files.save(new SavedWear("$rsprofile--1", Collections.singletonMap("DHAROK_BODY", 17), Collections.emptyMap()));

		assertEquals(Collections.singletonMap("DHAROK_BODY", 17), files.load("$rsprofile--1").getPoints());
	}

	@Test
	public void eachAccountHasItsOwnFile() throws Exception
	{
		files.save(new SavedWear("one", Collections.singletonMap("DHAROK_BODY", 17), Collections.emptyMap()));

		assertTrue(files.load("two").getPoints().isEmpty());
	}

	@Test
	public void aDamagedFileGivesNoPoints() throws Exception
	{
		store.put("wear/one.json", "{not json");
		store.put("wear/two.json", "{\"format\":1,\"points\":{\"DHAROK_BODY\":\"many\"}}");

		assertTrue(files.load("one").getPoints().isEmpty());
		assertTrue(files.load("two").getPoints().isEmpty());
	}

	@Test
	public void theCountsOfAnAccountLoadAsTheyWereSaved() throws Exception
	{
		files.save(new SavedWear("one", Collections.singletonMap("DHAROK_BODY", 17),
			Collections.singletonMap("CHRONICLE", 523)));

		assertEquals(Collections.singletonMap("CHRONICLE", 523), files.load("one").getCharges());
		assertEquals(Collections.singletonMap("DHAROK_BODY", 17), files.load("one").getPoints());
	}

	@Test
	public void aFileWithOnlyPointsGivesNoCounts() throws Exception
	{
		store.put("wear/one.json", "{\"format\":1,\"points\":{\"DHAROK_BODY\":17}}");
		store.put("wear/two.json", "{\"format\":1,\"points\":{},\"charges\":{\"CHRONICLE\":\"many\"}}");

		assertTrue(files.load("one").getCharges().isEmpty());
		assertEquals(Collections.singletonMap("DHAROK_BODY", 17), files.load("one").getPoints());
		assertTrue(files.load("two").getCharges().isEmpty());
	}
}
