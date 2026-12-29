package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.TemplateEntry;
import com.google.gson.Gson;
import java.awt.Component;
import java.awt.Container;
import java.util.Collections;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class TemplatesViewTest
{
	private static final String TEMPLATE = "{\"format\":1,\"name\":\"Worth\",\"version\":1,"
		+ "\"nodes\":[{\"id\":\"price\",\"type\":\"item.gePrice\",\"x\":0,\"y\":0}],\"connections\":[]}";

	@Test
	public void theTemplatesTabShowsACardForASavedTemplate()
	{
		TemplatesView view = new TemplatesView(new Gson(), new TemplatesView.Listener()
		{
			@Override
			public void insert(TemplateEntry entry, boolean linked)
			{
			}

			@Override
			public void edit(TemplateEntry entry)
			{
			}

			@Override
			public void rename(TemplateEntry entry)
			{
			}

			@Override
			public void delete(TemplateEntry entry)
			{
			}
		});

		view.show(Collections.singletonList(new TemplateEntry("worth.json", "Worth", 1, TEMPLATE, Collections.emptyList())),
			Collections.singletonMap("worth.json", 0));

		assertTrue(named(view, "Worth, version 1"));
	}

	private static boolean named(Component component, String name)
	{
		if (component.getAccessibleContext() != null && name.equals(component.getAccessibleContext().getAccessibleName()))
		{
			return true;
		}
		if (component instanceof Container)
		{
			for (Component child : ((Container) component).getComponents())
			{
				if (named(child, name))
				{
					return true;
				}
			}
		}
		return false;
	}
}
