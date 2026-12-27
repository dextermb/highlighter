package com.dextermb.highlighter.editor;

import java.util.Arrays;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PaletteFoldsTest
{
	private final PaletteFolds folds = new PaletteFolds();

	@Test
	public void everyGroupIsOpenInANewWindow()
	{
		assertEquals(true, folds.isOpen("Item"));
		assertEquals(true, folds.isOpen("NPC style"));
	}

	@Test
	public void aToggleFoldsAGroupAndASecondToggleOpensIt()
	{
		folds.toggle("Item");
		assertEquals(false, folds.isOpen("Item"));

		folds.toggle("Item");
		assertEquals(true, folds.isOpen("Item"));
	}

	@Test
	public void aSearchOpensEachGroupThatHasAResultAndLeavesTheOthers()
	{
		folds.toggle("Item");
		folds.toggle("Item lookup");
		folds.toggle("Logic");

		folds.found(Arrays.asList("Item", "Item lookup"));

		assertEquals(true, folds.isOpen("Item"));
		assertEquals(true, folds.isOpen("Item lookup"));
		assertEquals(false, folds.isOpen("Logic"));
	}
}
