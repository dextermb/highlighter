package com.dextermb.highlighter.editor;

import java.util.function.ToIntFunction;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class TextFitTest
{
	private static final ToIntFunction<String> TEN_EACH = text -> text.length() * 10;

	@Test
	public void aNameThatFitsStaysTheSame()
	{
		assertEquals("Coins", TextFit.fit("Coins", TEN_EACH, 50));
	}

	@Test
	public void aLongNameIsCutToTheWidthWithAnEllipsis()
	{
		assertEquals("A r osmum\u2026", TextFit.fit("A r osmumtens fang sword metallic woosh 01", TEN_EACH, 100));
	}

	@Test
	public void aCutDoesNotLeaveASpaceBeforeTheEllipsis()
	{
		assertEquals("Coins\u2026", TextFit.fit("Coins jingle 1", TEN_EACH, 70));
	}
}
