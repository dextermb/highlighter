package com.dextermb.highlighter.library;

import java.util.Collections;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class GroupNamesTest
{
	@Test
	public void aNameOfOnlySpacesIsBad()
	{
		assertEquals("Type a name for the group.", GroupNames.problem("   ", Collections.emptyList()));
	}

	@Test
	public void aNameOfMoreThan40CharactersIsBad()
	{
		assertEquals("The name can have 40 characters at most.", GroupNames.problem("a".repeat(41), Collections.emptyList()));
	}

	@Test
	public void theSpacesAtEachEndDoNotCount()
	{
		assertEquals(null, GroupNames.problem("  " + "a".repeat(40) + " ", Collections.emptyList()));
	}

	@Test
	public void aTakenNameWithAnotherCaseIsBad()
	{
		assertEquals("A group with this name exists.", GroupNames.problem(" bank ", java.util.Arrays.asList("foo bar", "Bank")));
	}

	@Test
	public void aFreeNameAddsTheFirstNumberThatIsNotTaken()
	{
		assertEquals("New group", GroupNames.free("New group", Collections.singletonList("Rares")));
		assertEquals("New group 3", GroupNames.free("New group", java.util.Arrays.asList("new group", "New group 2")));
	}
}
