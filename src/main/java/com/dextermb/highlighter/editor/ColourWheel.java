package com.dextermb.highlighter.editor;

import java.awt.geom.Point2D;

final class ColourWheel
{
	private ColourWheel()
	{
	}

	static float[] hueAndSaturation(double dx, double dy, double radius)
	{
		double angle = Math.atan2(-dy, dx);
		double hue = angle < 0 ? angle / (2 * Math.PI) + 1 : angle / (2 * Math.PI);
		double saturation = Math.min(1, Math.hypot(dx, dy) / radius);
		return new float[]{(float) hue, (float) saturation};
	}

	static Point2D point(float hue, float saturation, double radius)
	{
		double angle = hue * 2 * Math.PI;
		double distance = saturation * radius;
		return new Point2D.Double(Math.cos(angle) * distance, -Math.sin(angle) * distance);
	}
}
