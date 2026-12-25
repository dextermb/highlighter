package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.InventoryLabel;
import com.dextermb.highlighter.tracker.InventoryStyles;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;
import net.runelite.client.ui.overlay.components.TextComponent;

class InventoryOverlay extends WidgetItemOverlay
{
	private final ItemManager itemManager;
	private final InventoryStyles styles;
	private final OutlineCache outlines;
	private final TextComponent text = new TextComponent();

	InventoryOverlay(ItemManager itemManager, InventoryStyles styles, OutlineCache outlines)
	{
		this.itemManager = itemManager;
		this.styles = styles;
		this.outlines = outlines;
		showOnInventory();
		showOnEquipment();
		showOnBank();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		if (itemManager.getItemComposition(itemId).getPlaceholderTemplateId() != -1)
		{
			return;
		}
		Display display = styles.display(itemId, widgetItem.getQuantity(), Places.of(widgetItem.getWidget().getId()));
		Rectangle bounds = widgetItem.getCanvasBounds();
		if (display.getInventoryOutline() != null)
		{
			BufferedImage outline = outlines.outline(itemId, widgetItem.getQuantity(), display.getInventoryOutline());
			graphics.drawImage(outline, bounds.x, bounds.y, null);
		}
		InventoryLabel label = display.getInventoryLabel();
		if (label != null && !label.getText().isEmpty())
		{
			drawLabel(graphics, bounds, label);
		}
	}

	private void drawLabel(Graphics2D graphics, Rectangle bounds, InventoryLabel label)
	{
		Font font = FontManager.getRunescapeSmallFont();
		FontMetrics metrics = graphics.getFontMetrics(font);
		int width = metrics.stringWidth(label.getText());
		int x;
		int y;
		switch (label.getPosition())
		{
			case BOTTOM_RIGHT:
				x = bounds.x + bounds.width - width + 1;
				y = bounds.y + bounds.height - 1;
				break;
			case TOP_RIGHT:
				x = bounds.x + bounds.width - width + 1;
				y = bounds.y + metrics.getAscent();
				break;
			default:
				x = bounds.x - 1;
				y = bounds.y + bounds.height - 1;
				break;
		}
		graphics.setFont(font);
		text.setText(label.getText());
		text.setColor(label.getColour());
		text.setPosition(x, y);
		text.render(graphics);
	}
}
