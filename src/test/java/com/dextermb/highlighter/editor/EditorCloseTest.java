package com.dextermb.highlighter.editor;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Test;

public class EditorCloseTest
{
	@Test
	public void anEditorWithNoUnsavedChangesClosesWithoutAQuestion()
	{
		assertTrue(EditorClose.closes(true, () ->
		{
			fail("The editor asked, but it has no unsaved changes");
			return false;
		}));
	}

	@Test
	public void anEditorWithUnsavedChangesStaysOpenWhenTheUserKeepsEditing()
	{
		assertFalse(EditorClose.closes(false, () -> false));
	}

	@Test
	public void anEditorWithUnsavedChangesClosesWhenTheUserAcceptsTheLoss()
	{
		assertTrue(EditorClose.closes(false, () -> true));
	}
}
