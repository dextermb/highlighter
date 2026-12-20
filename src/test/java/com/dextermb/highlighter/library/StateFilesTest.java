package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.FilterState;
import com.dextermb.highlighter.filter.SavedStates;
import com.dextermb.highlighter.filter.StateCodec;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class StateFilesTest
{
	private static final String SAVED = "{\"format\":1,\"counters\":{\"seen\":3},\"variables\":{\"last\":5}}";

	private final MemoryStore store = new MemoryStore();
	private final StateCodec codec = new StateCodec(new Gson());
	private final StateFiles files = new StateFiles(store, codec);

	@Test
	public void theStateOfAnAccountLoadsAsItWasSaved() throws Exception
	{
		files.save(new SavedStates("$rsprofile--1", Collections.singletonMap("runes.json", codec.read(SAVED))));
		Map<String, FilterState> loaded = files.load("$rsprofile--1");

		assertEquals(SAVED, codec.write(loaded.get("runes.json")));
	}

	@Test
	public void eachAccountHasItsOwnState() throws Exception
	{
		files.save(new SavedStates("one", Collections.singletonMap("runes.json", codec.read(SAVED))));

		assertTrue(files.load("two").isEmpty());
	}

	@Test
	public void aDeleteRemovesTheStateOfOneFilterInEachAccount() throws Exception
	{
		store.put("state/one/runes.json", SAVED);
		store.put("state/one/clues.json", SAVED);
		store.put("state/two/runes.json", SAVED);

		files.delete("runes.json");

		assertEquals(Collections.singleton("clues.json"), files.load("one").keySet());
		assertTrue(files.load("two").isEmpty());
	}
}
