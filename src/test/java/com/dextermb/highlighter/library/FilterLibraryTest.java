package com.dextermb.highlighter.library;

import com.dextermb.highlighter.filter.FilterLoader;
import com.google.gson.Gson;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class FilterLibraryTest
{
	private final MemoryStore store = new MemoryStore();
	private final FilterLibrary library = new FilterLibrary(store, new FilterLoader(new Gson()), new Gson());

	private static String filter(String name)
	{
		return ("{'format': 1, 'name': '" + name + "', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'name', 'type': 'item.name'}, {'id': 'match', 'type': 'text.wildcard', 'pattern': '*'}],"
			+ "'connections': [{'from': 'name.out', 'to': 'match.text'}]}").replace('\'', '"');
	}

	@Test
	public void aPollLoadsANewFilterFileAtTheBottomAndTurnsItOn()
	{
		store.put("filters/runes.json", filter("Runes"));

		assertTrue(library.poll());

		List<LibraryEntry> entries = library.entries();
		assertEquals(1, entries.size());
		assertEquals("runes.json", entries.get(0).getFile());
		assertTrue(entries.get(0).isEnabled());
		assertEquals(1, library.enabledFilters().size());
	}

	private List<String> files()
	{
		List<String> files = new java.util.ArrayList<>();
		library.entries().forEach(entry -> files.add(entry.getFile()));
		return files;
	}

	@Test
	public void orderJsonSetsTheOrderAndWhichFiltersAreOn()
	{
		store.put("filters/a.json", filter("A"));
		store.put("filters/b.json", filter("B"));
		store.put("filters/c.json", filter("C"));
		store.put("order.json", ("{'format': 1, 'filters': ["
			+ "{'file': 'c.json', 'enabled': true}, {'file': 'gone.json', 'enabled': true}, {'file': 'a.json', 'enabled': false}"
			+ "]}").replace('\'', '"'));

		library.poll();

		assertEquals(java.util.Arrays.asList("c.json", "a.json", "b.json"), files());
		assertTrue(library.entries().get(0).isEnabled());
		assertFalse(library.entries().get(1).isEnabled());
		assertTrue(library.entries().get(2).isEnabled());
		assertEquals(2, library.enabledFilters().size());
	}

	@Test
	public void aChangedFileLoadsAgain()
	{
		store.put("filters/runes.json", filter("Runes"));
		library.poll();
		com.dextermb.highlighter.filter.Filter first = library.enabledFilters().get(0);

		store.put("filters/runes.json", filter("Runes again"));

		assertTrue(library.poll());
		assertTrue(library.enabledFilters().get(0) != first);
	}

	@Test
	public void aPollWithNoChangeReportsNoChange()
	{
		store.put("filters/runes.json", filter("Runes"));
		library.poll();

		assertFalse(library.poll());
	}

	@Test
	public void aBadChangeKeepsTheLastGoodVersionAndShowsTheError()
	{
		store.put("filters/runes.json", filter("Runes"));
		library.poll();
		com.dextermb.highlighter.filter.Filter good = library.enabledFilters().get(0);

		store.put("filters/runes.json", "{ not json");
		library.poll();

		assertEquals(java.util.Collections.singletonList(good), library.enabledFilters());
		assertFalse(library.entries().get(0).getErrors().isEmpty());
	}

	@Test
	public void aBadNewFileShowsItsErrorAndDoesNotRun()
	{
		store.put("filters/broken.json", "{ not json");
		store.put("filters/runes.json", filter("Runes"));

		library.poll();

		assertEquals(1, library.enabledFilters().size());
		assertEquals("broken.json", library.entries().get(0).getFile());
		assertFalse(library.entries().get(0).getErrors().isEmpty());
	}

	@Test
	public void aMissingFileRemovesTheFilter()
	{
		store.put("filters/runes.json", filter("Runes"));
		store.put("filters/junk.json", filter("Junk"));
		library.poll();

		store.remove("filters/junk.json");

		assertTrue(library.poll());
		assertEquals(java.util.Collections.singletonList("runes.json"), files());
		assertEquals(1, library.enabledFilters().size());
	}

	@Test
	public void aNewOrderAndAToggleWriteOrderJsonAndThePollIgnoresThatWrite() throws Exception
	{
		store.put("filters/a.json", filter("A"));
		store.put("filters/b.json", filter("B"));
		library.poll();

		library.setOrder(java.util.Arrays.asList("b.json", "a.json"));
		library.setEnabled("a.json", false);

		assertEquals(java.util.Arrays.asList("b.json", "a.json"), files());
		assertFalse(library.entries().get(1).isEnabled());
		assertEquals(java.util.Arrays.asList(new OrderEntry("b.json", true), new OrderEntry("a.json", false)),
			OrderFile.read(new Gson(), store.get("order.json")));
		assertFalse(library.poll());
	}

	@Test
	public void aSaveWritesTheFileLoadsItAtOnceAndThePollIgnoresThatWrite() throws Exception
	{
		store.put("filters/a.json", filter("A"));
		library.poll();

		List<String> errors = library.save("new.json", filter("New"));

		assertTrue(errors.isEmpty());
		assertEquals(filter("New"), store.get("filters/new.json"));
		assertEquals(java.util.Arrays.asList("a.json", "new.json"), files());
		assertEquals(2, library.enabledFilters().size());
		assertFalse(library.poll());
	}

	@Test
	public void eachRowShowsTheNameTheFlowAndTheFirstError()
	{
		store.put("filters/a.json", filter("Runes"));
		store.put("filters/b.json", filter("Junk").replace("\"pass\"", "\"stop\""));
		store.put("filters/c.json", "{ not json");
		library.poll();

		List<LibraryRow> rows = new java.util.ArrayList<>();
		library.entries().forEach(entry -> rows.add(LibraryRow.of(entry)));

		assertEquals(new LibraryRow("a.json", "Runes", true, "pass", null), rows.get(0));
		assertEquals(new LibraryRow("b.json", "Junk", true, "stop", null), rows.get(1));
		assertEquals("c.json", rows.get(2).getTitle());
		assertEquals("error", rows.get(2).getFlow());
		assertTrue(rows.get(2).getError(), rows.get(2).getError().contains("JSON"));
	}

	@Test
	public void aMoveChangesThePlaceOfOneFilterAndStaysInsideTheList() throws Exception
	{
		store.put("filters/a.json", filter("A"));
		store.put("filters/b.json", filter("B"));
		store.put("filters/c.json", filter("C"));
		library.poll();

		library.move("c.json", -1);
		assertEquals(java.util.Arrays.asList("a.json", "c.json", "b.json"), files());

		library.move("a.json", -1);
		library.move("b.json", 1);
		assertEquals(java.util.Arrays.asList("a.json", "c.json", "b.json"), files());
	}

	@Test
	public void aDeletedFilterLeavesTheFolderTheListAndOrderJson() throws Exception
	{
		store.put("filters/runes.json", filter("Runes"));
		store.put("filters/clues.json", filter("Clues"));
		library.poll();

		library.delete("runes.json");

		assertEquals(null, store.get("filters/runes.json"));
		assertEquals(java.util.Collections.singletonList("clues.json"), files());
		assertEquals(1, library.enabledFilters().size());
		assertFalse(store.get("order.json").contains("runes.json"));
		assertFalse(library.poll());
		assertEquals(java.util.Collections.singletonList("clues.json"), files());
	}

	@Test
	public void aSaveThatCannotWriteTheFileFailsAndAddsNoFilter()
	{
		store.failWrites("Disk full");

		SaveResult result = library.trySave("runes.json", filter("Runes"));

		assertEquals("Not saved. The file cannot be written: Disk full. Your changes are still in the editor.", result.message());
		assertTrue(library.entries().isEmpty());
		assertNull(store.get("order.json"));
	}

	@Test
	public void aSaveThatWritesTheFileAddsTheFilterWithNoMessage()
	{
		SaveResult result = library.trySave("runes.json", filter("Runes"));

		assertNull(result.message());
		assertEquals(filter("Runes"), store.get("filters/runes.json"));
		assertEquals(1, library.enabledFilters().size());
	}
}
