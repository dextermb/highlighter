package com.dextermb.highlighter.sound;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class SoundVolumeTest
{
	@Test
	public void aPercentGivesTheVolumeOfTheClientFrom1To127()
	{
		assertEquals(127, SoundVolume.toClient(100));
		assertEquals(95, SoundVolume.toClient(75));
		assertEquals(64, SoundVolume.toClient(50));
		assertEquals(1, SoundVolume.toClient(1));
	}
}
