package com.dextermb.highlighter.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public class SaveResultTest
{
	@Test
	public void aFileThatCannotBeWrittenKeepsTheChangesUnsaved()
	{
		SaveResult result = SaveResult.failed("Disk full");

		assertEquals("{\"name\":\"Old\"}", result.savedJson("{\"name\":\"Old\"}", "{\"name\":\"New\"}"));
	}

	@Test
	public void aWrittenFileThatDoesNotLoadIsStillSaved()
	{
		SaveResult result = SaveResult.written(Collections.singletonList("Node 'x': unknown type"));

		assertEquals("{\"name\":\"New\"}", result.savedJson("{\"name\":\"Old\"}", "{\"name\":\"New\"}"));
	}

	@Test
	public void aFileThatCannotBeWrittenSaysWhyAndThatTheChangesAreNotLost()
	{
		assertEquals("Not saved. The file cannot be written: Disk full. Your changes are still in the editor.",
			SaveResult.failed("Disk full").message());
	}

	@Test
	public void aWrittenFileThatDoesNotLoadGivesEachLoadError()
	{
		assertEquals("Saved, but the filter does not load: Node 'x': unknown type | Node 'y': no input",
			SaveResult.written(Arrays.asList("Node 'x': unknown type", "Node 'y': no input")).message());
	}

	@Test
	public void aWrittenFileThatLoadsNeedsNoMessage()
	{
		assertNull(SaveResult.written(Collections.emptyList()).message());
	}
}
