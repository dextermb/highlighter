package com.dextermb.highlighter.sound;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import net.runelite.api.gameval.SoundEffectID;
import org.junit.Test;

public class SoundNamesTest
{
	@Test
	public void aConstantNameShowsInSentenceCase()
	{
		assertEquals("Coins jingle 1", SoundNames.readable("COINS_JINGLE_1"));
		assertEquals("100 drop coin", SoundNames.readable("_100_DROP_COIN"));
	}

	@Test
	public void aSoundIdGivesItsNameAndAnUnknownIdGivesNone()
	{
		SoundNames names = SoundNames.parse("2114\tCOINS_JINGLE_1\n3925\tGE_TRADE_OK\n");

		assertEquals("Coins jingle 1", names.name(2114));
		assertEquals("Ge trade ok", names.name(3925));
		assertNull(names.name(13700));
		assertEquals(2, names.size());
	}

	@Test
	public void aSearchGivesTheNamesThatStartWithTheTextFirstThenTheNamesThatHoldIt()
	{
		SoundNames names = SoundNames.parse("10\tEYEGLO_COIN\n1015\t_100_DROP_COIN\n2112\tCOIN_SINGLE_1\n"
			+ "2114\tCOINS_JINGLE_1\n3925\tGE_TRADE_OK\n");

		assertEquals(Arrays.asList(2112, 2114, 10, 1015), ids(names.search("COIN", 10)));
		assertEquals(Arrays.asList(2112, 2114), ids(names.search("coin", 2)));
		assertEquals("Coin single 1", names.search("coin", 1).get(0).getName());
	}

	@Test
	public void aSearchWithDigitsGivesTheExactIdFirstThenTheIdsThatStartWithThem()
	{
		SoundNames names = SoundNames.parse("10\tEYEGLO_COIN\n1015\t_100_DROP_COIN\n2112\tCOIN_SINGLE_1\n"
			+ "2114\tCOINS_JINGLE_1\n3925\tGE_TRADE_OK\n");

		assertEquals(Arrays.asList(2114), ids(names.search("2114", 10)));
		assertEquals(Arrays.asList(2112, 2114), ids(names.search("211", 10)));
		assertEquals(Arrays.asList(10, 1015), ids(names.search("10", 10)));
	}

	@Test
	public void anEmptySearchGivesNoSounds()
	{
		SoundNames names = SoundNames.parse("2114\tCOINS_JINGLE_1\n");

		assertEquals(Arrays.asList(), ids(names.search("  ", 10)));
	}

	@Test
	public void thePluginHoldsTheNameOfEachSoundOfTheApi()
	{
		SoundNames names = SoundNames.load();

		assertEquals("Coins jingle 1", names.name(SoundEffectID.COINS_JINGLE_1));
		assertEquals("Ge trade ok", names.name(SoundEffectID.GE_TRADE_OK));
		assertEquals("Eyeglo battle fighting 1", names.name(SoundEffectID.EYEGLO_BATTLE_FIGHTING_1));
		assertTrue(names.size() > 13000);
	}

	@Test
	public void theFullListGivesEachSoundInIdOrder()
	{
		SoundNames names = SoundNames.parse("3925\tGE_TRADE_OK\n10\tEYEGLO_COIN\n2114\tCOINS_JINGLE_1\n");

		assertEquals(Arrays.asList(10, 2114, 3925), ids(names.all()));
		assertEquals("Eyeglo coin", names.all().get(0).getName());
	}

	@Test
	public void aSoundHasAPositionInTheFullListAndAnIdWithNoNameHasNone()
	{
		SoundNames names = SoundNames.parse("3925\tGE_TRADE_OK\n10\tEYEGLO_COIN\n2114\tCOINS_JINGLE_1\n");

		assertEquals(0, names.position(10));
		assertEquals(2, names.position(3925));
		assertEquals(-1, names.position(13700));
	}

	private static List<Integer> ids(List<Sound> sounds)
	{
		return sounds.stream().map(Sound::getId).collect(Collectors.toList());
	}
}
