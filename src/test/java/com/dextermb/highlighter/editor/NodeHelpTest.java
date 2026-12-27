package com.dextermb.highlighter.editor;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class NodeHelpTest
{
	@Test
	public void theSummaryIsTheFirstSentenceAndMoreIsTheRest()
	{
		assertEquals("* matches any text.", NodeHelp.summary("text.wildcard"));
		assertEquals("? matches one character. Upper and lower case are the same. The input is usually the item name,"
			+ " so *rune* matches Nature rune and Rune scimitar.", NodeHelp.more("text.wildcard"));
	}

	@Test
	public void aNodeWithOneSentenceOfHelpHasNoMore()
	{
		assertEquals("A stack with no timer shows no countdown.", NodeHelp.summary("style.despawnCountdown"));
		assertEquals(null, NodeHelp.more("style.despawnCountdown"));
	}

	@Test
	public void aNodeWithNoHelpHasNoSummary()
	{
		assertEquals(null, NodeHelp.summary("logic.and"));
		assertEquals(null, NodeHelp.more("logic.and"));
	}

	@Test
	public void aNodeWithNoValueGivesZeroExplainsItAfterItsOwnHelp()
	{
		assertEquals("When No value gives 0 is ticked, the node gives 0 in place of no value.", NodeHelp.summary("item.ticksToDespawn"));
		assertEquals("Reads a whole number, such as 75 or 1,234.", NodeHelp.summary("text.toNumber"));
		assertEquals("Any other text gives no value. When No value gives 0 is ticked, the node gives 0 in place of no value.",
			NodeHelp.more("text.toNumber"));
	}
}
