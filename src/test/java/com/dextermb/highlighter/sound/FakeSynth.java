package com.dextermb.highlighter.sound;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.gameval.DBTableID;

final class FakeSynth
{
	static final SoundNames NAMES = SoundNames.parse("10\tEYEGLO_COIN\n2112\tCOIN_SINGLE_1\n2114\tCOINS_JINGLE_1\n"
		+ "2741\tDEFAULT\n3924\tGE_COLLECT_COINS\n3925\tGE_TRADE_OK\n");

	private final Map<String, Object[]> table = new HashMap<>();
	private final List<Integer> rows = new ArrayList<>();
	private boolean pairs;

	FakeSynth eachTupleIsOnePair()
	{
		pairs = true;
		return this;
	}

	FakeSynth row(int row, String name, Object[] folders, Object[] sounds, Object[] parent)
	{
		rows.add(row);
		table.put(row + "/" + DBTableID.Synth.COL_NAME + "/0", new Object[]{name});
		table.put(row + "/" + DBTableID.Synth.COL_SUB_MENU + "/0", folders);
		if (pairs)
		{
			for (int i = 0; i < sounds.length; i++)
			{
				table.put(row + "/" + DBTableID.Synth.COL_SYNTH + "/" + i, new Object[]{"synth_" + sounds[i], sounds[i]});
			}
		}
		else
		{
			table.put(row + "/" + DBTableID.Synth.COL_SYNTH + "/0", Arrays.stream(sounds).map(id -> "synth_" + id).toArray());
			table.put(row + "/" + DBTableID.Synth.COL_SYNTH + "/1", sounds);
		}
		table.put(row + "/" + DBTableID.Synth.COL_PARENT_DIRECTORY + "/0", parent);
		return this;
	}

	FakeSynth game()
	{
		return row(4365, "synth", new Object[]{4495, 4401}, new Object[]{2741}, new Object[0])
			.row(4495, "interfaces", new Object[]{4496}, new Object[0], new Object[]{4365})
			.row(4496, "grandexchange", new Object[0], new Object[]{3925, 3924}, new Object[]{4495})
			.row(4401, "atmospherics", new Object[0], new Object[]{2114, 2112}, new Object[]{4365});
	}

	SoundFolders read()
	{
		return SoundFolders.read(rows, (row, column, tuple) -> table.getOrDefault(row + "/" + column + "/" + tuple, new Object[0]), NAMES);
	}

	SoundFolders readLikeTheClient()
	{
		return SoundFolders.read(rows, (row, column, tuple) ->
		{
			Object[] value = table.get(row + "/" + column + "/" + tuple);
			if (value == null || value.length == 0)
			{
				throw new NullPointerException("Cannot load from object array");
			}
			return value;
		}, NAMES);
	}

	static List<String> names(List<SoundFolder> folders)
	{
		List<String> names = new ArrayList<>();
		folders.forEach(folder -> names.add(folder.getName()));
		return names;
	}
}
