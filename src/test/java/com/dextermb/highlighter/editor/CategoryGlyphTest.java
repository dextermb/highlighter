package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class CategoryGlyphTest
{
	@Test
	public void eachCategoryOfThePaletteHasItsOwnGlyph()
	{
		Map<CategoryGlyph, String> owners = new HashMap<>();
		for (String heading : NodeLabels.palette(NodeCatalog.types(), "").keySet())
		{
			String other = owners.put(CategoryGlyph.of(heading), heading);
			assertEquals(heading + " shares a glyph", null, other);
		}
		assertEquals(13, owners.size());
	}

	@Test
	public void aMenuNodeHasTheGlyphOfStyleAndMenu()
	{
		assertEquals(CategoryGlyph.STYLE, CategoryGlyph.ofType("menu.prioritise"));
		assertEquals(CategoryGlyph.STYLE, CategoryGlyph.ofType("style.border"));
		assertEquals(CategoryGlyph.PLACE, CategoryGlyph.ofType("item.onGround"));
	}
}
