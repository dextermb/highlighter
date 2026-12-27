package com.dextermb.highlighter.ui;

import java.awt.Graphics;
import javax.swing.JToggleButton;
import javax.swing.plaf.basic.BasicToggleButtonUI;

public class FilledToggle extends JToggleButton
{
	public FilledToggle(String text)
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
		setUI(new BasicToggleButtonUI());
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
		super.paintBorder(g);
		Theme.focusRing(this, g);
	}
}
