package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

public class TeleportUseTest
{
	private static final WorldPoint HOME = new WorldPoint(3200, 3200, 0);
	private static final WorldPoint FAR = new WorldPoint(1500, 3600, 0);

	@Test
	public void aJumpAfterAClickOnATeleportUsesOneCharge()
	{
		TeleportUse use = new TeleportUse();
		use.clicked(ChargedItem.XERIC_TALISMAN, 100);

		assertEquals(ChargedItem.XERIC_TALISMAN, use.moved(HOME, FAR, 104));
		assertNull(use.moved(FAR, HOME, 110));
	}

	@Test
	public void aShortMoveIsNotATeleport()
	{
		TeleportUse use = new TeleportUse();
		use.clicked(ChargedItem.XERIC_TALISMAN, 100);

		assertNull(use.moved(HOME, HOME.dx(1), 101));
		assertNull(use.moved(HOME.dx(1), HOME.dx(20), 102));
		assertEquals(ChargedItem.XERIC_TALISMAN, use.moved(HOME.dx(20), HOME.dx(20).dz(1), 103));
	}

	@Test
	public void aJumpLongAfterTheClickIsAnotherTeleport()
	{
		TeleportUse use = new TeleportUse();
		use.clicked(ChargedItem.XERIC_TALISMAN, 100);

		assertNull(use.moved(HOME, FAR, 121));
		assertNull(use.moved(FAR, HOME, 122));
	}

	@Test
	public void aNewClickTakesThePlaceOfTheOldOne()
	{
		TeleportUse use = new TeleportUse();
		use.clicked(ChargedItem.XERIC_TALISMAN, 100);
		use.clicked(ChargedItem.PENDANT_OF_ATES, 101);

		assertEquals(ChargedItem.PENDANT_OF_ATES, use.moved(HOME, FAR, 105));
	}
}
