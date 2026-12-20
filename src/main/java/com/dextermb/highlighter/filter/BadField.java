package com.dextermb.highlighter.filter;

class BadField extends RuntimeException
{
	BadField(String reason)
	{
		super(reason);
	}
}
