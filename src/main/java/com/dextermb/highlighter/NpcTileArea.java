package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.NpcTileShape;
import lombok.Value;
import net.runelite.api.Perspective;

@Value
class NpcTileArea
{
	int x;
	int y;
	int size;

	static NpcTileArea of(NpcTileShape shape, int size, int shownX, int shownY, int trueX, int trueY)
	{
		int toCentre = (size - 1) * Perspective.LOCAL_TILE_SIZE / 2;
		switch (shape)
		{
			case TRUE_TILE:
				return new NpcTileArea(trueX + toCentre, trueY + toCentre, size);
			case SOUTH_WEST_TILE:
				return new NpcTileArea(shownX - toCentre, shownY - toCentre, 1);
			case SOUTH_WEST_TRUE_TILE:
				return new NpcTileArea(trueX, trueY, 1);
			default:
				return new NpcTileArea(shownX, shownY, size);
		}
	}
}
