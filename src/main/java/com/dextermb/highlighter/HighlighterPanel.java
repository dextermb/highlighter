package com.dextermb.highlighter;

import com.dextermb.highlighter.library.GroupNames;
import com.dextermb.highlighter.library.GroupRow;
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
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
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
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

class HighlighterPanel extends PluginPanel
{
	private static final int TEXT_WIDTH = 180;
	private static final int ERROR_WIDTH = 160;
	private static final int ROW_INDENT = 10;

	private final PanelActions actions;
	private final Groups groups = new Groups();
	private final List<GroupView> views = new ArrayList<>();
	private List<GroupRow> shown = Collections.emptyList();
	private Set<String> open = Collections.emptySet();
	private String renaming;
	private String renameProblem;
	private boolean rendering;
	private String draggedFile;
	private String draggedGroup;
	private int dropGroup = -1;
	private int dropIndex = -1;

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
		top.add(Theme.left(small("Filters run from top to bottom. A stop ends its own group only.", Theme.MUTED)));
		top.add(Box.createVerticalStrut(12));
		JPanel buttons = new JPanel(new GridLayout(1, 2, 4, 0));
		buttons.setOpaque(false);
		JButton create = button("New group", "Add an empty group at the bottom", Theme.ACCENT, Theme.ON_ACCENT, Theme.ACCENT, actions::newGroup);
		create.setIcon(Icons.plus(Theme.ON_ACCENT));
		create.setIconTextGap(4);
		buttons.add(create);
		buttons.add(button("Import", "Copy a filter file into the filters folder", Theme.WINDOW, Theme.BODY, Theme.LINE, actions::importFilter));
		buttons.setPreferredSize(new Dimension(0, 32));
		buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		top.add(Theme.left(buttons));
		add(top, BorderLayout.NORTH);

