package com.dextermb.highlighter;

final class MenuHover
{
	static final int NONE = -1;
	private static final int HEADER_HEIGHT = 19;
	private static final int ROW_HEIGHT = 15;

	private MenuHover()
	{
	}

	static int index(int menuX, int menuY, int menuWidth, int entryCount, int mouseX, int mouseY)
	{
		int below = mouseY - menuY - HEADER_HEIGHT;
		if (below < 0 || mouseX <= menuX || mouseX >= menuX + menuWidth)
		{
			return NONE;
		}
		int index = entryCount - 1 - below / ROW_HEIGHT;
		return index < 0 ? NONE : index;
	}
}
