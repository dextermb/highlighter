package com.dextermb.highlighter.editor;

import java.util.function.BooleanSupplier;

final class EditorClose
{
	private EditorClose()
	{
	}

	static boolean closes(boolean clean, BooleanSupplier ask)
	{
		return clean || ask.getAsBoolean();
	}
}
