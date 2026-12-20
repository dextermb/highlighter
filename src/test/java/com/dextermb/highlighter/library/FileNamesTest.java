package com.dextermb.highlighter.library;

import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class FileNamesTest
{
	@Test
	public void aNameBecomesASafeFileName()
	{
		assertEquals("big-rune-stacks.json", FileNames.free("Big rune stacks!", Collections.emptyList()));
		assertEquals("filter.json", FileNames.free("  ***  ", Collections.emptyList()));
	}

	@Test
	public void aTakenNameGetsTheNextFreeNumber()
	{
		assertEquals("runes-3.json", FileNames.free("Runes", Arrays.asList("runes.json", "runes-2.json")));
	}
}
