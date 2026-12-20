package com.dextermb.highlighter;

interface PanelActions
{
	void newFilter(String name);

	void importFilter();

	void openFolder();

	void setEnabled(String file, boolean on);

	void move(String file, int places);

	void edit(String file);
}
