package com.dextermb.highlighter.filter;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

public enum OwnershipRule
{
	MINE("Mine", Ownership.SELF),
	MINE_AND_GROUP("Mine and my group", Ownership.SELF, Ownership.GROUP),
	ANYONE("Anyone's", Ownership.values());

	private final String name;
	private final Set<Ownership> allowed;

	OwnershipRule(String name, Ownership... allowed)
	{
		this.name = name;
		this.allowed = EnumSet.copyOf(Arrays.asList(allowed));
	}

	public boolean allows(Ownership ownership)
	{
		return ownership == null || allowed.contains(ownership);
	}

	@Override
	public String toString()
	{
		return name;
	}
}
