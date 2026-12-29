package com.dextermb.highlighter.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class FilledButtonTest
{
	@Test
	public void aDisabledAccentButtonShowsFaintTextOnThePanelColour()
	{
		JButton button = Theme.button("Save template", Theme.ACCENT, Theme.ON_ACCENT, Theme.ACCENT);
		button.setEnabled(false);

		BufferedImage image = paint(button);

		assertEquals(Theme.PANEL.getRGB(), image.getRGB(4, image.getHeight() / 2));
		assertEquals(Theme.LINE.getRGB(), image.getRGB(0, image.getHeight() / 2));
		assertTrue(has(image, Theme.FAINT));
		assertFalse(has(image, Theme.ACCENT));
	}

	@Test
	public void anEnabledAccentButtonShowsDarkTextOnTheAccentColour()
	{
		JButton button = Theme.button("Save template", Theme.ACCENT, Theme.ON_ACCENT, Theme.ACCENT);

		BufferedImage image = paint(button);

		assertEquals(Theme.ACCENT.getRGB(), image.getRGB(4, image.getHeight() / 2));
		assertTrue(has(image, Theme.ON_ACCENT));
	}

	private static BufferedImage paint(JButton button)
	{
		button.setSize(button.getPreferredSize());
		BufferedImage image = new BufferedImage(button.getWidth(), button.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		button.paint(graphics);
		graphics.dispose();
		return image;
	}

	private static boolean has(BufferedImage image, Color colour)
	{
		for (int x = 0; x < image.getWidth(); x++)
		{
			for (int y = 0; y < image.getHeight(); y++)
			{
				if (image.getRGB(x, y) == colour.getRGB())
				{
					return true;
				}
			}
		}
		return false;
	}
}
