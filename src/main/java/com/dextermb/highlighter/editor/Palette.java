package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import com.dextermb.highlighter.ui.FilledButton;
import com.dextermb.highlighter.ui.Icons;
import com.dextermb.highlighter.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.TransferHandler;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

class Palette extends JPanel
{
	private static final int TEXT_WIDTH = 190;

	private final Consumer<String> add;
	private final JTextField search = Theme.field("", false);
	private final JLabel result = Theme.label(" ", Theme.MUTED, Font.PLAIN, 12);
	private final JPanel groups = new JPanel();
	private final JPanel details = new JPanel();
	private final PaletteFolds folds = new PaletteFolds();
	private final List<Item> items = new ArrayList<>();
	private String focusedKey;

	Palette(Consumer<String> add)
	{
		super(new BorderLayout(0, 10));
		this.add = add;
		setBackground(Theme.PANEL);
		setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(14, 14, 14, 14)));
		setPreferredSize(new Dimension(220, 400));
		search.setToolTipText("Search nodes");
		search.putClientProperty("JTextField.placeholderText", "Search nodes");
		search.getAccessibleContext().setAccessibleName("Search nodes");
		search.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				searched();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				searched();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				searched();
			}
		});
		bind(search, "first-row", KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), () -> focusItem(0));

		JPanel top = column();
		top.add(Theme.left(search));
		top.add(Box.createVerticalStrut(8));
		top.add(Theme.left(result));
		add(top, BorderLayout.NORTH);

		groups.setLayout(new BoxLayout(groups, BoxLayout.Y_AXIS));
		groups.setBackground(Theme.PANEL);
		JPanel holder = new FitWidth();
		holder.setBackground(Theme.PANEL);
		holder.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
		holder.add(groups, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(holder, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(null);
		scroll.getViewport().setBackground(Theme.PANEL);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		add(scroll, BorderLayout.CENTER);

		details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
		details.setOpaque(false);
		add(details, BorderLayout.SOUTH);
		rebuild();
		showDetails(null);
	}

	private void searched()
	{
		String query = search.getText().trim();
		if (!query.isEmpty())
		{
			folds.found(NodeLabels.palette(NodeCatalog.types(), query).keySet());
		}
		rebuild();
	}

	private void rebuild()
	{
		groups.removeAll();
		items.clear();
		String query = search.getText().trim();
		Map<String, List<String>> palette = NodeLabels.palette(NodeCatalog.types(), query);
		int count = palette.values().stream().mapToInt(List::size).sum();
		Theme.wrap(result, query.isEmpty() ? "Drag a node to the canvas, or select it and press Enter." : NodeLabels.found(count, query),
			TEXT_WIDTH);
		if (palette.isEmpty())
		{
			emptyState();
		}
		for (Map.Entry<String, List<String>> group : palette.entrySet())
		{
			String heading = group.getKey();
			boolean open = folds.isOpen(heading);
			Item header = new Item("group:" + heading, true);
			header.setLayout(new BorderLayout(7, 0));
			header.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 6));
			JLabel name = Theme.overline(heading, Theme.MUTED);
			name.setIcon(new Pair(Icons.chevron(Theme.MUTED, open), Glyphs.heading(heading, Theme.MUTED, 14)));
			name.setIconTextGap(7);
			header.add(name, BorderLayout.CENTER);
			header.add(Theme.label(String.valueOf(group.getValue().size()), Theme.FAINT, Font.PLAIN, 11), BorderLayout.EAST);
			header.getAccessibleContext().setAccessibleName(heading + ", " + group.getValue().size() + (group.getValue().size() == 1 ? " node" : " nodes"));
			header.getAccessibleContext().setAccessibleDescription(open ? "Open. Press Enter to fold." : "Folded. Press Enter to open.");
			header.action = () ->
			{
				folds.toggle(heading);
				rebuild();
			};
			fixedHeight(header, 30);
			groups.add(Theme.left(header));
			if (open)
			{
				for (String type : group.getValue())
				{
					groups.add(Theme.left(row(type)));
				}
			}
			groups.add(Box.createVerticalStrut(4));
		}
		groups.revalidate();
		groups.repaint();
		Item focused = items.stream().filter(item -> item.key.equals(focusedKey)).findFirst().orElse(null);
		if (focused != null && SwingUtilities.isDescendingFrom(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner(), this))
		{
			focused.requestFocusInWindow();
		}
	}

	private void emptyState()
	{
		String query = search.getText().trim();
		groups.add(Theme.left(Theme.wrapped("To find items by name, add Wildcard match and set its pattern, for example *" + query + "*.",
			Theme.MUTED, Font.PLAIN, 12, TEXT_WIDTH - 24)));
		groups.add(Box.createVerticalStrut(10));
		JButton wildcard = Theme.button("Add Wildcard match", Theme.FIELD, Theme.BODY, Theme.FIELD_LINE);
		wildcard.addActionListener(e -> add.accept("text.wildcard"));
		groups.add(Theme.left(wildcard));
		groups.add(Box.createVerticalStrut(8));
		JButton clear = Theme.button("Clear search", Theme.PANEL, Theme.BODY, Theme.FIELD_LINE);
		clear.addActionListener(e ->
		{
			search.setText("");
			search.requestFocusInWindow();
		});
		groups.add(Theme.left(clear));
	}

	private Item row(String type)
	{
		Item row = new Item(type, false);
		row.setLayout(new BorderLayout(8, 0));
		row.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 10));
		row.add(Theme.label(NodeLabels.name(type), Theme.BODY, Font.PLAIN, 12), BorderLayout.CENTER);
		String output = NodeCatalog.outputType(type);
		if (output != null)
		{
			row.add(new JLabel(Glyphs.port(output, false, Theme.PANEL)), BorderLayout.EAST);
		}
		row.getAccessibleContext().setAccessibleName(NodeLabels.name(type) + ", " + NodeLabels.heading(type));
		row.getAccessibleContext().setAccessibleDescription("Press Enter to add it to the canvas.");
		row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		row.action = () -> add.accept(type);
		row.setTransferHandler(new TransferHandler()
		{
			@Override
			public int getSourceActions(JComponent component)
			{
				return COPY;
			}

			@Override
			protected Transferable createTransferable(JComponent component)
			{
				return new StringSelection(type);
			}
		});
		MouseAdapter mouse = new MouseAdapter()
		{
			@Override
			public void mouseDragged(MouseEvent e)
			{
				row.getTransferHandler().exportAsDrag(row, e, TransferHandler.COPY);
			}
		};
		row.addMouseMotionListener(mouse);
		fixedHeight(row, 26);
		return row;
	}

	private void showDetails(String type)
	{
		details.removeAll();
		if (type != null)
		{
			JPanel card = new JPanel();
			card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
			card.setBackground(Theme.NODE);
			card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));
			JPanel header = new JPanel(new BorderLayout(6, 0));
			header.setOpaque(false);
			JLabel name = Theme.label(NodeLabels.name(type), Theme.TEXT, Font.BOLD, 13);
			name.setIcon(Glyphs.category(type, Theme.MUTED, 14));
			name.setIconTextGap(6);
			header.add(name, BorderLayout.CENTER);
			header.add(Theme.overline(NodeLabels.heading(type), Theme.MUTED), BorderLayout.EAST);
			fixedHeight(header, 20);
			card.add(Theme.left(header));
			String output = NodeCatalog.outputType(type);
			card.add(Box.createVerticalStrut(6));
			JLabel gives = Theme.label(output == null ? "Changes how a match shows" : "Gives " + NodeLabels.typeName(output),
				Theme.MUTED, Font.PLAIN, 12);
			if (output != null)
			{
				gives.setIcon(Glyphs.port(output, false, Theme.NODE));
				gives.setIconTextGap(6);
			}
			card.add(Theme.left(gives));
			String summary = NodeHelp.summary(type);
			if (summary != null)
			{
				card.add(Box.createVerticalStrut(6));
				card.add(Theme.left(Theme.wrapped(summary, Theme.BODY, Font.PLAIN, 12, TEXT_WIDTH - 22)));
			}
			card.add(Box.createVerticalStrut(10));
			JButton button = new FilledButton("");
			button.setBackground(Theme.FIELD);
			button.setLayout(new BorderLayout(8, 0));
			button.setBorder(Theme.box(Theme.FIELD_LINE, 4, 8, 4, 8));
			button.add(Theme.label("Add to canvas", Theme.BODY, Font.PLAIN, 12), BorderLayout.WEST);
			button.add(Theme.keyCap("Enter"), BorderLayout.EAST);
			button.getAccessibleContext().setAccessibleName("Add " + NodeLabels.name(type) + " to the canvas");
			button.addActionListener(e -> add.accept(type));
			fixedHeight(button, 30);
			card.add(Theme.left(button));
			details.add(card);
		}
		details.revalidate();
		details.repaint();
	}

	private void focusItem(int index)
	{
		if (index >= 0 && index < items.size())
		{
			Item item = items.get(index);
			item.requestFocusInWindow();
			item.scrollRectToVisible(new Rectangle(0, 0, item.getWidth(), item.getHeight()));
		}
	}

	private static JPanel column()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		return panel;
	}

	private static void fixedHeight(JComponent component, int height)
	{
		component.setPreferredSize(new Dimension(TEXT_WIDTH, height));
		component.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
	}

	private static void bind(JComponent component, String name, KeyStroke stroke, Runnable action)
	{
		component.getInputMap(JComponent.WHEN_FOCUSED).put(stroke, name);
		component.getActionMap().put(name, new AbstractAction()
		{
			@Override
			public void actionPerformed(java.awt.event.ActionEvent e)
			{
				action.run();
			}
		});
	}

	private class Item extends JPanel
	{
		private final String key;
		private final boolean heading;
		private Runnable action;

		Item(String key, boolean heading)
		{
			this.key = key;
			this.heading = heading;
			setOpaque(false);
			setFocusable(true);
			setFocusTraversalKeysEnabled(false);
			items.add(this);
			bind(this, "act", KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), () -> action.run());
			bind(this, "act-space", KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), () -> action.run());
			bind(this, "down", KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), () -> focusItem(items.indexOf(this) + 1));
			bind(this, "up", KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), () ->
			{
				int index = items.indexOf(this);
				if (index == 0)
				{
					search.requestFocusInWindow();
				}
				focusItem(index - 1);
			});
			bind(this, "home", KeyStroke.getKeyStroke(KeyEvent.VK_HOME, 0), () -> focusItem(0));
			bind(this, "end", KeyStroke.getKeyStroke(KeyEvent.VK_END, 0), () -> focusItem(items.size() - 1));
			bind(this, "out", KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), () -> items.get(items.size() - 1).transferFocus());
			bind(this, "back", KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.SHIFT_DOWN_MASK), () -> search.requestFocusInWindow());
			addFocusListener(new FocusAdapter()
			{
				@Override
				public void focusGained(FocusEvent e)
				{
					focusedKey = Item.this.key;
					if (!Item.this.heading)
					{
						showDetails(Item.this.key);
					}
					repaint();
				}

				@Override
				public void focusLost(FocusEvent e)
				{
					repaint();
				}
			});
			addMouseListener(new MouseAdapter()
			{
				@Override
				public void mousePressed(MouseEvent e)
				{
					requestFocusInWindow();
				}

				@Override
				public void mouseClicked(MouseEvent e)
				{
					if (Item.this.heading || e.getClickCount() == 2)
					{
						action.run();
					}
				}

				@Override
				public void mouseEntered(MouseEvent e)
				{
					hover = true;
					repaint();
				}

				@Override
				public void mouseExited(MouseEvent e)
				{
					hover = false;
					repaint();
				}
			});
		}

		private boolean hover;

		@Override
		protected void paintComponent(Graphics g)
		{
			if (hasFocus() || hover)
			{
				g.setColor(hasFocus() ? Theme.NODE_HEADER : Theme.NODE);
				g.fillRect(0, 0, getWidth(), getHeight());
			}
			super.paintComponent(g);
		}

		@Override
		protected void paintBorder(Graphics g)
		{
			super.paintBorder(g);
			Theme.focusRing(this, g);
		}
	}

	private static class FitWidth extends JPanel implements Scrollable
	{
		FitWidth()
		{
			super(new BorderLayout());
		}

		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction)
		{
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction)
		{
			return visible.height;
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return false;
		}
	}

	private static class Pair implements javax.swing.Icon
	{
		private final javax.swing.Icon first;
		private final javax.swing.Icon second;

		Pair(javax.swing.Icon first, javax.swing.Icon second)
		{
			this.first = first;
			this.second = second;
		}

		@Override
		public void paintIcon(Component component, Graphics g, int x, int y)
		{
			first.paintIcon(component, g, x, y + (getIconHeight() - first.getIconHeight()) / 2);
			second.paintIcon(component, g, x + first.getIconWidth() + 5, y + (getIconHeight() - second.getIconHeight()) / 2);
		}

		@Override
		public int getIconWidth()
		{
			return first.getIconWidth() + 5 + second.getIconWidth();
		}

		@Override
		public int getIconHeight()
		{
			return Math.max(first.getIconHeight(), second.getIconHeight());
		}
	}
}
