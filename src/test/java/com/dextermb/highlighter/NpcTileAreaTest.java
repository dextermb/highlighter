package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.NpcTileShape;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class NpcTileAreaTest
{
	private static final int SHOWN_X = 6500;
	private static final int SHOWN_Y = 3300;
	private static final int TRUE_X = 6464;
	private static final int TRUE_Y = 3264;

	private static NpcTileArea area(NpcTileShape shape, int size)
	{
		return NpcTileArea.of(shape, size, SHOWN_X, SHOWN_Y, TRUE_X, TRUE_Y);
	}

	@Test
	public void theTileCoversTheWholeNpcWhereTheModelIs()
	{
		assertEquals(new NpcTileArea(SHOWN_X, SHOWN_Y, 3), area(NpcTileShape.TILE, 3));
	}

	@Test
	public void theTrueTileCoversTheWholeNpcWhereTheServerHasIt()
	{
		assertEquals(new NpcTileArea(TRUE_X + 128, TRUE_Y + 128, 3), area(NpcTileShape.TRUE_TILE, 3));
	}

	@Test
	public void theSouthWestTileIsOneTileAtTheCornerOfTheModel()
	{
		assertEquals(new NpcTileArea(SHOWN_X - 128, SHOWN_Y - 128, 1), area(NpcTileShape.SOUTH_WEST_TILE, 3));
	}

	@Test
	public void theSouthWestTrueTileIsTheTileThatTheServerHas()
	{
		assertEquals(new NpcTileArea(TRUE_X, TRUE_Y, 1), area(NpcTileShape.SOUTH_WEST_TRUE_TILE, 3));
	}

	@Test
	public void forASizeOfOneEachShapeIsOneTile()
	{
		assertEquals(new NpcTileArea(SHOWN_X, SHOWN_Y, 1), area(NpcTileShape.SOUTH_WEST_TILE, 1));
		assertEquals(new NpcTileArea(TRUE_X, TRUE_Y, 1), area(NpcTileShape.TRUE_TILE, 1));
	}
}
