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
		files.save(new SavedWear("$rsprofile--1", Collections.singletonMap("DHAROK_BODY", 17)));

		assertEquals(Collections.singletonMap("DHAROK_BODY", 17), files.load("$rsprofile--1"));
	}

	@Test
	public void eachAccountHasItsOwnFile() throws Exception
	{
		files.save(new SavedWear("one", Collections.singletonMap("DHAROK_BODY", 17)));

		assertTrue(files.load("two").isEmpty());
	}

	@Test
	public void aDamagedFileGivesNoPoints() throws Exception
	{
		store.put("wear/one.json", "{not json");
		store.put("wear/two.json", "{\"format\":1,\"points\":{\"DHAROK_BODY\":\"many\"}}");

		assertTrue(files.load("one").isEmpty());
		assertTrue(files.load("two").isEmpty());
	}
}
