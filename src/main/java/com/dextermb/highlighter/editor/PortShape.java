package com.dextermb.highlighter.editor;

import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

enum PortShape
{
	CIRCLE, SQUARE, DIAMOND, RING_DOT;

	static PortShape of(String type)
	{
		if ("text".equals(type))
		{
			return CIRCLE;
		}
		if ("number".equals(type))
		{
			return SQUARE;
		}
		if ("boolean".equals(type))
		{
			return DIAMOND;
		}
		return RING_DOT;
	}

	Shape outline(double x, double y, double radius)
	{
		switch (this)
		{
			case SQUARE:
				double side = radius * 1.8;
				return new RoundRectangle2D.Double(x - side / 2, y - side / 2, side, side, 3, 3);
			case DIAMOND:
				double reach = radius * 1.25;
				Path2D diamond = new Path2D.Double();
				diamond.moveTo(x, y - reach);
				diamond.lineTo(x + reach, y);
				diamond.lineTo(x, y + reach);
				diamond.lineTo(x - reach, y);
				diamond.closePath();
				return diamond;
			default:
				return new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
		}
	}

	Shape centre(double x, double y, double radius)
	{
		double dot = radius * 0.4;
		return this == RING_DOT ? new Ellipse2D.Double(x - dot, y - dot, dot * 2, dot * 2) : null;
	}
}
