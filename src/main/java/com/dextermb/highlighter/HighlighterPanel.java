package com.dextermb.highlighter;

import com.dextermb.highlighter.library.LibraryRow;
import com.dextermb.highlighter.ui.Icons;
import com.dextermb.highlighter.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

class HighlighterPanel extends PluginPanel
{
	private static final int TEXT_WIDTH = 180;
	private static final int ERROR_WIDTH = 170;

	private final PanelActions actions;
	private final Rows rows = new Rows();
	private final List<JPanel> rowPanels = new ArrayList<>();
	private List<LibraryRow> shown = Collections.emptyList();
	private Set<String> open = Collections.emptySet();
	private int dragFrom = -1;
	private int dropAt = -1;

	HighlighterPanel(PanelActions actions)
	{
		this.actions = actions;
		setLayout(new BorderLayout(0, 12));
		setBorder(new EmptyBorder(12, 10, 12, 10));
		setBackground(Theme.SIDEBAR);

		JPanel top = column();
		JLabel title = Theme.label("Highlighter", Theme.TEXT, Font.BOLD, 16);
		title.setFont(FontManager.getRunescapeBoldFont());
		top.add(Theme.left(title));
		top.add(Box.createVerticalStrut(2));
		top.add(Theme.left(small("Filters run from top to bottom.", Theme.MUTED)));
		top.add(Box.createVerticalStrut(12));
		JPanel buttons = new JPanel(new GridLayout(1, 3, 4, 0));
		buttons.setOpaque(false);
		JButton create = button("New", "Make an empty filter", Theme.ACCENT, Theme.ON_ACCENT, Theme.ACCENT, this::askForName);
		create.setIcon(Icons.plus(Theme.ON_ACCENT));
		create.setIconTextGap(4);
		buttons.add(create);
		buttons.add(button("Import", "Copy a filter file into the filters folder", Theme.WINDOW, Theme.BODY, Theme.LINE, actions::importFilter));
		buttons.add(button("Folder", "Open the filters folder", Theme.WINDOW, Theme.BODY, Theme.LINE, actions::openFolder));
		buttons.setPreferredSize(new Dimension(0, 32));
		buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		top.add(Theme.left(buttons));
		add(top, BorderLayout.NORTH);

		JPanel middle = column();
		rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
		rows.setOpaque(false);
		middle.add(Theme.left(rows));
		middle.add(Box.createVerticalStrut(12));
		middle.add(Theme.left(help()));
		middle.add(Box.createVerticalStrut(16));
		middle.add(Theme.left(footer()));
		add(middle, BorderLayout.CENTER);
		show(Collections.emptyList());
	}

	void show(List<LibraryRow> list)
	{
		shown = list;
		render();
	}

	void showOpen(Set<String> files)
	{
		open = new HashSet<>(files);
		render();
	}

	private void render()
	{
		rows.removeAll();
		rowPanels.clear();
		if (shown.isEmpty())
		{
			rows.add(Theme.left(Theme.wrapped("No filters yet. Click New, or put a .json file in the filters folder.",
				Theme.MUTED, Font.PLAIN, 12, TEXT_WIDTH)));
		}
		for (int i = 0; i < shown.size(); i++)
		{
			JPanel panel = row(shown.get(i), i);
			rowPanels.add(panel);
			rows.add(Theme.left(panel));
			rows.add(Box.createVerticalStrut(4));
		}
		rows.revalidate();
		rows.repaint();
	}

	private JPanel row(LibraryRow row, int index)
	{
		boolean editing = open.contains(row.getFile());
		boolean broken = row.getError() != null;
		JPanel panel = new JPanel(new BorderLayout(0, 6));
		panel.setBackground(editing ? Theme.ACCENT_BACKGROUND : Theme.WINDOW);
		Color line = editing ? Theme.ACCENT : broken ? Theme.DANGER_BORDER : null;
		panel.setBorder(line == null ? new EmptyBorder(6, 2, 6, 6) : Theme.box(line, 5, 1, 5, 5));

		JPanel main = new JPanel(new BorderLayout(6, 0));
		main.setOpaque(false);
		JPanel left = new JPanel();
		left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
		left.setOpaque(false);
		JLabel handle = new JLabel(Icons.handle(editing ? Theme.FAINT : Theme.HANDLE));
		handle.setBorder(new EmptyBorder(0, 3, 0, 3));
		handle.setToolTipText("Drag to change the order");
		handle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		dragFrom(handle, index);
		left.add(handle);
		left.add(Box.createHorizontalStrut(4));
		JCheckBox on = new JCheckBox();
		on.setOpaque(false);
		on.setSelected(row.isEnabled());
		on.setToolTipText(row.isEnabled() ? "Turn this filter off" : "Turn this filter on");
		on.getAccessibleContext().setAccessibleName(row.getTitle() + " on");
		on.addActionListener(e -> actions.setEnabled(row.getFile(), on.isSelected()));
		left.add(on);
		main.add(left, BorderLayout.WEST);

		JPanel words = column();
		JLabel title = new JLabel(row.getTitle());
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(row.isEnabled() ? Theme.TEXT : Theme.MUTED);
		title.setToolTipText(row.getFile());
		words.add(Theme.left(title));
		words.add(Theme.left(plain(subtitle(row, editing), broken ? Theme.DANGER : editing ? Theme.WARNING : row.isEnabled() ? Theme.MUTED : Theme.FAINT)));
		main.add(words, BorderLayout.CENTER);

		JButton edit = new JButton(Icons.pencil(editing ? Theme.TEXT : Theme.MUTED));
		edit.setToolTipText("Edit " + row.getTitle());
		edit.getAccessibleContext().setAccessibleName("Edit " + row.getTitle());
		edit.setContentAreaFilled(false);
		edit.setBorderPainted(false);
		edit.setFocusPainted(false);
		edit.setPreferredSize(new Dimension(30, 30));
		edit.addActionListener(e -> actions.edit(row.getFile()));
		main.add(edit, BorderLayout.EAST);
		panel.add(main, BorderLayout.CENTER);

		if (broken)
		{
			JLabel error = Theme.wrapped(row.getError(), Theme.BODY, Font.PLAIN, 11, ERROR_WIDTH);
			error.setFont(FontManager.getRunescapeSmallFont());
			Theme.wrap(error, row.getError(), ERROR_WIDTH);
			error.setBorder(new EmptyBorder(0, 20, 2, 0));
			panel.add(error, BorderLayout.SOUTH);
		}
		panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
		return panel;
	}

