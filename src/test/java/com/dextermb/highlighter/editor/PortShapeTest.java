package com.dextermb.highlighter.editor;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PortShapeTest
{
	@Test
	public void eachPortTypeHasItsOwnShape()
	{
		assertEquals(PortShape.CIRCLE, PortShape.of("text"));
		assertEquals(PortShape.SQUARE, PortShape.of("number"));
		assertEquals(PortShape.DIAMOND, PortShape.of("boolean"));
		assertEquals(PortShape.RING_DOT, PortShape.of("any"));
	}

	@Test
	public void anUnknownTypeFallsBackToTheShapeOfAny()
	{
		assertEquals(PortShape.RING_DOT, PortShape.of(null));
		assertEquals(PortShape.RING_DOT, PortShape.of("colour"));
	}
}
