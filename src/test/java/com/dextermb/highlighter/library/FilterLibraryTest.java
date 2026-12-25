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

	private static List<String> files(LibraryGroup group)
	{
		List<String> files = new java.util.ArrayList<>();
		group.getEntries().forEach(entry -> files.add(entry.getFile()));
		return files;
	}

	@Test
	public void anOrderFileWithNoGroupsLoadsAsOneGroupNamedFilters()
	{
		store.put("filters/a.json", filter("A"));
		store.put("filters/b.json", filter("B"));
		store.put("filters/c.json", filter("C"));
		store.put("order.json", ("{'format': 1, 'filters': ["
			+ "{'file': 'c.json', 'enabled': true}, {'file': 'a.json', 'enabled': false}"
			+ "]}").replace('\'', '"'));

		library.poll();

		List<LibraryGroup> groups = library.groups();
		assertEquals(1, groups.size());
		assertEquals("Filters", groups.get(0).getName());
		assertFalse(groups.get(0).isCollapsed());
		assertEquals(java.util.Arrays.asList("c.json", "a.json", "b.json"), files(groups.get(0)));
	}

	@Test
	public void anOrderFileWithGroupsLoadsEachGroupAndANewFileGoesToTheLastGroup()
	{
		store.put("filters/a.json", filter("A"));
		store.put("filters/b.json", filter("B"));
		store.put("filters/c.json", filter("C"));
		store.put("order.json", ("{'format': 2, 'groups': ["
			+ "{'name': 'foo bar', 'collapsed': true, 'filters': [{'file': 'b.json', 'enabled': false}]},"
			+ "{'name': 'Rares', 'filters': [{'file': 'a.json', 'enabled': true}]}"
			+ "]}").replace('\'', '"'));

		library.poll();

		List<LibraryGroup> groups = library.groups();
		assertEquals(2, groups.size());
		assertEquals("foo bar", groups.get(0).getName());
		assertTrue(groups.get(0).isCollapsed());
		assertEquals(java.util.Collections.singletonList("b.json"), files(groups.get(0)));
		assertFalse(groups.get(0).getEntries().get(0).isEnabled());
		assertEquals("Rares", groups.get(1).getName());
		assertFalse(groups.get(1).isCollapsed());
		assertEquals(java.util.Arrays.asList("a.json", "c.json"), files(groups.get(1)));
	}

	@Test
	public void aWriteOfOrderJsonKeepsTheGroups() throws Exception
	{
		store.put("filters/a.json", filter("A"));
		store.put("filters/b.json", filter("B"));
		store.put("order.json", ("{'format': 2, 'groups': ["
			+ "{'name': 'foo bar', 'collapsed': true, 'filters': [{'file': 'b.json', 'enabled': true}]},"
			+ "{'name': 'Rares', 'filters': [{'file': 'a.json', 'enabled': true}]}"
			+ "]}").replace('\'', '"'));
		library.poll();

		library.setEnabled("a.json", false);

		FilterLibrary reread = new FilterLibrary(store, new FilterLoader(new Gson()), new Gson());
		reread.poll();
		List<LibraryGroup> groups = reread.groups();
		assertEquals(2, groups.size());
		assertEquals("foo bar", groups.get(0).getName());
		assertTrue(groups.get(0).isCollapsed());
		assertEquals(java.util.Collections.singletonList("b.json"), files(groups.get(0)));
		assertEquals("Rares", groups.get(1).getName());
		assertEquals(java.util.Collections.singletonList("a.json"), files(groups.get(1)));
		assertFalse(groups.get(1).getEntries().get(0).isEnabled());
	}

	@Test
	public void aGroupWithNoNameOrATakenNameGetsAFreeName()
	{
		store.put("order.json", ("{'format': 2, 'groups': ["
			+ "{'name': 'Rares', 'filters': []}, {'filters': []}, {'name': 'rares', 'filters': []}, {'name': '  ', 'filters': []}"
			+ "]}").replace('\'', '"'));

		library.poll();

		List<String> names = new java.util.ArrayList<>();
		library.groups().forEach(group -> names.add(group.getName()));
		assertEquals(java.util.Arrays.asList("Rares", "Group", "Group 2", "Group 3"), names);
	}

	@Test
	public void aFileInTwoGroupsStaysInTheFirstGroupOnly()
	{
		store.put("filters/a.json", filter("A"));
		store.put("filters/b.json", filter("B"));
		store.put("order.json", ("{'format': 2, 'groups': ["
			+ "{'name': 'One', 'filters': [{'file': 'a.json'}]},"
			+ "{'name': 'Two', 'filters': [{'file': 'a.json'}, {'file': 'b.json'}]}"
			+ "]}").replace('\'', '"'));

		library.poll();

		assertEquals(java.util.Collections.singletonList("a.json"), files(library.groups().get(0)));
		assertEquals(java.util.Collections.singletonList("b.json"), files(library.groups().get(1)));
	}

	private List<String> groupNames(FilterLibrary from)
	{
		List<String> names = new java.util.ArrayList<>();
		from.groups().forEach(group -> names.add(group.getName()));
		return names;
	}

	@Test
	public void aNewGroupGoesToTheBottomWithAFreeNameAndIsWritten() throws Exception
	{
		store.put("filters/a.json", filter("A"));
		library.poll();

		assertEquals("New group", library.newGroup());
		assertEquals("New group 2", library.newGroup());

		assertEquals(java.util.Arrays.asList("Filters", "New group", "New group 2"), groupNames(library));
		assertTrue(library.groups().get(1).getEntries().isEmpty());
		FilterLibrary reread = new FilterLibrary(store, new FilterLoader(new Gson()), new Gson());
		reread.poll();
		assertEquals(java.util.Arrays.asList("Filters", "New group", "New group 2"), groupNames(reread));
	}

	@Test
	public void aRenameChangesTheNameAndIsWritten() throws Exception
	{
		library.poll();
		library.newGroup();

		assertNull(library.renameGroup("New group", "  foo bar "));

		assertEquals(java.util.Arrays.asList("Filters", "foo bar"), groupNames(library));
		FilterLibrary reread = new FilterLibrary(store, new FilterLoader(new Gson()), new Gson());
		reread.poll();
		assertEquals(java.util.Arrays.asList("Filters", "foo bar"), groupNames(reread));
	}

	@Test
	public void aRenameToABadNameGivesTheReasonAndKeepsTheOldName() throws Exception
	{
		library.poll();
		library.newGroup();

		assertEquals("A group with this name exists.", library.renameGroup("New group", "FILTERS"));
		assertEquals(java.util.Arrays.asList("Filters", "New group"), groupNames(library));

		assertNull(library.renameGroup("New group", "NEW GROUP"));
		assertEquals(java.util.Arrays.asList("Filters", "NEW GROUP"), groupNames(library));
	}

	@Test
	public void aGroupMovesWithItsFiltersAndStaysInsideTheList() throws Exception
	{
		store.put("filters/a.json", filter("A"));
		library.poll();
		library.newGroup();
		library.newGroup();

		library.moveGroup("Filters", 1);
		library.moveGroup("New group", -1);
		library.moveGroup("New group 2", 1);

		assertEquals(java.util.Arrays.asList("New group", "Filters", "New group 2"), groupNames(library));
		assertEquals(java.util.Collections.singletonList("a.json"), files(library.groups().get(1)));
		FilterLibrary reread = new FilterLibrary(store, new FilterLoader(new Gson()), new Gson());
		reread.poll();
		assertEquals(java.util.Arrays.asList("New group", "Filters", "New group 2"), groupNames(reread));
	}

	private void threeGroups()
	{
		store.put("filters/a.json", filter("A"));
		store.put("filters/b.json", filter("B"));
		store.put("filters/c.json", filter("C"));
		store.put("filters/d.json", filter("D"));
		store.put("order.json", ("{'format': 2, 'groups': ["
			+ "{'name': 'One', 'filters': [{'file': 'a.json'}]},"
			+ "{'name': 'Two', 'filters': [{'file': 'b.json'}, {'file': 'c.json'}]},"
			+ "{'name': 'Three', 'filters': [{'file': 'd.json'}]}"
			+ "]}").replace('\'', '"'));
		library.poll();
	}

	@Test
	public void aDeletedGroupMovesItsFiltersToTheBottomOfTheGroupAbove() throws Exception
	{
		threeGroups();

		library.deleteGroup("Two");

		assertEquals(java.util.Arrays.asList("One", "Three"), groupNames(library));
		assertEquals(java.util.Arrays.asList("a.json", "b.json", "c.json"), files(library.groups().get(0)));
		assertEquals("filters stay in the folder", filter("B"), store.get("filters/b.json"));
		FilterLibrary reread = new FilterLibrary(store, new FilterLoader(new Gson()), new Gson());
		reread.poll();
		assertEquals(java.util.Arrays.asList("One", "Three"), groupNames(reread));
	}

	@Test
	public void aDeletedFirstGroupMovesItsFiltersToTheTopOfTheGroupBelow() throws Exception
	{
		threeGroups();

		library.deleteGroup("One");

		assertEquals(java.util.Arrays.asList("Two", "Three"), groupNames(library));
		assertEquals(java.util.Arrays.asList("a.json", "b.json", "c.json"), files(library.groups().get(0)));
	}

	@Test
	public void theLastGroupCannotBeDeleted() throws Exception
	{
		store.put("filters/a.json", filter("A"));
		library.poll();

		library.deleteGroup("Filters");

		assertEquals(java.util.Collections.singletonList("Filters"), groupNames(library));
		assertEquals(java.util.Collections.singletonList("a.json"), files(library.groups().get(0)));
	}

	@Test
	public void aCollapsedGroupIsWrittenAndItsFiltersStillRun() throws Exception
	{
		store.put("filters/a.json", filter("A"));
		library.poll();

		library.setCollapsed("Filters", true);

		FilterLibrary reread = new FilterLibrary(store, new FilterLoader(new Gson()), new Gson());
		reread.poll();
		assertTrue(reread.groups().get(0).isCollapsed());
		assertEquals(1, reread.enabledFilters().size());
	}

	@Test
	public void aFilterMovesToAPlaceInAnotherGroup() throws Exception
	{
		threeGroups();

		library.moveFilter("a.json", "Two", 1);
		library.moveFilter("d.json", "One", 0);

		assertEquals(java.util.Collections.singletonList("d.json"), files(library.groups().get(0)));
		assertEquals(java.util.Arrays.asList("b.json", "a.json", "c.json"), files(library.groups().get(1)));
		assertTrue(library.groups().get(2).getEntries().isEmpty());
		FilterLibrary reread = new FilterLibrary(store, new FilterLoader(new Gson()), new Gson());
		reread.poll();
		assertEquals(java.util.Arrays.asList("b.json", "a.json", "c.json"), files(reread.groups().get(1)));
	}

	@Test
	public void theEnabledGroupsHoldOnlyTheFiltersThatAreOn() throws Exception
	{
		threeGroups();
		library.setEnabled("b.json", false);

		List<com.dextermb.highlighter.filter.FilterGroup> groups = library.enabledGroups();

		assertEquals(3, groups.size());
		assertEquals("Two", groups.get(1).getName());
		assertEquals(1, groups.get(1).getFilters().size());
		assertEquals("C", groups.get(1).getFilters().get(0).getName());
	}

	@Test
	public void eachGroupRowShowsTheNameTheCollapsedStateAndTheRows() throws Exception
	{
		threeGroups();
		library.setCollapsed("Two", true);

		GroupRow row = GroupRow.of(library.groups().get(1));

		assertEquals("Two", row.getName());
		assertTrue(row.isCollapsed());
		assertEquals(java.util.Arrays.asList(new LibraryRow("b.json", "B", true, "pass", null), new LibraryRow("c.json", "C", true, "pass", null)),
			row.getRows());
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
