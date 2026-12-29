package com.dextermb.highlighter.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;

public class FilledButton extends JButton
{
	public FilledButton(String text)
	{
		super(text);
		setRolloverEnabled(true);
		setFocusPainted(false);
		setContentAreaFilled(false);
		setOpaque(false);
	}

	@Override
	public void updateUI()
	{
		setUI(new BasicButtonUI()
		{
			@Override
			protected void paintText(Graphics g, AbstractButton button, Rectangle textRect, String text)
			{
				if (button.isEnabled())
				{
					super.paintText(g, button, textRect, text);
					return;
				}
				g.setColor(Theme.FAINT);
				BasicGraphicsUtils.drawStringUnderlineCharAt(button, (Graphics2D) g, text, -1,
					textRect.x + getTextShiftOffset(), textRect.y + g.getFontMetrics().getAscent() + getTextShiftOffset());
			}
		});
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		Theme.fill(this, g);
		super.paintComponent(g);
	}

	@Override
	protected void paintBorder(Graphics g)
	{
		if (isEnabled())
		{
			super.paintBorder(g);
		}
		else
		{
			g.setColor(Theme.LINE);
			g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
		}
		Theme.focusRing(this, g);
	}
}
