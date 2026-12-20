package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.Border;
import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.GroundMarker;
import com.dextermb.highlighter.filter.Hide;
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

class HighlighterOverlay extends Overlay
{
	private static final int LINE_HEIGHT = 16;
	private static final int PADDING = 2;

	private final Client client;
	private final ItemManager itemManager;
	private final Supplier<StackTracker<TileItem, Tile>> tracker;

	HighlighterOverlay(Client client, ItemManager itemManager, Supplier<StackTracker<TileItem, Tile>> tracker)
	{
		this.client = client;
		this.itemManager = itemManager;
		this.tracker = tracker;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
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
				drawText(graphics, point, line, stack.getValues(), display);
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
			|| display.getBorder() != null || display.isIcon();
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

	private void drawText(Graphics2D graphics, LocalPoint point, int line, ItemValues values, Display display)
	{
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
		int x = anchor.getX() + iconWidth / 2;
		int y = anchor.getY() - line * LINE_HEIGHT;
		int width = metrics.stringWidth(text);
		int top = y - metrics.getAscent() - PADDING;
		int height = metrics.getAscent() + metrics.getDescent() + PADDING * 2;

		if (display.getTextBackground() != null)
		{
			graphics.setColor(display.getTextBackground());
			graphics.fillRect(x - iconWidth - PADDING, top, width + iconWidth + PADDING * 2, height);
		}
		Border border = display.getBorder();
		if (border != null)
		{
			graphics.setColor(border.getColour());
			graphics.setStroke(new BasicStroke(border.getWidth()));
			graphics.drawRect(x - iconWidth - PADDING, top, width + iconWidth + PADDING * 2, height);
		}
		if (icon != null)
		{
			graphics.drawImage(icon, x - iconWidth, top, icon.getWidth() / 2, icon.getHeight() / 2, null);
		}
		graphics.setColor(Color.BLACK);
		graphics.drawString(text, x + 1, y + 1);
		graphics.setColor(display.getTextColour() != null ? display.getTextColour() : Color.WHITE);
		graphics.drawString(text, x, y);
	}
}
