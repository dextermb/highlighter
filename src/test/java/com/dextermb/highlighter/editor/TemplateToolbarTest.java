package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.FilterUse;
import com.dextermb.highlighter.sound.SoundNames;
import com.google.gson.JsonElement;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import javax.swing.AbstractButton;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public class TemplateToolbarTest
{
	private final List<String> opened = new ArrayList<>();
	private final EditorView view = new EditorView("worth.json", true, SoundNames.parse(""), null, null, null, new EditorView.Listener()
	{
		@Override
		public void changed()
		{
		}

		@Override
		public void setting(String id, String key, JsonElement old, String text)
		{
		}

		@Override
		public void editAsJson()
		{
		}

		@Override
		public void save()
		{
		}

		@Override
		public void preview(boolean on)
		{
		}

		@Override
		public void delete()
		{
		}

		@Override
		public void play(int soundId, int volume)
		{
		}

		@Override
		public void saveAsTemplate(Set<String> ids, String name, boolean linked)
		{
		}

		@Override
		public void editTemplate(String file)
		{
		}

		@Override
		public void openFilter(String file)
		{
			opened.add(file);
		}
	});

	@Test
	public void theUsedInButtonOfATemplateOpensAMenuOfTheFiltersThatUseIt()
	{
		view.templateInfo(3, Arrays.asList(new FilterUse("drops.json", "Big drops", 2), new FilterUse("herbs.json", "Herbs", 1)));

		AbstractButton used = (AbstractButton) named(view, "Used in 2 filters");
		JPopupMenu menu = used.getComponentPopupMenu();
		item(menu, "Herbs").doClick();

		assertNotNull(item(menu, "Big drops"));
		assertEquals(Collections.singletonList("herbs.json"), opened);
	}

	@Test
	public void aTemplateThatNoFilterUsesHasNoMenu()
	{
		view.templateInfo(1, Collections.emptyList());

		assertNull(named(view, "Used in 2 filters"));
		assertNull(((AbstractButton) named(view, "Used in no filter")).getComponentPopupMenu());
	}

	private static JMenuItem item(JPopupMenu menu, String text)
	{
		for (Component component : menu.getComponents())
		{
			if (component instanceof JMenuItem && text.equals(((JMenuItem) component).getText()))
			{
				return (JMenuItem) component;
			}
		}
		return null;
	}

	private static Component named(Component component, String name)
	{
		if (component.isVisible() && component.getAccessibleContext() != null && name.equals(component.getAccessibleContext().getAccessibleName()))
		{
			return component;
		}
		if (component instanceof Container)
		{
			for (Component child : ((Container) component).getComponents())
			{
				Component found = named(child, name);
				if (found != null)
				{
					return found;
				}
			}
		}
		return null;
	}
}
