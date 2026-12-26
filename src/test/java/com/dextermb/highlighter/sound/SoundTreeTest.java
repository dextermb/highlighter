package com.dextermb.highlighter.sound;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class SoundTreeTest
{
	private final SoundFolders folders = new FakeSynth().game().read();
	private final SoundTree tree = new SoundTree(folders);

	private static List<String> shown(List<SoundTree.Row> rows)
	{
		List<String> lines = new ArrayList<>();
		for (SoundTree.Row row : rows)
		{
			String indent = "  ".repeat(row.getDepth());
			lines.add(indent + (row.getFolder() != null ? row.getFolder().getName() + "/" : row.getSound().getId() + ""));
		}
		return lines;
	}

	private SoundFolder folder(String name)
	{
		for (SoundTree.Row row : tree.rows())
		{
			if (row.getFolder() != null && row.getFolder().getName().equals(name))
			{
				return row.getFolder();
			}
		}
		throw new AssertionError("No folder " + name);
	}

	@Test
	public void withNoFolderOpenOnlyTheTopLevelShows()
	{
		assertEquals(Arrays.asList("atmospherics/", "interfaces/", "No folder/", "2741"), shown(tree.rows()));
	}

	@Test
	public void anOpenFolderShowsItsChildFoldersThenItsSoundsOneLevelDeeper()
	{
		tree.toggle(folder("interfaces"));
		tree.toggle(folder("grandexchange"));

		assertEquals(Arrays.asList("atmospherics/", "interfaces/", "  grandexchange/", "    3924", "    3925", "No folder/", "2741"),
			shown(tree.rows()));
	}

	@Test
	public void aSecondToggleClosesTheFolder()
	{
		tree.toggle(folder("atmospherics"));
		tree.toggle(folder("atmospherics"));

		assertEquals(Arrays.asList("atmospherics/", "interfaces/", "No folder/", "2741"), shown(tree.rows()));
	}

	@Test
	public void toShowASoundOpensOnlyThePathToItAndGivesItsRow()
	{
		tree.toggle(folder("atmospherics"));

		int index = tree.showSound(3925);

		assertEquals(Arrays.asList("atmospherics/", "interfaces/", "  grandexchange/", "    3924", "    3925", "No folder/", "2741"),
			shown(tree.rows()));
		assertEquals(4, index);
		assertEquals(true, tree.isOpen(folder("interfaces")));
		assertEquals(false, tree.isOpen(folder("atmospherics")));
	}

	@Test
	public void aSoundAtTheTopLevelOrInNoFolderShowsToo()
	{
		assertEquals(3, tree.showSound(2741));
		assertEquals(3, tree.showSound(10));
		assertEquals(Arrays.asList("atmospherics/", "interfaces/", "No folder/", "  10", "2741"), shown(tree.rows()));
	}

	@Test
	public void aSoundThatNoFolderHoldsGivesNoRow()
	{
		assertEquals(-1, tree.showSound(65000));
		assertEquals(Arrays.asList("atmospherics/", "interfaces/", "No folder/", "2741"), shown(tree.rows()));
	}

	@Test
	public void eachRowKnowsItsParentFolderRow()
	{
		tree.showSound(3925);

		assertEquals(2, tree.parent(4));
		assertEquals(1, tree.parent(2));
		assertEquals(-1, tree.parent(1));
		assertEquals(-1, tree.parent(6));
	}

	@Test
	public void onlyAnOpenFolderWithContentsHasAFirstChild()
	{
		tree.showSound(3925);

		assertEquals(2, tree.firstChild(1));
		assertEquals(3, tree.firstChild(2));
		assertEquals(-1, tree.firstChild(0));
		assertEquals(-1, tree.firstChild(4));
	}
}
