package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NpcValues;
import com.dextermb.highlighter.npc.NpcName;
import com.dextermb.highlighter.npc.NpcNames;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class NpcRowsTest
{
	private static final NpcNames NAMES = NpcNames.parse("3028\tGOBLIN\n3106\tMAN\n8059\tVORKATH_SLEEPING\n8061\tVORKATH\n")
		.named(Arrays.asList(new NpcName(3028, "Goblin", 2, null), new NpcName(3106, "Man", 2, null),
			new NpcName(8059, "Vorkath", 0, null), new NpcName(8061, "Vorkath", 732, null)));
	private static final List<NpcValues> SCENE = Collections.singletonList(
		NpcValues.builder().id(8059).name("Vorkath").size(7).build());

	private static String shown(NpcRows rows)
	{
		StringBuilder text = new StringBuilder();
		for (NpcRows.Row row : rows.getRows())
		{
			text.append(row.getHeading() != null ? "# " + row.getHeading() : row.getNpc().getId() + " " + row.getNpc().getName())
				.append('\n');
		}
		return text.append("selected ").append(rows.getSelected()).append(", ").append(rows.getTotal()).toString();
	}

	@Test
	public void anEmptySearchShowsTheSceneThenEachNpcWithTheChosenNpcSelected()
	{
		assertEquals("# In the scene\n8059 Vorkath\n# All NPCs\n3028 Goblin\n3106 Man\n8059 Vorkath\n8061 Vorkath\n"
			+ "selected 6, 4 NPCs, 1 in the scene", shown(NpcRows.of(NAMES, SCENE, "", 8061)));
	}

	@Test
	public void theChosenNpcInTheSceneIsSelectedThere()
	{
		assertEquals(1, NpcRows.of(NAMES, SCENE, "", 8059).getSelected());
	}

	@Test
	public void anEmptySceneShowsNoHeadings()
	{
		assertEquals("3028 Goblin\n3106 Man\n8059 Vorkath\n8061 Vorkath\nselected 1, 4 NPCs",
			shown(NpcRows.of(NAMES, Collections.emptyList(), "", 3106)));
	}

	@Test
	public void aChosenIdWithNoNameGetsARowAtTheTop()
	{
		assertEquals("99999 Unknown NPC\n3028 Goblin\n3106 Man\n8059 Vorkath\n8061 Vorkath\nselected 0, 4 NPCs",
			shown(NpcRows.of(NAMES, Collections.emptyList(), "", 99999)));
	}

	@Test
	public void aSearchShowsTheMatchesInTheSceneThenTheOthersWithTheFirstSelected()
	{
		assertEquals("# In the scene\n8059 Vorkath\n# All NPCs\n8059 Vorkath\n8061 Vorkath\nselected 1, 2 NPCs, 1 in the scene",
			shown(NpcRows.of(NAMES, SCENE, "vork", 3106)));
	}

	@Test
	public void digitsWithNoMatchGetARowAtTheTop()
	{
		assertEquals("123 Unknown NPC\nselected 0, 0 NPCs", shown(NpcRows.of(NAMES, SCENE, "123", 3106)));
		assertEquals("3028 Goblin\nselected 0, 1 NPC", shown(NpcRows.of(NAMES, SCENE, "3028", 3106)));
	}

	@Test
	public void aSearchWithNoMatchHasNoRows()
	{
		assertEquals("selected -1, 0 NPCs", shown(NpcRows.of(NAMES, SCENE, "dragon", 3106)));
	}
}
