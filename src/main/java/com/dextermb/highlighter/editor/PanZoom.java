package com.dextermb.highlighter.editor;

import java.awt.Dimension;
import java.awt.Point;

final class PanZoom
{
	private PanZoom()
	{
	}

	static double step(double zoom, int direction)
	{
		double tenths = zoom * 10;
		double base = direction > 0 ? Math.floor(tenths + 1e-6) : Math.ceil(tenths - 1e-6);
		return clamp((base + direction) / 10);
	}

	static Point anchor(Point view, Point pointer, double before, double after)
	{
		double ratio = after / before;
		return new Point(Math.max(0, (int) Math.round(pointer.x * ratio - (pointer.x - view.x))),
			Math.max(0, (int) Math.round(pointer.y * ratio - (pointer.y - view.y))));
	}

	static Point pan(Point viewFrom, Point pressAt, Point nowAt, Dimension canvas, Dimension viewport)
	{
		int x = viewFrom.x - (nowAt.x - pressAt.x);
		int y = viewFrom.y - (nowAt.y - pressAt.y);
		return new Point(Math.max(0, Math.min(canvas.width - viewport.width, x)),
			Math.max(0, Math.min(canvas.height - viewport.height, y)));
	}

	static Dimension area(Dimension content, double zoom, Dimension viewport)
	{
		return new Dimension((int) (content.width * zoom) + viewport.width, (int) (content.height * zoom) + viewport.height);
	}

	private static double clamp(double zoom)
	{
		return Math.max(GraphCanvas.MIN_ZOOM, Math.min(GraphCanvas.MAX_ZOOM, zoom));
	}
}
