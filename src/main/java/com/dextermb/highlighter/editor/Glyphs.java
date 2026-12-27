package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.ui.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import javax.swing.Icon;

final class Glyphs
{
	private Glyphs()
	{
	}

	static void paintCategory(Graphics2D graphics, CategoryGlyph glyph, double x, double y, double size, Color colour)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.translate(x, y);
		g.scale(size / 24, size / 24);
		g.setColor(colour);
		g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(glyph.shape());
		g.dispose();
	}

	static void paintPort(Graphics2D graphics, String type, double x, double y, double radius, boolean wired, Color background)
	{
		PortShape shape = PortShape.of(type);
		Color colour = Theme.type(type);
		Graphics2D g = (Graphics2D) graphics.create();
		Shape outline = shape.outline(x, y, radius);
		Shape halo = shape.outline(x, y, radius + 1.5);
		g.setColor(background);
		g.fill(halo);
		g.setColor(colour);
		if (wired)
		{
			g.fill(outline);
		}
		else
		{
			Shape inner = shape.outline(x, y, radius - 1);
			g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(inner);
		}
		Shape centre = shape.centre(x, y, radius);
		if (centre != null)
		{
			g.setColor(wired ? background : colour);
			g.fill(centre);
		}
		g.dispose();
	}

	static Icon category(String type, Color colour, int size)
	{
		CategoryGlyph glyph = CategoryGlyph.ofType(type);
		return icon(size, size, g -> paintCategory(g, glyph, 0, 0, size, colour));
	}

	static Icon heading(String heading, Color colour, int size)
	{
		CategoryGlyph glyph = CategoryGlyph.of(heading);
		return icon(size, size, g -> paintCategory(g, glyph, 0, 0, size, colour));
	}

	static Icon port(String type, boolean wired, Color background)
	{
		return icon(12, 12, g -> paintPort(g, type, 6, 6, 4.5, wired, background));
	}

	private interface Paint
	{
		void paint(Graphics2D graphics);
	}

	private static Icon icon(int width, int height, Paint paint)
	{
		return new Icon()
		{
			@Override
			public void paintIcon(Component component, Graphics graphics, int x, int y)
			{
				Graphics2D g = (Graphics2D) graphics.create();
				g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
				g.transform(AffineTransform.getTranslateInstance(x, y));
				paint.paint(g);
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
