package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class StateTest
{
	private static final ItemValues RUNE = ItemValues.builder().name("Nature rune").quantity(1).build();
	private static final ItemValues BONES = ItemValues.builder().name("Bones").quantity(1).build();

	private final FilterLoader loader = new FilterLoader(new Gson());
	private final FilterEngine engine = new FilterEngine();

	private Filter load(String json)
	{
		LoadResult result = loader.load(json.replace('\'', '"'));
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return result.getFilter();
	}

	private Filter runeCounter(String scope, String counterId, long atLeast)
	{
		return load("{'format': 1, 'name': 'Runes seen', 'flow': 'pass', 'stateScope': '" + scope + "',"
			+ "'nodes': ["
			+ "  {'id': 'name', 'type': 'item.name'},"
			+ "  {'id': 'rune', 'type': 'text.wildcard', 'pattern': '*rune*'},"
			+ "  {'id': '" + counterId + "', 'type': 'state.counter'},"
			+ "  {'id': 'min', 'type': 'number', 'value': " + atLeast + "},"
			+ "  {'id': 'enough', 'type': 'compare.greaterOrEqual'},"
			+ "  {'id': 'hit', 'type': 'style.label', 'text': 'hit'}"
			+ "],"
			+ "'connections': ["
			+ "  {'from': 'name.out', 'to': 'rune.text'},"
			+ "  {'from': 'rune.out', 'to': '" + counterId + ".count'},"
			+ "  {'from': '" + counterId + ".out', 'to': 'enough.left'},"
			+ "  {'from': 'min.out', 'to': 'enough.right'},"
			+ "  {'from': 'enough.out', 'to': 'hit.when'}"
			+ "]}");
	}

	private boolean hits(Filter filter)
	{
		return "hit".equals(engine.apply(Collections.singletonList(filter), BONES).getLabel());
	}

	private void appear(Filter filter, ItemValues item, int times)
	{
		for (int i = 0; i < times; i++)
		{
			engine.appeared(Collections.singletonList(filter), item);
		}
	}

	@Test
	public void aFilterThatLoadsAgainFromTheSameFileKeepsItsState()
	{
		FilterStates states = new FilterStates();
		Filter first = runeCounter("session", "seen", 2);
		states.attach("runes.json", first);
		appear(first, RUNE, 2);

		Filter again = runeCounter("session", "seen", 2);
		states.attach("runes.json", again);

		assertTrue(hits(again));
	}

	@Test
	public void clearingOneScopeClearsTheStateOfThoseFiltersOnly()
	{
		FilterStates states = new FilterStates();
		Filter bank = runeCounter("bank", "seen", 1);
		Filter logout = runeCounter("logout", "seen", 1);
		states.attach("bank.json", bank);
		states.attach("logout.json", logout);
		appear(bank, RUNE, 1);
		appear(logout, RUNE, 1);

		states.clear(StateScope.BANK);

		assertFalse(hits(bank));
		assertTrue(hits(logout));
	}

	private static FilterState counted(String nodeId, int times)
	{
		FilterState state = new FilterState();
		for (int i = 0; i < times; i++)
		{
			state.addToCounter(nodeId);
		}
		return state;
	}

	@Test
	public void aCountBeforeTheSavedStateLoadsAddsToTheSavedCount()
	{
		FilterStates states = new FilterStates();
		Filter drops = runeCounter("persisted", "seen", 4);
		states.attach("drops.json", drops);
		states.accountChanged("account-a");
		appear(drops, RUNE, 1);

		states.loaded("account-a", Collections.singletonMap("drops.json", counted("seen", 3)));

		assertTrue(hits(drops));
	}

	@Test
	public void aVariableSetBeforeTheLoadWinsAndAnUnsetVariableTakesTheSavedValue()
	{
		FilterStates states = new FilterStates();
		Filter drops = runeCounter("persisted", "seen", 1);
		states.attach("drops.json", drops);
		states.accountChanged("account-a");
		drops.getState().setVariable("pending", 5);
		FilterState saved = new FilterState();
		saved.setVariable("pending", 9);
		saved.setVariable("saved", 7);

		states.loaded("account-a", Collections.singletonMap("drops.json", saved));

		assertEquals(Long.valueOf(5), drops.getState().variable("pending"));
		assertEquals(Long.valueOf(7), drops.getState().variable("saved"));
	}

	@Test
	public void anAccountChangeGivesTheOldPersistedStatesToSaveThenClearsThem()
	{
		FilterStates states = new FilterStates();
		Filter drops = runeCounter("persisted", "seen", 1);
		Filter session = runeCounter("session", "seen", 1);
		states.attach("drops.json", drops);
		states.attach("session.json", session);
		states.accountChanged("account-a");
		appear(drops, RUNE, 2);
		appear(session, RUNE, 2);

		SavedStates save = states.accountChanged("account-b");

		assertEquals("account-a", save.getAccount());
		assertEquals(Collections.singleton("drops.json"), save.getStates().keySet());
		assertEquals(2, save.getStates().get("drops.json").counter("seen"));
		assertFalse(hits(drops));
		assertTrue(hits(session));
	}

	@Test
	public void aLoadForAnAccountThatIsNoLongerCurrentIsIgnored()
	{
		FilterStates states = new FilterStates();
		Filter drops = runeCounter("persisted", "seen", 1);
		states.attach("drops.json", drops);
		states.accountChanged("account-a");
		states.accountChanged("account-b");

		states.loaded("account-a", Collections.singletonMap("drops.json", counted("seen", 3)));

		assertFalse(hits(drops));
	}

	@Test
	public void theFirstAccountHasNothingToSave()
	{
		assertNull(new FilterStates().accountChanged("account-a"));
	}

	@Test
	public void theLoaderReadsTheStateScopeOfTheFilter()
	{
		assertEquals(StateScope.LOGOUT, runeCounter("logout", "seen", 1).getStateScope());
		assertEquals(StateScope.BANK, runeCounter("bank", "seen", 1).getStateScope());
		assertEquals(StateScope.SESSION, runeCounter("session", "seen", 1).getStateScope());
		assertEquals(StateScope.PERSISTED, runeCounter("persisted", "seen", 1).getStateScope());
	}

	@Test
	public void aVariableKeepsTheValueOfTheLastStackThatSetsIt()
	{
		Filter filter = load("{'format': 1, 'name': 'Last rune stack', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': ["
			+ "  {'id': 'name', 'type': 'item.name'},"
			+ "  {'id': 'rune', 'type': 'text.wildcard', 'pattern': '*rune*'},"
			+ "  {'id': 'qty', 'type': 'item.quantity'},"
			+ "  {'id': 'last', 'type': 'state.variable'},"
			+ "  {'id': 'fifty', 'type': 'number', 'value': 50},"
			+ "  {'id': 'same', 'type': 'compare.equals'},"
			+ "  {'id': 'hit', 'type': 'style.label', 'text': 'hit'}"
			+ "],"
			+ "'connections': ["
			+ "  {'from': 'name.out', 'to': 'rune.text'},"
			+ "  {'from': 'rune.out', 'to': 'last.set'},"
			+ "  {'from': 'qty.out', 'to': 'last.value'},"
			+ "  {'from': 'last.out', 'to': 'same.left'},"
			+ "  {'from': 'fifty.out', 'to': 'same.right'},"
			+ "  {'from': 'same.out', 'to': 'hit.when'}"
			+ "]}");
		List<Filter> filters = Collections.singletonList(filter);
		assertFalse(hits(filter));

		engine.appeared(filters, ItemValues.builder().name("Nature rune").quantity(50).build());
		engine.appeared(filters, ItemValues.builder().name("Bones").quantity(7).build());

		assertTrue(hits(filter));
	}

	@Test
	public void aCounterCountsTheStacksThatAppearWhileItsInputIsTrue()
	{
		Filter filter = runeCounter("session", "seen", 2);
		List<Filter> filters = Collections.singletonList(filter);

		engine.appeared(filters, RUNE);
		engine.appeared(filters, BONES);
		assertFalse(hits(filter));

		engine.appeared(filters, RUNE);
		assertTrue(hits(filter));
	}

	@Test
	public void aForgottenFilterIsNotInTheStatesToSave()
	{
		FilterStates states = new FilterStates();
		states.attach("drops.json", runeCounter("persisted", "seen", 1));
		states.attach("herbs.json", runeCounter("persisted", "seen", 1));
		states.accountChanged("account-a");

		states.forget("drops.json");

		assertEquals(Collections.singleton("herbs.json"), states.persisted().getStates().keySet());
	}
}
