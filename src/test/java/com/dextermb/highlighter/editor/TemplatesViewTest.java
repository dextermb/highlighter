package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.FilterUse;
import com.dextermb.highlighter.library.TemplateEntry;
import com.google.gson.Gson;
import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public class TemplatesViewTest
{
	private static final String TEMPLATE = "{\"format\":1,\"name\":\"Worth\",\"version\":1,"
		+ "\"nodes\":[{\"id\":\"price\",\"type\":\"item.gePrice\",\"x\":0,\"y\":0}],\"connections\":[]}";
	private static final TemplateEntry WORTH = new TemplateEntry("worth.json", "Worth", 1, TEMPLATE, Collections.emptyList());

	private final List<String> opened = new ArrayList<>();
	private final TemplatesView view = new TemplatesView(new Gson(), "drops.json", new TemplatesView.Listener()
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

		@Override
		public void openFilter(String file)
		{
			opened.add(file);
		}
	});

	@Test
	public void theTemplatesTabShowsACardForASavedTemplate()
	{
		view.show(Collections.singletonList(WORTH), Collections.emptyMap());

		assertNotNull(named(view, "Worth, version 1"));
	}

	@Test
	public void theDetailOfATemplateLinksToEachFilterThatUsesIt()
	{
		view.show(Collections.singletonList(WORTH), Collections.singletonMap("worth.json",
			Arrays.asList(new FilterUse("drops.json", "Big drops", 2), new FilterUse("herbs.json", "Herbs", 1))));
		press(named(view, "Worth, version 1"));

		((AbstractButton) named(view, "Open the filter Herbs")).doClick();

		assertNotNull(named(view, "Open the filter Big drops, the filter of this window"));
		assertNotNull(text(view, "2 filters \u00b7 3 instances"));
		assertNotNull(text(view, "2 instances"));
		assertEquals(Collections.singletonList("herbs.json"), opened);
	}

	@Test
	public void theEndOfARowLinesUpWithThePaddingOfTheBox()
	{
		view.show(Collections.singletonList(WORTH), Collections.singletonMap("worth.json",
			Collections.singletonList(new FilterUse("drops.json", "Big drops", 1))));
		press(named(view, "Worth, version 1"));
		Component row = named(view, "Open the filter Big drops, the filter of this window");
		row.setSize(row.getPreferredSize());
		layOut(row);

		Rectangle tag = SwingUtilities.convertRectangle(text(row, "This window").getParent(), text(row, "This window").getBounds(), row);

		assertEquals(row.getWidth() - 10, tag.x + tag.width);
		assertEquals(row.getHeight() / 2.0, tag.getCenterY(), 1.0);
	}

	private static void layOut(Component component)
	{
		component.doLayout();
		if (component instanceof Container)
		{
			for (Component child : ((Container) component).getComponents())
			{
				layOut(child);
			}
		}
	}

	@Test
	public void theListOfFiltersScrollsWhenItHasMoreThanSixFilters()
	{
		List<FilterUse> six = new ArrayList<>();
		for (int i = 1; i <= 6; i++)
		{
			six.add(new FilterUse("f" + i + ".json", "Filter " + i, 1));
		}
		view.show(Collections.singletonList(WORTH), Collections.singletonMap("worth.json", six));
		press(named(view, "Worth, version 1"));
		assertNull(SwingUtilities.getAncestorOfClass(JScrollPane.class, named(view, "Open the filter Filter 6")));

		List<FilterUse> seven = new ArrayList<>(six);
		seven.add(new FilterUse("f7.json", "Filter 7", 1));
		view.show(Collections.singletonList(WORTH), Collections.singletonMap("worth.json", seven));

		assertNotNull(SwingUtilities.getAncestorOfClass(JScrollPane.class, named(view, "Open the filter Filter 7")));
	}

	@Test
	public void theDetailOfATemplateThatNoFilterUsesSaysSo()
	{
		view.show(Collections.singletonList(WORTH), Collections.emptyMap());
		press(named(view, "Worth, version 1"));

		assertNotNull(text(view, "No filter"));
	}

	private static Component text(Component component, String text)
	{
		if (component instanceof JLabel && text.equals(((JLabel) component).getText()))
		{
			return component;
		}
		if (component instanceof Container)
		{
			for (Component child : ((Container) component).getComponents())
			{
				Component found = text(child, text);
				if (found != null)
				{
					return found;
				}
			}
		}
		return null;
	}

	private static void press(Component card)
	{
		MouseEvent press = new MouseEvent(card, MouseEvent.MOUSE_PRESSED, 0, 0, 10, 10, 1, false, MouseEvent.BUTTON1);
		for (MouseListener listener : card.getMouseListeners())
		{
			listener.mousePressed(press);
		}
	}

	private static Component named(Component component, String name)
	{
		if (component.getAccessibleContext() != null && name.equals(component.getAccessibleContext().getAccessibleName()))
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
