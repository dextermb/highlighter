package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.Filter;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterGroup;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.LoadResult;
import com.dextermb.highlighter.filter.NpcValues;
import com.google.gson.Gson;
import java.util.Collections;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class NpcTrackerTest
{
	private static final NpcValues GOBLIN = NpcValues.builder().id(3028).name("Goblin").level(2).size(1).build();
	private static final NpcValues MAN = NpcValues.builder().id(3106).name("Man").level(2).size(1).build();

	private final FilterLoader loader = new FilterLoader(new Gson());
	private final NpcTracker<String> tracker = new NpcTracker<>(new FilterEngine());

	private Filter whenName(String pattern, String styleNode)
	{
		LoadResult result = loader.load(("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'name', 'type': 'npc.name'},"
			+ " {'id': 'match', 'type': 'text.wildcard', 'pattern': '" + pattern + "'},"
			+ " {'id': 'style', " + styleNode + "}],"
			+ "'connections': [{'from': 'name.out', 'to': 'match.text'}, {'from': 'match.out', 'to': 'style.when'}]}")
			.replace('\'', '"'));
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return result.getFilter();
	}

	private Filter outlineGoblins()
	{
		return whenName("goblin*", "'type': 'npc.outline', 'colour': '#FF6A3D', 'width': 2, 'feather': 0");
	}

	private Filter hideMen()
	{
		return whenName("man", "'type': 'npc.hide'");
	}

	private void use(Filter... filters)
	{
		tracker.groupsChanged(Collections.singletonList(new FilterGroup("Test", java.util.Arrays.asList(filters))));
	}

	@Test
	public void anNpcThatSpawnsGetsTheResultOfTheFilters()
	{
		use(outlineGoblins(), hideMen());

		tracker.spawned("goblin", 0, GOBLIN);
		tracker.spawned("man", 0, MAN);

		assertNotNull(tracker.styled().get("goblin").getNpcOutline());
		assertFalse(tracker.styled().containsKey("man"));
		assertTrue(tracker.isHidden("man"));
		assertFalse(tracker.isHidden("goblin"));
	}

	@Test
	public void anNpcThatChangesItsFormGetsTheResultOfItsNewValues()
	{
		use(outlineGoblins(), hideMen());
		tracker.spawned("npc", 0, MAN);

		tracker.changed("npc", GOBLIN);

		assertTrue(tracker.styled().containsKey("npc"));
		assertFalse(tracker.isHidden("npc"));
	}

	@Test
	public void aDespawnedNpcIsNoLongerStyledOrHidden()
	{
		use(outlineGoblins(), hideMen());
		tracker.spawned("goblin", 0, GOBLIN);
		tracker.spawned("man", 0, MAN);

		tracker.despawned("goblin");
		tracker.despawned("man");

		assertTrue(tracker.styled().isEmpty());
		assertFalse(tracker.isHidden("man"));
		assertTrue(tracker.currentValues().isEmpty());
	}

	@Test
	public void anUnloadedWorldViewForgetsItsNpcsOnly()
	{
		use(outlineGoblins(), hideMen());
		tracker.spawned("boat goblin", 7, GOBLIN);
		tracker.spawned("boat man", 7, MAN);
		tracker.spawned("goblin", 0, GOBLIN);

		tracker.worldViewUnloaded(7);

		assertEquals(Collections.singleton("goblin"), tracker.styled().keySet());
		assertFalse(tracker.isHidden("boat man"));
		assertEquals(Collections.singletonList(GOBLIN), tracker.currentValues());
	}

	@Test
	public void aClearForgetsEachNpc()
	{
		use(outlineGoblins(), hideMen());
		tracker.spawned("goblin", 0, GOBLIN);
		tracker.spawned("man", 0, MAN);

		tracker.clear();

		assertTrue(tracker.styled().isEmpty());
		assertFalse(tracker.isHidden("man"));
		assertTrue(tracker.currentValues().isEmpty());
	}

	private Filter hideTheDead()
	{
		LoadResult result = loader.load(("{'format': 1, 'name': 'Dead', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'dead', 'type': 'npc.dead'}, {'id': 'hide', 'type': 'npc.hide'}],"
			+ "'connections': [{'from': 'dead.out', 'to': 'hide.when'}]}").replace('\'', '"'));
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return result.getFilter();
	}

	@Test
	public void eachTickReadsTheValuesOfEachNpcAgain()
	{
		use(hideTheDead());
		tracker.spawned("goblin", 0, GOBLIN);
		tracker.spawned("man", 0, MAN);

		tracker.tick(key -> "goblin".equals(key) ? GOBLIN.toBuilder().dead(true).build() : MAN);

		assertTrue(tracker.isHidden("goblin"));
		assertFalse(tracker.isHidden("man"));
	}

	@Test
	public void aTickKeepsTheOldValuesOfAnNpcThatGivesNone()
	{
		use(hideMen());
		tracker.spawned("man", 0, MAN);

		tracker.tick(key -> null);

		assertTrue(tracker.isHidden("man"));
	}

	@Test
	public void aChangeOfTheFiltersRunsThemAgainForEachNpc()
	{
		use(outlineGoblins());
		tracker.spawned("man", 0, MAN);

		use(hideMen());

		assertTrue(tracker.isHidden("man"));
	}

	@Test
	public void aChangeOfAnNpcThatTheTrackerDoesNotHoldDoesNothing()
	{
		use(outlineGoblins());

		tracker.changed("npc", GOBLIN);

		assertTrue(tracker.styled().isEmpty());
	}
}
