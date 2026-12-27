package com.dextermb.highlighter.editor;

import java.awt.Point;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.Map;

final class WireHit
{
	private static final int STEPS = 32;

	private WireHit()
	{
	}

	static CubicCurve2D curve(Point from, Point to)
	{
		int bend = Math.max(30, Math.abs(to.x - from.x) / 2);
		return new CubicCurve2D.Double(from.x, from.y, from.x + bend, from.y, to.x - bend, to.y, to.x, to.y);
	}

	static Wire at(Map<Wire, Point[]> ends, Point point, double tolerance)
	{
		Wire nearest = null;
		double best = tolerance;
		for (Map.Entry<Wire, Point[]> entry : ends.entrySet())
		{
			CubicCurve2D curve = curve(entry.getValue()[0], entry.getValue()[1]);
			Point2D last = along(curve, 0);
			for (int step = 1; step <= STEPS; step++)
			{
				Point2D next = along(curve, (double) step / STEPS);
				double distance = Line2D.ptSegDist(last.getX(), last.getY(), next.getX(), next.getY(), point.x, point.y);
				if (distance <= best)
				{
					best = distance;
					nearest = entry.getKey();
				}
				last = next;
			}
		}
		return nearest;
	}

	static Point middle(Point from, Point to)
	{
		Point2D middle = along(curve(from, to), 0.5);
		return new Point((int) Math.round(middle.getX()), (int) Math.round(middle.getY()));
	}

	private static Point2D along(CubicCurve2D curve, double t)
	{
		double u = 1 - t;
		double x = u * u * u * curve.getX1() + 3 * u * u * t * curve.getCtrlX1() + 3 * u * t * t * curve.getCtrlX2() + t * t * t * curve.getX2();
		double y = u * u * u * curve.getY1() + 3 * u * u * t * curve.getCtrlY1() + 3 * u * t * t * curve.getCtrlY2() + t * t * t * curve.getY2();
		return new Point2D.Double(x, y);
	}
}
