package com.dextermb.highlighter.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.LayoutManager;

public class WrapLayout implements LayoutManager
{
	private final int width;
	private final int gap;

	public WrapLayout(int width, int gap)
	{
		this.width = width;
		this.gap = gap;
	}

	@Override
	public void addLayoutComponent(String name, Component component)
	{
	}

	@Override
	public void removeLayoutComponent(Component component)
	{
	}

	@Override
	public Dimension preferredLayoutSize(Container parent)
	{
		return new Dimension(width, place(parent, false));
	}

	@Override
	public Dimension minimumLayoutSize(Container parent)
	{
		return preferredLayoutSize(parent);
	}

	@Override
	public void layoutContainer(Container parent)
	{
		place(parent, true);
	}

	private int place(Container parent, boolean move)
	{
		int x = 0;
		int y = 0;
		int rowHeight = 0;
		for (Component component : parent.getComponents())
		{
			if (!component.isVisible())
			{
				continue;
			}
			Dimension size = component.getPreferredSize();
			if (x > 0 && x + size.width > width)
			{
				x = 0;
				y += rowHeight + gap;
				rowHeight = 0;
			}
			if (move)
			{
				component.setBounds(x, y, size.width, size.height);
			}
			x += size.width + gap;
			rowHeight = Math.max(rowHeight, size.height);
		}
		return y + rowHeight;
	}
}
