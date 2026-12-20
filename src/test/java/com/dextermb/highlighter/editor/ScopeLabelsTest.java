package com.dextermb.highlighter.editor;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class ScopeLabelsTest
{
	@Test
	public void eachStateScopeHasWordsThatSayWhenTheStateResets()
	{
		assertEquals("At the bank", ScopeLabels.label("bank"));
		assertEquals("Never (saved)", ScopeLabels.label("persisted"));
		assertEquals("session", ScopeLabels.value("When RuneLite closes"));
		assertEquals("logout", ScopeLabels.value("At logout"));
	}
}
