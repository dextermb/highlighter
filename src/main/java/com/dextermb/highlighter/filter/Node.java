package com.dextermb.highlighter.filter;

import java.util.Collections;
import java.util.Set;

interface Node
{
	default Set<String> outputs()
	{
		return Collections.singleton("out");
	}

	default Object output(Evaluation evaluation)
	{
		return null;
	}

	default Runnable appeared(Evaluation evaluation)
	{
		return null;
	}

	default boolean style(Evaluation evaluation, Display display)
	{
		return false;
	}

	default Integer lookupId()
	{
		return null;
	}
}
