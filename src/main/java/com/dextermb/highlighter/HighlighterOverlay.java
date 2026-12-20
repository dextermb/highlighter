package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.Border;
import com.dextermb.highlighter.filter.Countdown;
import com.dextermb.highlighter.filter.CountdownPosition;
import com.dextermb.highlighter.filter.CountdownShow;
import com.dextermb.highlighter.filter.CountdownText;
import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.GroundMarker;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.tracker.StackTracker;
import com.dextermb.highlighter.tracker.TrackedStack;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.ProgressPieComponent;

class HighlighterOverlay extends Overlay
{
	private static final int LINE_HEIGHT = 16;
	private static final int PADDING = 2;
	private static final int PIE_DIAMETER = 10;

	private final Client client;
	private final ItemManager itemManager;
	private final Supplier<StackTracker<TileItem, Tile>> tracker;
	private final ProgressPieComponent pie = new ProgressPieComponent();

	HighlighterOverlay(Client client, ItemManager itemManager, Supplier<StackTracker<TileItem, Tile>> tracker)
	{
		this.client = client;
		this.itemManager = itemManager;
		this.tracker = tracker;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		pie.setDiameter(PIE_DIAMETER);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		StackTracker<TileItem, Tile> stacks = tracker.get();
		if (stacks == null)
		{
			return null;
		}
		Map<Tile, Integer> linesOnTile = new HashMap<>();
		for (TrackedStack<TileItem, Tile> stack : stacks.stacks())
		{
			WorldView view = client.getWorldView(stack.getWorldViewId());
			Tile tile = stack.getLocation();
			if (view == null || tile.getPlane() != view.getPlane())
			{
				continue;
			}
			LocalPoint point = tile.getLocalLocation();
			Display display = stack.getDisplay();
			drawMarker(graphics, point, display.getGroundMarker());
			if (showsText(display))
			{
				int line = linesOnTile.merge(tile, 1, Integer::sum) - 1;
				drawText(graphics, point, line, stack, stacks.ticksLeft(stack), display);
			}
		}
		return null;
	}

	private static boolean showsText(Display display)
	{
		if (display.getHide() != null)
		{
			return false;
		}
		return display.getLabel() != null || display.getTextColour() != null || display.getTextBackground() != null
			|| display.getBorder() != null || display.isIcon() || display.getCountdown() != null;
	}

	private void drawMarker(Graphics2D graphics, LocalPoint point, GroundMarker marker)
	{
		if (marker == null)
		{
			return;
		}
		Polygon tile = Perspective.getCanvasTilePoly(client, point);
		if (tile == null)
		{
			return;
		}
		if (marker.getFill() != null)
		{
			graphics.setColor(marker.getFill());
			graphics.fill(tile);
		}
		if (marker.getOutline() != null)
		{
			graphics.setColor(marker.getOutline());
			graphics.setStroke(new BasicStroke(1));
			graphics.draw(tile);
		}
	}

	private void drawText(Graphics2D graphics, LocalPoint point, int line, TrackedStack<TileItem, Tile> stack,
		Integer ticksLeft, Display display)
	{
		ItemValues values = stack.getValues();
		String text = display.getLabel() != null ? display.getLabel()
			: values.getQuantity() > 1 ? values.getName() + " (" + values.getQuantity() + ")" : values.getName();
		Point anchor = Perspective.getCanvasTextLocation(client, graphics, point, text, 0);
		if (anchor == null)
		{
			return;
		}
		FontMetrics metrics = graphics.getFontMetrics();
		BufferedImage icon = display.isIcon() ? itemManager.getImage(values.getId(), values.getQuantity(), values.getQuantity() > 1) : null;
		int iconWidth = icon == null ? 0 : icon.getWidth() / 2 + PADDING;

		Countdown countdown = ticksLeft == null ? null : display.getCountdown();
		String timer = countdown == null || countdown.getShow() == CountdownShow.PIE ? null : CountdownText.text(countdown.getShow(), ticksLeft);
		int space = metrics.stringWidth(" ");
		int timerWidth = countdown == null ? 0 : (timer == null ? PIE_DIAMETER : metrics.stringWidth(timer)) + space;
		boolean timerAtStart = countdown != null && countdown.getPosition() == CountdownPosition.START;
		int before = iconWidth + (timerAtStart ? timerWidth : 0);
		int after = timerAtStart ? 0 : timerWidth;

		int x = anchor.getX() + (before - after) / 2;
		int y = anchor.getY() - line * LINE_HEIGHT;
		int width = metrics.stringWidth(text);
		int top = y - metrics.getAscent() - PADDING;
		int height = metrics.getAscent() + metrics.getDescent() + PADDING * 2;
		int left = x - before - PADDING;
		int boxWidth = before + width + after + PADDING * 2;

		if (display.getTextBackground() != null)
		{
			graphics.setColor(display.getTextBackground());
			graphics.fillRect(left, top, boxWidth, height);
		}
		Border border = display.getBorder();
		if (border != null)
		{
			graphics.setColor(border.getColour());
			graphics.setStroke(new BasicStroke(border.getWidth()));
			graphics.drawRect(left, top, boxWidth, height);
		}
		if (icon != null)
		{
			graphics.drawImage(icon, x - before, top, icon.getWidth() / 2, icon.getHeight() / 2, null);
		}
		if (countdown != null)
		{
			int timerX = timerAtStart ? x - timerWidth : x + width + space;
			drawCountdown(graphics, countdown, timer, timerX, y, top + height / 2, stack, ticksLeft);
		}
		graphics.setColor(Color.BLACK);
		graphics.drawString(text, x + 1, y + 1);
		graphics.setColor(display.getTextColour() != null ? display.getTextColour() : Color.WHITE);
		graphics.drawString(text, x, y);
	}

	private void drawCountdown(Graphics2D graphics, Countdown countdown, String timer, int x, int baseline, int middle,
		TrackedStack<TileItem, Tile> stack, int ticksLeft)
	{
		if (timer != null)
		{
			graphics.setColor(Color.BLACK);
			graphics.drawString(timer, x + 1, baseline + 1);
			graphics.setColor(countdown.getColour());
			graphics.drawString(timer, x, baseline);
			return;
		}
		pie.setPosition(new Point(x + PIE_DIAMETER / 2, middle));
		pie.setFill(countdown.getColour());
		pie.setBorderColor(countdown.getColour());
		pie.setProgress(CountdownText.progress(ticksLeft, stack.getDespawnTick() - stack.getFirstTick()));
		pie.render(graphics);
	}
}
