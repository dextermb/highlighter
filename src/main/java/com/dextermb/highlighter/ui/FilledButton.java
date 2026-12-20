package com.dextermb.highlighter.ui;

import java.awt.Graphics;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;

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
		setUI(new BasicButtonUI());
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		Theme.fill(this, g);
		super.paintComponent(g);
	}
}
