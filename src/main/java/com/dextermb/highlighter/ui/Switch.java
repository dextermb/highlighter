package com.dextermb.highlighter.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JToggleButton;

public class Switch extends JToggleButton
{
	public Switch()
	{
		setPreferredSize(new Dimension(40, 22));
		setMaximumSize(new Dimension(40, 22));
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
		int height = 22;
		graphics.setColor(isSelected() ? Theme.ACCENT : Theme.LINE);
		graphics.fillRoundRect(0, 0, 40, height, height, height);
		graphics.setColor(isSelected() ? Theme.ON_ACCENT : Theme.MUTED);
		graphics.fillOval(isSelected() ? 20 : 2, 2, 18, 18);
		graphics.dispose();
	}
}
