package com.dextermb.highlighter.editor;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class WireStyleTest
{
	private final Wire wire = new Wire("name", "contains", "text");
	private final Wire other = new Wire("quantity", "greater", "left");

	@Test
	public void withNoSelectionEachWireIsTwoPixelsAndOpaque()
	{
		assertEquals(new WireStyle(2, 1), WireStyle.of(wire, Collections.emptySet(), null));
	}

	@Test
	public void theWiresOfTheSelectionAreThreePixelsAndTheOthersAreDim()
	{
		Set<String> selected = new HashSet<>(Arrays.asList("contains"));

		assertEquals(new WireStyle(3, 1), WireStyle.of(wire, selected, null));
		assertEquals(new WireStyle(2, 0.35f), WireStyle.of(other, selected, null));
	}

	@Test
	public void theWireUnderThePointerIsThreePixelsAndOpaqueEvenWhenItIsDim()
	{
		Set<String> selected = new HashSet<>(Arrays.asList("contains"));

		assertEquals(new WireStyle(3, 1), WireStyle.of(other, selected, other));
		assertEquals(new WireStyle(3, 1), WireStyle.of(other, Collections.emptySet(), other));
	}
}
