package com.dextermb.highlighter.npc;

import com.dextermb.highlighter.filter.NpcValues;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import net.runelite.api.gameval.NpcID;
import org.junit.Test;

public class NpcNamesTest
{
	private static final String TSV = "8025\tPOH_VORKATH_PET\n8029\tVORKATH_PET\n8059\tVORKATH_SLEEPING\n"
		+ "8061\tVORKATH\n3028\tGOBLIN\n3106\tMAN\n9999\tNOT_A_REAL_NPC\n";

	private static NpcNames named()
	{
		return NpcNames.parse(TSV).named(Arrays.asList(
			new NpcName(8025, "Vorki", 0, null),
			new NpcName(8029, "Vorki", 0, null),
			new NpcName(8059, "Vorkath", 0, null),
			new NpcName(8061, "Vorkath", 732, null),
			new NpcName(3028, "Goblin", 2, null),
			new NpcName(3106, "Man", 2, null),
			new NpcName(9999, "null", 0, null)));
	}

	private static List<Integer> ids(List<NpcName> names)
	{
		Integer[] ids = names.stream().map(NpcName::getId).toArray(Integer[]::new);
		return Arrays.asList(ids);
	}

	@Test
	public void beforeTheClientNamesComeARowShowsTheGamevalNameOnly()
	{
		NpcNames names = NpcNames.parse(TSV);

		assertEquals(new NpcName(8061, null, 0, "VORKATH"), names.row(8061));
		assertEquals(Arrays.asList(8061, 8029, 8059, 8025), ids(names.search("vorkath", 10)));
	}

	@Test
	public void aSearchGivesTheNamesThatStartWithTheTextFirstThenTheNamesThatHoldIt()
	{
		assertEquals(Arrays.asList(8025, 8029, 8059, 8061), ids(named().search("vork", 10)));
		assertEquals(Arrays.asList(8059, 8061, 8029, 8025), ids(named().search("vorkath", 10)));
		assertEquals(Collections.singletonList(8059), ids(named().search("sleeping", 10)));
		assertEquals(Collections.singletonList(8025), ids(named().search("vorki", 1)));
	}

	@Test
	public void aSearchWithDigitsGivesTheExactIdFirstThenTheIdsThatStartWithThem()
	{
		NpcNames names = NpcNames.parse("80\tA\n802\tB\n8025\tPOH_VORKATH_PET\n");

		assertEquals(Arrays.asList(802, 8025), ids(names.search("802", 10)));
	}

	@Test
	public void anIdWithNoClientNameIsNotInTheList()
	{
		assertEquals(Collections.emptyList(), named().search("not a real", 10));
		assertEquals(Collections.emptyList(), named().search("9999", 10));
		assertNull(named().row(9999));
	}

	@Test
	public void anEmptySearchGivesNoRows()
	{
		assertEquals(Collections.emptyList(), named().search("  ", 10));
	}

	@Test
	public void theSceneGivesOneRowForEachIdThatHoldsTheText()
	{
		List<NpcValues> scene = Arrays.asList(
			NpcValues.builder().id(3028).name("Goblin").level(2).build(),
			NpcValues.builder().id(8059).name("Vorkath").build(),
			NpcValues.builder().id(3028).name("Goblin").level(2).build());

		assertEquals(Arrays.asList(new NpcName(3028, "Goblin", 2, "GOBLIN"), new NpcName(8059, "Vorkath", 0, "VORKATH_SLEEPING")),
			named().scene(scene, ""));
		assertEquals(Collections.singletonList(new NpcName(8059, "Vorkath", 0, "VORKATH_SLEEPING")),
			named().scene(scene, "vork"));
		assertEquals(Collections.singletonList(new NpcName(3028, "Goblin", 2, "GOBLIN")),
			named().scene(scene, "3028"));
	}

	@Test
	public void thePluginHoldsTheGamevalNameOfEachNpcOfTheApi()
	{
		NpcNames names = NpcNames.load();

		assertEquals(17005, names.ids().size());
		assertEquals("GOBLIN", names.row(NpcID.GOBLIN).getConstant());
		assertEquals("MAN", names.row(NpcID.MAN).getConstant());
		assertEquals("VORKATH_SLEEPING", names.row(NpcID.VORKATH_SLEEPING).getConstant());
	}

	@Test
	public void theFullListGivesEachNamedNpcInIdOrder()
	{
		assertEquals(Arrays.asList(3028, 3106, 8025, 8029, 8059, 8061), ids(named().all()));
	}
}
