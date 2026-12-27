package com.dextermb.highlighter.filter;

import java.awt.Color;
import lombok.Data;

@Data
public class Display
{
	private Color textColour;
	private Color textBackground;
	private Border border;
	private GroundMarker groundMarker;
	private String label;
	private Hide hide;
	private Color lootBeam;
	private boolean icon;
	private Countdown countdown;
	private SoundAlert sound;
	private String notification;
	private boolean deprioritised;
	private Color menuTextColour;
	private Integer menuPriority;
	private Color inventoryOutline;
	private InventoryLabel inventoryLabel;
	private NpcOutline npcOutline;
	private NpcTile npcTile;
	private boolean npcHidden;
}
