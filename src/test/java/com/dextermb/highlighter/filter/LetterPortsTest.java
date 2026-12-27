package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class LetterPortsTest
{
	@Test
	public void thePortsAreNamedAsTheColumnsOfASpreadsheet()
	{
		assertEquals("a", LetterPorts.name(0));
		assertEquals("b", LetterPorts.name(1));
		assertEquals("z", LetterPorts.name(25));
		assertEquals("aa", LetterPorts.name(26));
		assertEquals("az", LetterPorts.name(51));
		assertEquals("zz", LetterPorts.name(701));
		assertEquals("aaa", LetterPorts.name(702));
	}

	@Test
	public void aPortNameGivesItsPlaceInTheList()
	{
		assertEquals(0, LetterPorts.index("a"));
		assertEquals(25, LetterPorts.index("z"));
		assertEquals(26, LetterPorts.index("aa"));
		assertEquals(701, LetterPorts.index("zz"));
		assertEquals(702, LetterPorts.index("aaa"));
	}

	@Test
	public void aNameThatIsNotLowercaseLettersHasNoPlace()
	{
		assertEquals(-1, LetterPorts.index(""));
		assertEquals(-1, LetterPorts.index("A"));
		assertEquals(-1, LetterPorts.index("c1"));
	}

	@Test
	public void aNameOfMoreThanFourLettersHasNoPlace()
	{
		assertEquals(475253, LetterPorts.index("zzzz"));
		assertEquals(-1, LetterPorts.index("aaaaa"));
		assertEquals(-1, LetterPorts.index("zzzzzzzzzzzzzzzzzzzz"));
	}
}
