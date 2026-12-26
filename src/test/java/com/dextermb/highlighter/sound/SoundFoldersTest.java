package com.dextermb.highlighter.sound;

import java.util.Arrays;
import java.util.List;
import static com.dextermb.highlighter.sound.FakeSynth.names;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class SoundFoldersTest
{
	@Test
	public void theTopLevelHoldsTheFoldersAndSoundsOfTheRootButNotTheRoot()
	{
		SoundFolder top = new FakeSynth().game().read().top();

		assertEquals(Arrays.asList("atmospherics", "interfaces", "No folder"), names(top.getFolders()));
		assertEquals(Arrays.asList(new Sound(2741, "Default")), top.getSounds());
		assertEquals(Arrays.asList("grandexchange"), names(top.getFolders().get(1).getFolders()));
	}

	@Test
	public void aNamedSoundThatNoFolderHoldsIsInNoFolder()
	{
		List<SoundFolder> top = new FakeSynth().game().read().top().getFolders();

		assertEquals(Arrays.asList(new Sound(10, "Eyeglo coin")), top.get(top.size() - 1).getSounds());
	}

	@Test
	public void aReadWithNoRowsGivesAnEmptyTree()
	{
		SoundFolders folders = new FakeSynth().read();

		assertEquals(0, folders.top().getFolders().size());
		assertEquals(0, folders.top().getSounds().size());
		assertEquals(true, folders.isEmpty());
	}

	@Test
	public void thePathOfASoundGivesTheFoldersFromTheTopLevel()
	{
		SoundFolders folders = new FakeSynth().game().read();

		assertEquals(Arrays.asList("interfaces", "grandexchange"), names(folders.path(3925)));
		assertEquals(Arrays.asList("No folder"), names(folders.path(10)));
		assertEquals(Arrays.asList(), names(folders.path(2741)));
		assertEquals(Arrays.asList(), names(folders.path(65000)));
	}

	@Test
	public void aSoundInTwoFoldersOpensInTheFirstFolderInNameOrder()
	{
		SoundFolders folders = new FakeSynth()
			.row(4365, "synth", new Object[]{4495, 4401}, new Object[0], new Object[0])
			.row(4495, "interfaces", new Object[0], new Object[]{2114}, new Object[]{4365})
			.row(4401, "atmospherics", new Object[0], new Object[]{2114}, new Object[]{4365})
			.read();

		assertEquals(Arrays.asList("atmospherics"), names(folders.path(2114)));
	}

	@Test
	public void theCountOfAFolderHoldsTheSoundsOfItsChildFolders()
	{
		List<SoundFolder> top = new FakeSynth().game().read().top().getFolders();

		assertEquals(2, top.get(0).getCount());
		assertEquals(2, top.get(1).getCount());
		assertEquals(1, top.get(2).getCount());
	}

	@Test
	public void aColumnWithNoValueThatThrowsInTheClientReadsAsEmpty()
	{
		SoundFolders folders = new FakeSynth().game().readLikeTheClient();

		assertEquals(Arrays.asList("atmospherics", "interfaces", "No folder"), names(folders.top().getFolders()));
		assertEquals(Arrays.asList("interfaces", "grandexchange"), names(folders.path(3925)));
	}

	@Test
	public void eachSoundOfAFolderReadsAlsoWhenEachTupleIsOneNameAndIdPair()
	{
		SoundFolders folders = new FakeSynth().eachTupleIsOnePair().game().readLikeTheClient();

		SoundFolder grandExchange = folders.path(3925).get(1);
		assertEquals(Arrays.asList(new Sound(3924, "Ge collect coins"), new Sound(3925, "Ge trade ok")), grandExchange.getSounds());
		assertEquals(Arrays.asList(new Sound(2741, "Default")), folders.top().getSounds());
	}
}
