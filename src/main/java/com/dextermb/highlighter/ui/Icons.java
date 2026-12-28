package com.dextermb.highlighter.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;
import javax.swing.Icon;

public final class Icons
{
	private Icons()
	{
	}

	public static Icon handle(Color colour)
	{
		return icon(8, 14, colour, g ->
		{
			for (int row = 0; row < 3; row++)
			{
				for (int column = 0; column < 2; column++)
				{
					g.fill(new Ellipse2D.Double(0.7 + column * 4, 0.7 + row * 5, 2.6, 2.6));
				}
			}
		});
	}

	public static Icon pencil(Color colour)
	{
		return icon(14, 14, colour, g ->
		{
			Path2D path = new Path2D.Double();
			path.moveTo(9.5, 2.5);
			path.lineTo(11.5, 4.5);
			path.lineTo(5, 11);
			path.lineTo(3, 11);
			path.lineTo(3, 9);
			path.closePath();
			g.draw(path);
		});
	}

	public static Icon plus(Color colour)
	{
		return icon(12, 12, colour, g ->
		{
			g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.drawLine(6, 2, 6, 10);
			g.drawLine(2, 6, 10, 6);
		});
	}

	public static Icon play(Color colour, int size)
	{
		return icon(size, size, colour, g ->
		{
			Path2D path = new Path2D.Double();
			path.moveTo(size * 0.25, size * 0.15);
			path.lineTo(size * 0.25, size * 0.85);
			path.lineTo(size * 0.85, size * 0.5);
			path.closePath();
			g.fill(path);
		});
	}

	public static Icon search(Color colour)
	{
		return icon(14, 14, colour, g ->
		{
			g.draw(new Ellipse2D.Double(1.75, 1.75, 8.5, 8.5));
			g.drawLine(9, 9, 12, 12);
		});
	}

	public static Icon code(Color colour)
	{
		return icon(14, 14, colour, g ->
		{
			Path2D path = new Path2D.Double();
			path.moveTo(5, 3);
			path.lineTo(2, 7);
			path.lineTo(5, 11);
			path.moveTo(9, 3);
			path.lineTo(12, 7);
			path.lineTo(9, 11);
			g.draw(path);
		});
	}

	public static Icon bin(Color colour)
	{
		return icon(14, 14, colour, g ->
		{
			Path2D path = new Path2D.Double();
			path.moveTo(2.5, 4);
			path.lineTo(11.5, 4);
			path.moveTo(5.5, 4);
			path.lineTo(5.5, 2.5);
			path.lineTo(8.5, 2.5);
			path.lineTo(8.5, 4);
			path.moveTo(3.5, 4);
			path.lineTo(4.1, 11.5);
			path.lineTo(9.9, 11.5);
			path.lineTo(10.5, 4);
			g.draw(path);
		});
	}

	public static Icon warning(Color colour)
	{
		return icon(16, 16, colour, g ->
		{
			Path2D path = new Path2D.Double();
			path.moveTo(8, 2);
			path.lineTo(14.5, 13.5);
			path.lineTo(1.5, 13.5);
			path.closePath();
			g.draw(path);
			g.drawLine(8, 6, 8, 9);
			g.drawLine(8, 11, 8, 11);
		});
	}

	public static Icon chevron(Color colour, boolean open)
	{
		return icon(12, 12, colour, g ->
		{
			Path2D path = new Path2D.Double();
			if (open)
			{
				path.moveTo(3, 4.5);
				path.lineTo(6, 7.5);
				path.lineTo(9, 4.5);
			}
			else
			{
				path.moveTo(4.5, 3);
				path.lineTo(7.5, 6);
				path.lineTo(4.5, 9);
			}
			g.draw(path);
		});
	}

	public static Icon more(Color colour)
	{
		return icon(14, 14, colour, g ->
		{
			for (int column = 0; column < 3; column++)
			{
				g.fill(new Ellipse2D.Double(1.5 + column * 4.5, 5.5, 2.5, 2.5));
			}
		});
	}

	public static Icon link(Color colour)
	{
		return icon(14, 14, colour, g ->
		{
			g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new RoundRectangle2D.Double(1.5, 4.5, 6.5, 5, 5, 5));
			g.draw(new RoundRectangle2D.Double(6, 4.5, 6.5, 5, 5, 5));
		});
	}

	public static Icon lock(Color colour)
	{
		return icon(14, 14, colour, g ->
		{
			g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new RoundRectangle2D.Double(2.5, 6.5, 9, 6, 2, 2));
			g.draw(new Arc2D.Double(4.5, 2, 5, 8, 0, 180, Arc2D.OPEN));
		});
	}

	public static Icon close(Color colour)
	{
		return icon(10, 10, colour, g ->
		{
			g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.drawLine(2, 2, 8, 8);
			g.drawLine(8, 2, 2, 8);
		});
	}

	public static Icon dot(Color colour, int size)
	{
		return icon(size, size, colour, g -> g.fill(new Ellipse2D.Double(0, 0, size, size)));
	}

	private static Icon icon(int width, int height, Color colour, Consumer<Graphics2D> paint)
	{
		return new Icon()
		{
			@Override
			public void paintIcon(Component component, Graphics graphics, int x, int y)
			{
				Graphics2D g = (Graphics2D) graphics.create();
				g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
				g.translate(x, y);
				g.setColor(colour);
				g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				paint.accept(g);
				g.dispose();
			}

			@Override
			public int getIconWidth()
			{
				return width;
			}

			@Override
			public int getIconHeight()
			{
				return height;
			}
		};
	}
}
