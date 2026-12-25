package com.dextermb.highlighter;

interface PanelActions
{
	void newFilter(String name, String group);

	void importFilter();

	void setEnabled(String file, boolean on);

	void moveFilter(String file, String group, int index);

	void edit(String file);

	void newGroup();

	void renameGroup(String name, String wanted);

	void moveGroup(String name, int places);

	void deleteGroup(String name);

	void setCollapsed(String name, boolean collapsed);
}
