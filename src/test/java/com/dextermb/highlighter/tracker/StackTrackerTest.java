package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.Filter;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterGroup;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.LoadResult;
import com.dextermb.highlighter.filter.Ownership;
import com.dextermb.highlighter.filter.OwnershipRule;
import com.google.gson.Gson;
import java.util.Collections;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class StackTrackerTest
{
	private final FilterLoader loader = new FilterLoader(new Gson());
	private final StackTracker<String, String> tracker = new StackTracker<>(new FilterEngine());

	private Filter load(String json)
	{
		LoadResult result = loader.load(json.replace('\'', '"'));
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return result.getFilter();
	}

	private Filter labelWhen(String condition, String conditionWires)
	{
		return load("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [" + condition + ", {'id': 'hit', 'type': 'style.label', 'text': 'hit'}],"
			+ "'connections': [" + conditionWires + "]}");
	}

	private Filter runes()
	{
		return labelWhen("{'id': 'name', 'type': 'item.name'}, {'id': 'rune', 'type': 'text.wildcard', 'pattern': '*rune*'}",
			"{'from': 'name.out', 'to': 'rune.text'}, {'from': 'rune.out', 'to': 'hit.when'}");
	}

	private static ItemValues item(String name, int quantity)
	{
		return ItemValues.builder().name(name).quantity(quantity).build();
	}

	private Display display(String key)
	{
		return tracker.stacks().stream().filter(s -> s.getKey().equals(key)).findFirst()
			.orElseThrow(AssertionError::new).getDisplay();
	}

	@Test
	public void aStackThatAppearsGetsTheResultOfTheFilters()
	{
		tracker.filtersChanged(Collections.singletonList(runes()));

		tracker.spawned("a", 0, "tile-a", item("Nature rune", 10), Despawn.NO_TIMER, 5);

		assertEquals("hit", display("a").getLabel());
	}

	@Test
	public void aStopInOneGroupLetsTheNextGroupStyleTheStack()
	{
		Filter stopRunes = load("{'format': 1, 'name': 'Stop', 'flow': 'stop', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'name', 'type': 'item.name'}, {'id': 'rune', 'type': 'text.wildcard', 'pattern': '*rune*'},"
			+ "{'id': 'hit', 'type': 'style.label', 'text': 'first'}],"
			+ "'connections': [{'from': 'name.out', 'to': 'rune.text'}, {'from': 'rune.out', 'to': 'hit.when'}]}");
		Filter always = load("{'format': 1, 'name': 'Always', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true}, {'id': 'hit', 'type': 'style.label', 'text': 'second'}],"
			+ "'connections': [{'from': 'yes.out', 'to': 'hit.when'}]}");
		tracker.groupsChanged(java.util.Arrays.asList(
			new FilterGroup("foo bar", Collections.singletonList(stopRunes)),
			new FilterGroup("Rares", Collections.singletonList(always))));

		tracker.spawned("a", 0, "tile-a", item("Nature rune", 10), Despawn.NO_TIMER, 5);

		assertEquals("second", display("a").getLabel());
	}

	private Filter runesSeenAtLeast(int count)
	{
		return labelWhen("{'id': 'name', 'type': 'item.name'}, {'id': 'rune', 'type': 'text.wildcard', 'pattern': '*rune*'},"
				+ "{'id': 'seen', 'type': 'state.counter'}, {'id': 'min', 'type': 'number', 'value': " + count + "},"
				+ "{'id': 'enough', 'type': 'compare.greaterOrEqual'}",
			"{'from': 'name.out', 'to': 'rune.text'}, {'from': 'rune.out', 'to': 'seen.count'},"
				+ "{'from': 'seen.out', 'to': 'enough.left'}, {'from': 'min.out', 'to': 'enough.right'},"
				+ "{'from': 'enough.out', 'to': 'hit.when'}");
	}

	@Test
	public void aSpawnAddsToTheStateAndEveryStackSeesTheNewState()
	{
		tracker.filtersChanged(Collections.singletonList(runesSeenAtLeast(2)));

		tracker.spawned("a", 0, "tile-a", item("Nature rune", 10), Despawn.NO_TIMER, 5);
		tracker.spawned("b", 0, "tile-b", item("Law rune", 10), Despawn.NO_TIMER, 5);

		assertEquals("hit", display("a").getLabel());
		assertEquals("hit", display("b").getLabel());
	}

	private Filter quantityAbove(int quantity)
	{
		return labelWhen("{'id': 'qty', 'type': 'item.quantity'}, {'id': 'min', 'type': 'number', 'value': " + quantity + "},"
				+ "{'id': 'big', 'type': 'compare.greater'}",
			"{'from': 'qty.out', 'to': 'big.left'}, {'from': 'min.out', 'to': 'big.right'}, {'from': 'big.out', 'to': 'hit.when'}");
	}

	@Test
	public void aQuantityChangeRunsTheFiltersAgainForThatStack()
	{
		tracker.filtersChanged(Collections.singletonList(quantityAbove(100)));
		tracker.spawned("a", 0, "tile-a", item("Coins", 50), Despawn.NO_TIMER, 5);

		tracker.quantityChanged("a", 150);

		assertEquals("hit", display("a").getLabel());
		assertEquals(150, tracker.stacks().iterator().next().getValues().getQuantity());
	}

	@Test
	public void aChangeOfTheFiltersRunsThemAgainForEachStack()
	{
		tracker.spawned("a", 0, "tile-a", item("Nature rune", 10), Despawn.NO_TIMER, 5);

		tracker.filtersChanged(Collections.singletonList(runes()));

		assertEquals("hit", display("a").getLabel());
	}

	private java.util.Set<String> keys()
	{
		java.util.Set<String> keys = new java.util.HashSet<>();
		tracker.stacks().forEach(stack -> keys.add(stack.getKey()));
		return keys;
	}

	@Test
	public void aDespawnRemovesTheStack()
	{
		tracker.spawned("a", 0, "tile-a", item("Bones", 1), Despawn.NO_TIMER, 5);
		tracker.spawned("b", 0, "tile-b", item("Bones", 1), Despawn.NO_TIMER, 5);

		tracker.despawned("a");

		assertEquals(Collections.singleton("b"), keys());
	}

	@Test
	public void anUnloadOfAWorldViewRemovesTheStacksOfThatViewOnly()
	{
		tracker.spawned("land", 0, "tile-a", item("Bones", 1), Despawn.NO_TIMER, 5);
		tracker.spawned("boat", 7, "tile-b", item("Bones", 1), Despawn.NO_TIMER, 5);

		tracker.worldViewUnloaded(0);

		assertEquals(Collections.singleton("boat"), keys());
	}

	private Filter despawnsWithin(int ticks)
	{
		return labelWhen("{'id': 'left', 'type': 'item.ticksToDespawn'}, {'id': 'max', 'type': 'number', 'value': " + ticks + "},"
				+ "{'id': 'soon', 'type': 'compare.lessOrEqual'}",
			"{'from': 'left.out', 'to': 'soon.left'}, {'from': 'max.out', 'to': 'soon.right'}, {'from': 'soon.out', 'to': 'hit.when'}");
	}

	@Test
	public void eachTickRunsTheFiltersWithTheTicksLeftBeforeTheDespawn()
	{
		tracker.filtersChanged(Collections.singletonList(despawnsWithin(10)));
		tracker.spawned("a", 0, "tile-a", item("Bones", 1), 100, 0);
		tracker.spawned("spawn", 0, "tile-b", item("Bucket", 1), Despawn.NO_TIMER, 0);

		tracker.tick(89);
		assertEquals(null, display("a").getLabel());

		tracker.tick(90);
		assertEquals("hit", display("a").getLabel());
		assertEquals(null, display("spawn").getLabel());
	}

	@Test
	public void eachStackGivesItsSoundAtItsVolumeAndNotificationOnceOnly()
	{
		java.util.List<String> alerts = new java.util.ArrayList<>();
		tracker.setAlerts(new Alerts()
		{
			@Override
			public void sound(int soundId, int volume)
			{
				alerts.add("sound " + soundId + " at " + volume);
			}

			@Override
			public void notify(String message)
			{
				alerts.add("notify " + message);
			}
		});
		tracker.filtersChanged(Collections.singletonList(load("{'format': 1, 'name': 'Test', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [{'id': 'yes', 'type': 'boolean', 'value': true},"
			+ "{'id': 'ding', 'type': 'style.sound', 'soundId': 3925, 'volume': 100}, {'id': 'tell', 'type': 'style.notification', 'message': 'Loot'}],"
			+ "'connections': [{'from': 'yes.out', 'to': 'ding.when'}, {'from': 'yes.out', 'to': 'tell.when'}]}")));

		tracker.spawned("a", 0, "tile-a", item("Bones", 1), Despawn.NO_TIMER, 5);
		tracker.spawned("b", 0, "tile-b", item("Bones", 1), Despawn.NO_TIMER, 5);
		tracker.tick(6);

		assertEquals(java.util.Arrays.asList("sound 3925 at 127", "notify Loot", "sound 3925 at 127", "notify Loot"), alerts);
	}

	@Test
	public void theCurrentValuesOfEachStackIncludeTheTicksLeft()
	{
		tracker.spawned("a", 0, "tile-a", item("Bones", 1), 100, 0);
		tracker.spawned("b", 0, "tile-b", item("Coins", 50), Despawn.NO_TIMER, 0);
		tracker.tick(40);

		java.util.List<ItemValues> values = tracker.currentValues();

		assertEquals(2, values.size());
		assertEquals("Bones", values.get(0).getName());
		assertEquals(Integer.valueOf(60), values.get(0).getTicksToDespawn());
		assertEquals(null, values.get(1).getTicksToDespawn());
	}

	private TrackedStack<String, String> stack(String key)
	{
		return tracker.stacks().stream().filter(s -> s.getKey().equals(key)).findFirst()
			.orElseThrow(AssertionError::new);
	}

	@Test
	public void aStackKeepsTheTickWhenThePluginFirstSawIt()
	{
		tracker.spawned("a", 0, "tile-a", item("Bones", 1), 205, 5);
		tracker.tick(6);

		assertEquals(5, stack("a").getFirstTick());
	}

	@Test
	public void theTicksLeftCountDownWithEachTick()
	{
		tracker.spawned("a", 0, "tile-a", item("Bones", 1), 205, 5);
		tracker.tick(105);

		assertEquals(Integer.valueOf(100), tracker.ticksLeft(stack("a")));
	}

	@Test
	public void aStackWithNoTimerHasNoTicksLeft()
	{
		tracker.spawned("a", 0, "tile-a", item("Candle", 1), Despawn.NO_TIMER, 5);

		assertEquals(null, tracker.ticksLeft(stack("a")));
	}

	@Test
	public void aChangeOfTheOwnershipRuleChangesTheStacksOnTheGroundAtOnce()
	{
		tracker.filtersChanged(Collections.singletonList(runes()));
		tracker.spawned("a", 0, "tile-a", ItemValues.builder().name("Nature rune").quantity(10)
			.ownership(Ownership.OTHER).build(), Despawn.NO_TIMER, 5);

		tracker.setOwnershipRule(OwnershipRule.MINE);
		assertNull(display("a").getLabel());

		tracker.setOwnershipRule(OwnershipRule.ANYONE);
		assertEquals("hit", display("a").getLabel());
	}
}
