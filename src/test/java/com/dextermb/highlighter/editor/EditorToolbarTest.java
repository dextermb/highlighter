package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.NewFilter;
import com.dextermb.highlighter.sound.SoundNames;
import com.dextermb.highlighter.ui.Theme;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Set;
import java.util.function.IntPredicate;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.LookAndFeel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import net.runelite.client.ui.laf.RuneLiteLAF;
import org.junit.AfterClass;
import static org.junit.Assert.assertTrue;
import org.junit.BeforeClass;
import org.junit.Test;

public class EditorToolbarTest
{
	private static LookAndFeel previous;
	private static JComponent bar;
	private static BufferedImage image;

	@BeforeClass
	public static void renderTheToolbar() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			previous = UIManager.getLookAndFeel();
			RuneLiteLAF.setup();
			Gson gson = new Gson();
			EditorView view = new EditorView("bones.json", false, SoundNames.parse(""), null, null, null, new NoListener());
			Graph graph = Graph.parse(gson, NewFilter.json(gson, "Hide:Bones"));
			graph.setFlow("stop");
			view.use(graph);
			bar = (JComponent) ((BorderLayout) view.getLayout()).getLayoutComponent(BorderLayout.NORTH);
			bar.setSize(new Dimension(1100, bar.getPreferredSize().height));
			layOut(bar);
			image = new BufferedImage(bar.getWidth(), bar.getHeight(), BufferedImage.TYPE_INT_RGB);
			Graphics2D graphics = image.createGraphics();
			bar.printAll(graphics);
			graphics.dispose();
		});
	}

	@AfterClass
	public static void restoreTheLookAndFeel() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			try
			{
				UIManager.setLookAndFeel(previous);
			}
			catch (Exception e)
			{
				throw new IllegalStateException(e);
			}
		});
	}

	@Test
	public void theStopButtonSitsInTheMiddleOfTheFlowSwitch()
	{
		Rectangle flow = inner(switchPanel());
		int accent = Theme.ACCENT.getRGB() & 0xffffff;
		assertCentred("the Stop button", flow, rgb -> rgb == accent);
	}

	@Test
	public void theTextOfTheNameFieldSitsInTheMiddleOfItsBox()
	{
		assertCentred("the name", inner(first(JTextField.class)), EditorToolbarTest::light);
	}

	@Test
	public void theTextOfTheStateResetsBoxSitsInTheMiddleOfItsBox()
	{
		Rectangle box = inner(first(JComboBox.class));
		box.width = box.width / 2;
		assertCentred("the state reset", box, EditorToolbarTest::light);
	}

	private static boolean light(int rgb)
	{
		return (rgb >> 16 & 0xff) > 0x80 && (rgb >> 8 & 0xff) > 0x80 && (rgb & 0xff) > 0x80;
	}

	private static <T extends Component> T first(Class<T> type)
	{
		for (Component component : bar.getComponents())
		{
			if (type.isInstance(component))
			{
				return type.cast(component);
			}
		}
		throw new AssertionError("The toolbar has no " + type.getSimpleName());
	}

	private static void assertCentred(String what, Rectangle area, IntPredicate ink)
	{
		int top = -1;
		int bottom = -1;
		for (int y = area.y; y < area.y + area.height; y++)
		{
			for (int x = area.x; x < area.x + area.width; x++)
			{
				if (ink.test(image.getRGB(x, y) & 0xffffff))
				{
					top = top < 0 ? y : top;
					bottom = y;
					break;
				}
			}
		}
		assertTrue(what + " is not drawn", top >= 0);
		int above = top - area.y;
		int below = area.y + area.height - 1 - bottom;
		assertTrue(what + " has " + above + " px above it and " + below + " px below it", Math.abs(above - below) <= 1);
	}

	private static Rectangle inner(Component component)
	{
		Rectangle bounds = SwingUtilities.convertRectangle(component.getParent(), component.getBounds(), bar);
		return new Rectangle(bounds.x + 1, bounds.y + 1, bounds.width - 2, bounds.height - 2);
	}

	private static JPanel switchPanel()
	{
		for (Component component : bar.getComponents())
		{
			if (component instanceof JPanel && ((JPanel) component).getComponentCount() > 0
				&& ((JPanel) component).getComponent(0) instanceof JToggleButton)
			{
				return (JPanel) component;
			}
		}
		throw new AssertionError("The toolbar has no flow switch");
	}

	private static void layOut(Container container)
	{
		container.doLayout();
		for (Component child : container.getComponents())
		{
			if (child instanceof Container)
			{
				layOut((Container) child);
			}
		}
	}

	private static class NoListener implements EditorView.Listener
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
		}
	}
}
