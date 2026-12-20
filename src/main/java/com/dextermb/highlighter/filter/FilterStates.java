package com.dextermb.highlighter.filter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class FilterStates
{
	private final Map<String, FilterState> states = new HashMap<>();
	private final Map<String, StateScope> scopes = new HashMap<>();
	private String account;

	public void attach(String file, Filter filter)
	{
		filter.setState(states.computeIfAbsent(file, f -> new FilterState()));
		scopes.put(file, filter.getStateScope());
	}

	public void forget(String file)
	{
		states.remove(file);
		scopes.remove(file);
	}

	public void clear(StateScope scope)
	{
		scopes.forEach((file, fileScope) ->
		{
			if (fileScope == scope)
			{
				states.get(file).clear();
			}
		});
	}

	public SavedStates accountChanged(String account)
	{
		SavedStates save = persisted();
		clear(StateScope.PERSISTED);
		this.account = account;
		return save;
	}

	public SavedStates persisted()
	{
		if (account == null)
		{
			return null;
		}
		Map<String, FilterState> copies = new HashMap<>();
		scopes.forEach((file, scope) ->
		{
			if (scope == StateScope.PERSISTED)
			{
				copies.put(file, states.get(file).copy());
			}
		});
		return new SavedStates(account, copies);
	}

	public void loaded(String account, Map<String, FilterState> saved)
	{
		if (!Objects.equals(account, this.account))
		{
			return;
		}
		saved.forEach((file, state) -> states.computeIfAbsent(file, f -> new FilterState()).addSaved(state));
	}
}
