package com.dextermb.highlighter.ui;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JToggleButton;

public class Switch extends JToggleButton
{
	private static final int WIDTH = 46;
	private static final int HEIGHT = 28;

	public Switch()
	{
		setPreferredSize(new Dimension(WIDTH, HEIGHT));
		setMaximumSize(new Dimension(WIDTH, HEIGHT));
		setBorderPainted(false);
		setContentAreaFilled(false);
		setFocusPainted(false);
		setOpaque(false);
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		Graphics2D graphics = (Graphics2D) g.create();
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int x = 3;
		int y = 3;
		int width = 40;
		int height = 22;
		if (isSelected())
		{
			graphics.setColor(Theme.ACCENT);
			graphics.fillRoundRect(x, y, width, height, height, height);
		}
		else
		{
			graphics.setColor(Theme.DIVIDER);
			graphics.fillRoundRect(x, y, width, height, height, height);
			graphics.setColor(Theme.FIELD_LINE);
			graphics.drawRoundRect(x, y, width - 1, height - 1, height, height);
		}
		graphics.setColor(isSelected() ? Theme.ON_ACCENT : Theme.MUTED);
		graphics.fillOval(isSelected() ? x + 20 : x + 2, y + 2, 18, 18);
		if (hasFocus())
		{
			graphics.setColor(Theme.ACCENT);
			graphics.setStroke(new BasicStroke(2));
			graphics.drawRoundRect(1, 1, WIDTH - 3, HEIGHT - 3, HEIGHT - 2, HEIGHT - 2);
		}
		graphics.dispose();
	}
}
