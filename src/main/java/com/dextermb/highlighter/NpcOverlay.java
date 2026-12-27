package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.NpcOutline;
import com.dextermb.highlighter.filter.NpcTile;
import com.dextermb.highlighter.tracker.NpcTracker;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.Map;
import java.util.function.Supplier;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

class NpcOverlay extends Overlay
{
	private final Client client;
	private final ModelOutlineRenderer outlines;
	private final Supplier<NpcTracker<NPC>> tracker;

	NpcOverlay(Client client, ModelOutlineRenderer outlines, Supplier<NpcTracker<NPC>> tracker)
	{
		this.client = client;
		this.outlines = outlines;
		this.tracker = tracker;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		NpcTracker<NPC> npcs = tracker.get();
		if (npcs == null)
		{
			return null;
		}
		for (Map.Entry<NPC, Display> entry : npcs.styled().entrySet())
		{
			NPC npc = entry.getKey();
			Display display = entry.getValue();
			drawTile(graphics, npc, display.getNpcTile());
			NpcOutline outline = display.getNpcOutline();
			if (outline != null)
			{
				outlines.drawOutline(npc, outline.getWidth(), outline.getColour(), outline.getFeather());
			}
		}
		return null;
	}

	private void drawTile(Graphics2D graphics, NPC npc, NpcTile tile)
	{
		if (tile == null)
		{
			return;
		}
		WorldView view = npc.getWorldView();
		LocalPoint shown = npc.getLocalLocation();
		LocalPoint server = view == null ? null : LocalPoint.fromWorld(view, npc.getWorldLocation());
		if (shown == null || server == null)
		{
			return;
		}
		NpcTileArea area = NpcTileArea.of(tile.getShape(), NpcRead.size(npc),
			shown.getX(), shown.getY(), server.getX(), server.getY());
		Polygon polygon = Perspective.getCanvasTileAreaPoly(client, new LocalPoint(area.getX(), area.getY(), view), area.getSize());
		if (polygon == null)
		{
			return;
		}
		graphics.setColor(tile.getFillColour());
		graphics.fill(polygon);
		graphics.setColor(tile.getOutlineColour());
		graphics.setStroke(new BasicStroke(tile.getWidth()));
		graphics.draw(polygon);
	}
}