		JPanel middle = column();
		groups.setLayout(new BoxLayout(groups, BoxLayout.Y_AXIS));
		groups.setOpaque(false);
		middle.add(Theme.left(groups));
		middle.add(Box.createVerticalStrut(12));
		middle.add(Theme.left(help()));
		middle.add(Box.createVerticalStrut(16));
		middle.add(Theme.left(footer()));
		add(middle, BorderLayout.CENTER);
		show(Collections.emptyList());
	}

	void show(List<GroupRow> list)
	{
		shown = list;
		if (renaming != null && index(renaming) < 0)
		{
			renaming = null;
			renameProblem = null;
		}
		render();
	}

	void showOpen(Set<String> files)
	{
		open = new HashSet<>(files);
		render();
	}

	void startRename(String group)
	{
		renaming = group;
		renameProblem = null;
		render();
	}

	private void render()
	{
		rendering = true;
		groups.removeAll();
		views.clear();
		for (int i = 0; i < shown.size(); i++)
		{
			GroupRow group = shown.get(i);
			GroupView view = new GroupView(group);
			views.add(view);
			view.header = header(group, i);
			groups.add(Theme.left(view.header));
			if (group.getName().equals(renaming) && renameProblem != null)
			{
				JLabel problem = plain(renameProblem, Theme.DANGER);
				problem.setBorder(new EmptyBorder(2, 26, 0, 0));
				groups.add(Theme.left(problem));
			}
			groups.add(Box.createVerticalStrut(4));
			if (!group.isCollapsed())
			{
				if (group.getRows().isEmpty())
				{
					view.dropArea = dropArea();
					groups.add(Theme.left(indented(view.dropArea)));
					groups.add(Box.createVerticalStrut(4));
				}
				for (LibraryRow row : group.getRows())
				{
					JPanel panel = row(row);
					view.rows.add(panel);
					groups.add(Theme.left(indented(panel)));
					groups.add(Box.createVerticalStrut(4));
				}
			}
			groups.add(Box.createVerticalStrut(6));
		}
		groups.revalidate();
		groups.repaint();
		rendering = false;
	}

	private JPanel header(GroupRow group, int index)
	{
		JPanel header = new JPanel(new BorderLayout(4, 0));
		header.setBackground(Theme.WINDOW);
		header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
			new EmptyBorder(4, 2, 4, 2)));

		JPanel left = new JPanel();
		left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
		left.setOpaque(false);
		JLabel handle = new JLabel(Icons.handle(Theme.HANDLE));
		handle.setBorder(new EmptyBorder(0, 3, 0, 3));
		handle.setToolTipText("Drag to move the group");
		handle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		dragGroup(handle, group.getName());
		left.add(handle);
		JButton collapse = iconButton(Icons.chevron(Theme.MUTED, !group.isCollapsed()),
			(group.isCollapsed() ? "Expand " : "Collapse ") + group.getName());
		collapse.addActionListener(e -> actions.setCollapsed(group.getName(), !group.isCollapsed()));
		left.add(collapse);
		header.add(left, BorderLayout.WEST);

		if (group.getName().equals(renaming))
		{
			header.add(nameField(group.getName()), BorderLayout.CENTER);
		}
		else
		{
			JLabel name = new JLabel(group.getName());
			name.setFont(FontManager.getRunescapeBoldFont());
			name.setForeground(Theme.TEXT);
			name.setToolTipText("Double-click to rename");
			name.addMouseListener(new MouseAdapter()
			{
				@Override
				public void mouseClicked(MouseEvent e)
				{
					if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2)
					{
						startRename(group.getName());
					}
				}
			});
			header.add(name, BorderLayout.CENTER);

			JPanel right = new JPanel();
			right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
			right.setOpaque(false);
			right.add(plain(String.valueOf(group.getRows().size()), Theme.MUTED));
			right.add(Box.createHorizontalStrut(2));
			JButton add = iconButton(Icons.plus(Theme.MUTED), "New filter in " + group.getName());
			add.addActionListener(e -> askForName(group.getName()));
			right.add(add);
			JButton more = iconButton(Icons.more(Theme.MUTED), group.getName() + " menu");
			more.addActionListener(e -> menu(group, index).show(more, 0, more.getHeight()));
			right.add(more);
			header.add(right, BorderLayout.EAST);
		}

		header.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				popup(e);
			}

			@Override
			public void mouseReleased(MouseEvent e)
			{
				popup(e);
			}

			private void popup(MouseEvent e)
			{
				if (e.isPopupTrigger() && !group.getName().equals(renaming))
				{
					menu(group, index).show(header, e.getX(), e.getY());
				}
			}
		});
		header.setMaximumSize(new Dimension(Integer.MAX_VALUE, header.getPreferredSize().height));
		return header;
	}

	private JTextField nameField(String name)
	{
		JTextField field = Theme.field(name, false);
		field.setFont(FontManager.getRunescapeBoldFont());
		field.setBorder(Theme.box(renameProblem != null ? Theme.DANGER_BORDER : Theme.ACCENT, 2, 6, 2, 6));
		field.getAccessibleContext().setAccessibleName("Group name");
		field.addActionListener(e -> commitRename(name, field.getText()));
		field.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel-rename");
		field.getActionMap().put("cancel-rename", new javax.swing.AbstractAction()
		{
			@Override
			public void actionPerformed(java.awt.event.ActionEvent e)
			{
				renaming = null;
				renameProblem = null;
				render();
			}
		});
		field.addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusLost(FocusEvent e)
			{
				if (!rendering && name.equals(renaming))
				{
					commitRename(name, field.getText());
				}
			}
		});
		SwingUtilities.invokeLater(() ->
		{
			field.requestFocusInWindow();
			field.selectAll();
		});
		return field;
	}

	private void commitRename(String name, String wanted)
	{
		List<String> others = new ArrayList<>();
		for (GroupRow group : shown)
		{
			if (!group.getName().equals(name))
			{
				others.add(group.getName());
			}
		}
		String problem = GroupNames.problem(wanted, others);
		if (problem != null)
		{
			renameProblem = problem;
			render();
			return;
		}
		renaming = null;
		renameProblem = null;
		render();
		if (!wanted.trim().equals(name))
		{
			actions.renameGroup(name, wanted);
		}
	}

	private JPopupMenu menu(GroupRow group, int index)
	{
		JPopupMenu menu = new JPopupMenu();
		menu.add(item("Rename", () -> startRename(group.getName())));
		menu.add(item("New filter in this group", () -> askForName(group.getName())));
		if (shown.size() > 1)
		{
			menu.addSeparator();
			if (index > 0)
			{
				menu.add(item("Move group up", () -> actions.moveGroup(group.getName(), -1)));
			}
			if (index < shown.size() - 1)
			{
				menu.add(item("Move group down", () -> actions.moveGroup(group.getName(), 1)));
			}
			menu.addSeparator();
			JMenuItem delete = item("Delete group\u2026", () -> confirmDelete(group, index));
			delete.setForeground(Theme.DANGER);
			menu.add(delete);
		}
		return menu;
	}

	private void confirmDelete(GroupRow group, int index)
	{
		String target = shown.get(index > 0 ? index - 1 : index + 1).getName();
		int count = group.getRows().size();
		String message = "Delete the group '" + group.getName() + "'? ";
		if (count == 0)
		{
			message += "It has no filters.";
		}
		else
		{
			message += (count == 1 ? "Its filter moves" : "Its " + count + " filters move") + " to '" + target + "'. No filter is deleted.";
		}
		Object[] options = {"Delete group", "Cancel"};
		int choice = JOptionPane.showOptionDialog(this, message, "Delete group", JOptionPane.DEFAULT_OPTION,
			JOptionPane.WARNING_MESSAGE, null, options, options[1]);
		if (choice == 0)
		{
			actions.deleteGroup(group.getName());
		}
	}

	private JPanel row(LibraryRow row)
	{
		boolean editing = open.contains(row.getFile());
		boolean broken = row.getError() != null;
		JPanel panel = new JPanel(new BorderLayout(0, 6));
		panel.setBackground(editing ? Theme.ACCENT_BACKGROUND : Theme.PANEL);
		Color line = editing ? Theme.ACCENT : broken ? Theme.DANGER_BORDER : null;
		panel.setBorder(line == null ? new EmptyBorder(6, 2, 6, 6) : Theme.box(line, 5, 1, 5, 5));

		JPanel main = new JPanel(new BorderLayout(6, 0));
		main.setOpaque(false);
		JPanel left = new JPanel();
		left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
		left.setOpaque(false);
		JLabel handle = new JLabel(Icons.handle(editing ? Theme.FAINT : Theme.HANDLE));
		handle.setBorder(new EmptyBorder(0, 3, 0, 3));
		handle.setToolTipText("Drag to change the order or the group");
		handle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		dragFilter(handle, row.getFile());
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

		JButton edit = iconButton(Icons.pencil(editing ? Theme.TEXT : Theme.MUTED), "Edit " + row.getTitle());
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

	private JComponent dropArea()
	{
		JLabel label = small("No filters. Drag a filter here, or click +.", Theme.MUTED);
		JPanel area = new JPanel(new BorderLayout());
		area.setOpaque(false);
		area.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createDashedBorder(Theme.MENU_LINE, 3, 3),
			new EmptyBorder(8, 8, 8, 8)));
		area.add(label, BorderLayout.CENTER);
		area.setMaximumSize(new Dimension(Integer.MAX_VALUE, area.getPreferredSize().height));
		return area;
	}

	private void dragFilter(JComponent handle, String file)
	{
		MouseAdapter mouse = new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				draggedFile = file;
			}

			@Override
			public void mouseDragged(MouseEvent e)
			{
				Point point = SwingUtilities.convertPoint(handle, e.getPoint(), groups);
				filterTarget(point.y);
				groups.repaint();
			}

			@Override
			public void mouseReleased(MouseEvent e)
			{
				int group = dropGroup;
				int index = dropIndex;
				endDrag();
				if (group < 0 || index < 0)
				{
					return;
				}
				GroupRow target = shown.get(group);
				int from = place(target, file);
				if (from >= 0 && (index == from || index == from + 1))
				{
					return;
				}
				actions.moveFilter(file, target.getName(), from >= 0 && from < index ? index - 1 : index);
			}
		};
		handle.addMouseListener(mouse);
		handle.addMouseMotionListener(mouse);
	}

	private void dragGroup(JComponent handle, String name)
	{
		MouseAdapter mouse = new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				draggedGroup = name;
			}

			@Override
			public void mouseDragged(MouseEvent e)
			{
				Point point = SwingUtilities.convertPoint(handle, e.getPoint(), groups);
				dropGroup = groupTarget(point.y);
				groups.repaint();
			}

			@Override
			public void mouseReleased(MouseEvent e)
			{
				int to = dropGroup;
				endDrag();
				int from = index(name);
				if (from < 0 || to < 0 || to == from || to == from + 1)
				{
					return;
				}
				actions.moveGroup(name, to > from ? to - from - 1 : to - from);
			}
		};
		handle.addMouseListener(mouse);
		handle.addMouseMotionListener(mouse);
	}

	private void endDrag()
	{
		draggedFile = null;
		draggedGroup = null;
		dropGroup = -1;
		dropIndex = -1;
		groups.repaint();
	}

	private void filterTarget(int y)
	{
		for (int i = 0; i < views.size(); i++)
		{
			GroupView view = views.get(i);
			if (y > view.bottom() + 4 && i < views.size() - 1)
			{
				continue;
			}
			dropGroup = i;
			dropIndex = view.rows.size();
			for (int r = 0; r < view.rows.size(); r++)
			{
				JPanel row = view.rows.get(r);
				if (y < top(row) + row.getHeight() / 2)
				{
					dropIndex = r;
					break;
				}
			}
			if (view.group.isCollapsed())
			{
				dropIndex = view.group.getRows().size();
			}
			return;
		}
	}

	private int groupTarget(int y)
	{
		for (int i = 0; i < views.size(); i++)
		{
			GroupView view = views.get(i);
			if (y < (top(view.header) + view.bottom()) / 2)
			{
				return i;
			}
		}
		return views.size();
	}

	private int top(JComponent component)
	{
		return SwingUtilities.convertPoint(component.getParent(), component.getLocation(), groups).y;
	}

	private static int place(GroupRow group, String file)
	{
		for (int i = 0; i < group.getRows().size(); i++)
		{
			if (group.getRows().get(i).getFile().equals(file))
			{
				return i;
			}
		}
		return -1;
	}

	private int index(String group)
	{
		for (int i = 0; i < shown.size(); i++)
		{
			if (shown.get(i).getName().equals(group))
			{
				return i;
			}
		}
		return -1;
	}

	private final class GroupView
	{
		private final GroupRow group;
		private final List<JPanel> rows = new ArrayList<>();
		private JPanel header;
		private JComponent dropArea;

		private GroupView(GroupRow group)
		{
			this.group = group;
		}

		private int bottom()
		{
			JComponent last = !rows.isEmpty() ? rows.get(rows.size() - 1) : dropArea != null ? dropArea : header;
			return top(last) + last.getHeight();
		}
	}

	private class Groups extends JPanel
	{
		@Override
		protected void paintChildren(Graphics g)
		{
			super.paintChildren(g);
			g.setColor(Theme.ACCENT);
			if (draggedGroup != null && dropGroup >= 0 && !views.isEmpty())
			{
				int y = dropGroup < views.size() ? top(views.get(dropGroup).header) - 4 : views.get(views.size() - 1).bottom() + 2;
				g.fillRect(0, Math.max(0, y), getWidth(), 2);
			}
			if (draggedFile == null || dropGroup < 0 || dropGroup >= views.size())
			{
				return;
			}
			GroupView view = views.get(dropGroup);
			if (view.group.isCollapsed() || view.rows.isEmpty())
			{
				JComponent box = view.dropArea != null ? view.dropArea : view.header;
				g.drawRect(ROW_INDENT, top(box), getWidth() - ROW_INDENT - 1, box.getHeight() - 1);
				g.drawRect(ROW_INDENT + 1, top(box) + 1, getWidth() - ROW_INDENT - 3, box.getHeight() - 3);
				return;
			}
			int y = dropIndex < view.rows.size() ? top(view.rows.get(dropIndex)) - 3 : view.bottom() + 1;
			g.fillRect(ROW_INDENT, Math.max(0, y), getWidth() - ROW_INDENT, 2);
		}
	}

	private JPanel help()
	{
		JPanel box = column();
		box.setOpaque(true);
		box.setBackground(Theme.WINDOW);
		box.setBorder(new EmptyBorder(10, 10, 10, 10));
		box.add(Theme.left(small("When two filters set the same property, the lower filter wins. A stop filter that matches"
			+ " ends the run of its own group for that item.", Theme.MUTED)));
		box.add(Box.createVerticalStrut(8));
		JLabel drag = small("Drag a handle to move a filter or a group.", Theme.MUTED);
		JPanel line = new JPanel(new BorderLayout(6, 0));
		line.setOpaque(false);
		line.add(new JLabel(Icons.handle(Theme.MUTED)), BorderLayout.WEST);
		Theme.wrap(drag, "Drag a handle to move a filter or a group.", TEXT_WIDTH - 14);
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

	private void askForName(String group)
	{
		String name = JOptionPane.showInputDialog(this, "Name of the new filter:", "New filter in " + group, JOptionPane.PLAIN_MESSAGE);
		if (name != null && !name.trim().isEmpty())
		{
			actions.newFilter(name.trim(), group);
		}
	}

	private static JPanel indented(JComponent component)
	{
		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setOpaque(false);
		wrapper.setBorder(new EmptyBorder(0, ROW_INDENT, 0, 0));
		wrapper.add(component, BorderLayout.CENTER);
		wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, wrapper.getPreferredSize().height));
		return wrapper;
	}

	private static JMenuItem item(String text, Runnable action)
	{
		JMenuItem item = new JMenuItem(text);
		item.addActionListener(e -> action.run());
		return item;
	}

	private static JButton iconButton(Icon icon, String name)
	{
		JButton button = new JButton(icon);
		button.setToolTipText(name);
		button.getAccessibleContext().setAccessibleName(name);
		button.setContentAreaFilled(false);
		button.setBorderPainted(false);
		button.setFocusPainted(false);
		button.setMargin(new java.awt.Insets(0, 0, 0, 0));
		button.setPreferredSize(new Dimension(22, 22));
		return button;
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
