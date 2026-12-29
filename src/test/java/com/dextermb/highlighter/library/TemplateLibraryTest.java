package com.dextermb.highlighter.library;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class TemplateLibraryTest
{
	private final Gson gson = new Gson();
	private final MemoryStore store = new MemoryStore();
	private final TemplateLibrary library = new TemplateLibrary(store, gson);

	private static String json(String text)
	{
		return text.replace('\'', '"');
	}

	private JsonObject template(String name)
	{
		return gson.fromJson(json("{'format':1,'name':'" + name + "','version':1,'nodes':[{'id':'qty','type':'item.quantity','x':0,'y':0}],'connections':[]}"), JsonObject.class);
	}

	private List<String> files()
	{
		return library.entries().stream().map(TemplateEntry::getFile).collect(Collectors.toList());
	}

	@Test
	public void thePollFindsATemplateThatIsNewChangedOrGone()
	{
		assertFalse(library.poll());
		store.put("templates/clues.json", json("{'name':'Clues','version':2,'nodes':[],'connections':[]}"));
		store.put("templates/bad.json", "{ not json");

		assertTrue(library.poll());
		assertFalse(library.poll());
		assertEquals(Arrays.asList("bad.json", "clues.json"), files());
		assertEquals(2, library.entries().get(1).getVersion());
		assertFalse(library.entries().get(0).getErrors().isEmpty());

		store.put("templates/clues.json", json("{'name':'Clue scrolls','version':3,'nodes':[],'connections':[]}"));
		store.remove("templates/bad.json");

		assertTrue(library.poll());
		assertEquals(Collections.singletonList("clues.json"), files());
		assertEquals("Clue scrolls", library.entries().get(0).getName());
	}

	@Test
	public void aWriteOfThePluginDoesNotMakeThePollReportAChange() throws IOException
	{
		library.create("Worth", template("Draft"));

		assertFalse(library.poll());
	}

	@Test
	public void aTemplateNameHasOneToFortyCharactersAndIsUniqueWithNoCase() throws IOException
	{
		String file = library.create("Worth 100k+", template("Draft"));

		assertEquals("Type a name for the template.", library.problem("  ", null));
		assertEquals("The name can have 40 characters at most.", library.problem("x".repeat(41), null));
		assertEquals("A template with this name exists.", library.problem(" worth 100K+ ", null));
		assertEquals(null, library.problem("worth 100K+", file));
		assertEquals(null, library.problem("Big stack", null));
	}

	@Test
	public void aSaveWritesTheTemplateAtTheNextVersionAndGivesTheTextBack() throws IOException
	{
		String file = library.create("Worth", template("Draft"));
		JsonObject edited = template("Worth");
		edited.addProperty("version", 1);

		String saved = library.save(file, gson.toJson(edited));

		assertEquals(saved, store.get("templates/worth.json"));
		assertEquals(2, gson.fromJson(saved, JsonObject.class).get("version").getAsInt());
		assertEquals(2, library.entry(file).getVersion());
		assertEquals(3, gson.fromJson(library.save(file, gson.toJson(edited)), JsonObject.class).get("version").getAsInt());
	}

	@Test
	public void aRenameKeepsTheFileAndTheVersionAndARefusedNameChangesNothing() throws IOException
	{
		String file = library.create("Worth", template("Draft"));
		library.create("Big stack", template("Draft"));

		assertEquals("A template with this name exists.", library.rename(file, "big STACK"));
		assertEquals(null, library.rename(file, "Worth 100k+"));

		assertEquals("Worth 100k+", library.entry(file).getName());
		assertEquals(1, library.entry(file).getVersion());
		assertEquals("Worth 100k+", gson.fromJson(store.get("templates/worth.json"), JsonObject.class).get("name").getAsString());
	}

	@Test
	public void aDeleteRemovesTheFile() throws IOException
	{
		String file = library.create("Worth", template("Draft"));

		library.delete(file);

		assertEquals(null, store.get("templates/worth.json"));
		assertEquals(null, library.entry(file));
		assertFalse(library.poll());
	}

	@Test
	public void aNewTemplateGetsAFreeFileFromItsNameAtVersionOne() throws IOException
	{
		assertEquals("worth-100k.json", library.create("Worth 100k+", template("Draft")));
		assertEquals("worth-100k-2.json", library.create(" Worth 100k ", template("Draft")));
		assertEquals("big-stack.json", library.create("Big stack", template("Draft")));

		JsonObject written = gson.fromJson(store.get("templates/worth-100k.json"), JsonObject.class);
		assertEquals("Worth 100k+", written.get("name").getAsString());
		assertEquals(1, written.get("version").getAsInt());
		assertEquals(Arrays.asList("big-stack.json", "worth-100k-2.json", "worth-100k.json"), files());
		assertEquals("Worth 100k", library.entries().get(1).getName());
		assertEquals(Collections.emptyList(), library.entries().get(0).getErrors());
	}
}
