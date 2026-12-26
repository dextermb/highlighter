package com.dextermb.highlighter.editor;

import java.awt.Color;
import static org.junit.Assert.assertNotNull;
import org.junit.Test;

public class ColourFieldTest
{
	@Test
	public void theSettingsPanelCanBuildAColourField()
	{
		assertNotNull(new ColourField("Text colour", Color.ORANGE, text -> { }));
	}
}