	private static String subtitle(LibraryRow row, boolean editing)
	{
		if (row.getError() != null)
		{
			return "Error";
		}
		String flow = "stop".equals(row.getFlow()) ? "Stop" : "Pass";
		if (!row.isEnabled())
		{
			return "Off \u00b7 " + flow.toLowerCase(Locale.ROOT);
		}
		return editing ? flow + " \u00b7 editing" : flow;
	}

	private void dragFrom(JComponent handle, int index)
	{
		MouseAdapter mouse = new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				dragFrom = index;
			}

			@Override
			public void mouseDragged(MouseEvent e)
			{
				Point point = SwingUtilities.convertPoint(handle, e.getPoint(), rows);
				dropAt = dropIndex(point.y);
				rows.repaint();
			}

			@Override
			public void mouseReleased(MouseEvent e)
			{
				int from = dragFrom;
				int to = dropAt;
				dragFrom = -1;
				dropAt = -1;
				rows.repaint();
				if (from < 0 || to < 0 || to == from || to == from + 1)
				{
					return;
				}
				actions.move(shown.get(from).getFile(), to > from ? to - from - 1 : to - from);
			}
		};
		handle.addMouseListener(mouse);
		handle.addMouseMotionListener(mouse);
	}

	private int dropIndex(int y)
	{
		for (int i = 0; i < rowPanels.size(); i++)
		{
			JPanel panel = rowPanels.get(i);
			if (y < panel.getY() + panel.getHeight() / 2)
			{
				return i;
			}
		}
		return rowPanels.size();
	}

	private class Rows extends JPanel
	{
		@Override
		protected void paintChildren(Graphics g)
		{
			super.paintChildren(g);
			if (dragFrom < 0 || dropAt < 0 || rowPanels.isEmpty())
			{
				return;
			}
			JPanel last = rowPanels.get(rowPanels.size() - 1);
			int y = dropAt < rowPanels.size() ? rowPanels.get(dropAt).getY() - 3 : last.getY() + last.getHeight() + 1;
			g.setColor(Theme.ACCENT);
			g.fillRect(0, Math.max(0, y), getWidth(), 2);
		}
	}

	private JPanel help()
	{
		JPanel box = column();
		box.setOpaque(true);
		box.setBackground(Theme.WINDOW);
		box.setBorder(new EmptyBorder(10, 10, 10, 10));
		box.add(Theme.left(small("When two filters set the same property, the lower filter wins. A stop filter that matches"
			+ " ends the run for that item.", Theme.MUTED)));
		box.add(Box.createVerticalStrut(8));
		JLabel drag = small("Drag the handle to change the order.", Theme.MUTED);
		JPanel line = new JPanel(new BorderLayout(6, 0));
		line.setOpaque(false);
		line.add(new JLabel(Icons.handle(Theme.MUTED)), BorderLayout.WEST);
		Theme.wrap(drag, "Drag the handle to change the order.", TEXT_WIDTH - 14);
		line.add(drag, BorderLayout.CENTER);
		line.setMaximumSize(line.getPreferredSize());
		box.add(Theme.left(line));
		return box;
	}

	private JPanel footer()
	{
		JPanel footer = column();
		footer.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
			new EmptyBorder(10, 0, 0, 0)));
		JLabel watching = small("Watching the filters folder for changes", Theme.MUTED);
		watching.setIcon(Icons.dot(Theme.GOOD, 7));
		watching.setIconTextGap(6);
		Theme.wrap(watching, "Watching the filters folder for changes", TEXT_WIDTH);
		footer.add(Theme.left(watching));
		return footer;
	}

	private void askForName()
	{
		String name = JOptionPane.showInputDialog(this, "Name of the new filter:", "New filter", JOptionPane.PLAIN_MESSAGE);
		if (name != null && !name.trim().isEmpty())
		{
			actions.newFilter(name.trim());
		}
	}

	private static JLabel plain(String text, Color colour)
	{
		JLabel label = Theme.label(text, colour, Font.PLAIN, 12);
		label.setFont(FontManager.getRunescapeSmallFont());
		return label;
	}

	private static JLabel small(String text, Color colour)
	{
		JLabel label = Theme.label("", colour, Font.PLAIN, 12);
		label.setFont(FontManager.getRunescapeSmallFont());
		Theme.wrap(label, text, TEXT_WIDTH);
		return label;
	}

	private static JPanel column()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		return panel;
	}

	private static JButton button(String text, String tip, Color background, Color foreground, Color line, Runnable action)
	{
		JButton button = Theme.button(text, background, foreground, line);
		button.setToolTipText(tip);
		button.setBorder(BorderFactory.createLineBorder(line));
		button.addActionListener(e -> action.run());
		return button;
	}
}
