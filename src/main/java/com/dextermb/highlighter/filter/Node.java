package com.dextermb.highlighter.filter;

interface Node
{
	default Object output(Evaluation evaluation)
	{
		return null;
	}

	default boolean style(Evaluation evaluation, Display display)
	{
		return false;
	}
}
