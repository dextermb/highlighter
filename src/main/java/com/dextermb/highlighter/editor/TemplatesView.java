package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.FilterUse;
import com.dextermb.highlighter.library.TemplateEntry;
import com.dextermb.highlighter.ui.FilledButton;
import com.dextermb.highlighter.ui.Icons;
import com.dextermb.highlighter.ui.Theme;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class TemplatesView extends JPanel
{
	interface Listener
	{
		void insert(TemplateEntry entry, boolean linked);

		void edit(TemplateEntry entry);

		void rename(TemplateEntry entry);

		void delete(TemplateEntry entry);

		void openFilter(String file);
	}

	private static final int CARD_WIDTH = 232;
	private static final int CARD_HEIGHT = 168;
	private static final int DETAIL_WIDTH = 300;
	private static final int USED_ROW = 34;
	private static final int USED_ROWS = 6;

	private final Gson gson;
	private final String filterFile;
	private final Listener listener;
	private final JTextField search = Theme.field("", false);
	private final JLabel count = Theme.label(" ", Theme.MUTED, Font.PLAIN, 12);
	private final JPanel cards = new CardsPanel();
	private final JPanel detail = column();
	private List<TemplateEntry> entries = Collections.emptyList();
	private Map<String, List<FilterUse>> usage = Collections.emptyMap();
	private String selected;
	private String filterName = "the filter";

	TemplatesView(Gson gson, String filterFile, Listener listener)
	{
		super(new BorderLayout());
		this.gson = gson;
		this.filterFile = filterFile;
		this.listener = listener;
		setBackground(Theme.WINDOW);
		add(header(), BorderLayout.NORTH);
		cards.setBackground(Theme.FIELD);
		cards.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		JScrollPane scroll = new JScrollPane(cards, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(null);
		scroll.getViewport().setBackground(Theme.FIELD);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		add(scroll, BorderLayout.CENTER);
		JPanel side = new JPanel(new BorderLayout());
		side.setBackground(Theme.PANEL);
		side.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.DIVIDER));
		detail.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
		side.add(detail, BorderLayout.NORTH);
		side.setPreferredSize(new Dimension(DETAIL_WIDTH + 32, 400));
		add(side, BorderLayout.EAST);
		show(Collections.emptyList(), Collections.emptyMap());
	}

	void filterName(String name)
	{
		filterName = name;
		showDetail();
	}

	void show(List<TemplateEntry> next, Map<String, List<FilterUse>> nextUsage)
	{
		entries = next;
		usage = nextUsage;
		if (selected != null && entries.stream().noneMatch(entry -> entry.getFile().equals(selected)))
		{
			selected = null;
		}
		showCards();
		showDetail();
	}

	void focusSearch()
	{
		search.requestFocusInWindow();
	}

	private JComponent header()
	{
		JPanel bar = new JPanel();
		bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));
		bar.setBackground(Theme.PANEL);
		bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(12, 16, 12, 16)));
		bar.add(Theme.label("Templates", Theme.TEXT, Font.BOLD, 15));
		bar.add(Box.createHorizontalStrut(12));
		bar.add(count);
		bar.add(Box.createHorizontalGlue());
		JPanel box = new JPanel(new BorderLayout(6, 0));
		box.setBackground(Theme.FIELD);
		box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.FIELD_LINE),
			BorderFactory.createEmptyBorder(0, 8, 0, 0)));
		box.add(new JLabel(Icons.search(Theme.FAINT)), BorderLayout.WEST);
		search.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 8));
		search.putClientProperty("JTextField.placeholderText", "Search templates");
		search.setToolTipText("Search templates");
		search.getAccessibleContext().setAccessibleName("Search templates");
		search.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				showCards();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				showCards();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				showCards();
			}
		});
		box.add(search, BorderLayout.CENTER);
		Dimension size = new Dimension(260, 32);
		box.setPreferredSize(size);
		box.setMaximumSize(size);
		bar.add(box);
		return bar;
	}

	private List<TemplateEntry> shown()
	{
		String query = search.getText().trim().toLowerCase(Locale.ROOT);
		List<TemplateEntry> shown = new ArrayList<>();
		for (TemplateEntry entry : entries)
		{
			if (query.isEmpty() || entry.getName().toLowerCase(Locale.ROOT).contains(query))
			{
				shown.add(entry);
			}
		}
		return shown;
	}

	private void showCards()
	{
		cards.removeAll();
		List<TemplateEntry> shown = shown();
		count.setText(entries.size() == 1 ? "1 template" : entries.size() + " templates");
		if (entries.isEmpty())
		{
			cards.add(empty("No templates yet. In a filter, select 2 or more nodes, right-click them, and choose \"Save as template\u2026\"."));
		}
		else if (shown.isEmpty())
		{
			cards.add(empty("No template has a name with \"" + search.getText().trim() + "\"."));
		}
		for (TemplateEntry entry : shown)
		{
			cards.add(new Card(entry));
		}
		cards.revalidate();
		cards.repaint();
	}

	private JComponent usedIn(List<FilterUse> uses)
	{
		int instances = uses.stream().mapToInt(FilterUse::getInstances).sum();
		JPanel header = new JPanel(new BorderLayout(8, 0));
		header.setOpaque(false);
		header.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
		header.add(Theme.label("Used in", Theme.TEXT, Font.BOLD, 12), BorderLayout.WEST);
		header.add(Theme.label(uses.isEmpty() ? "No filter" : plural(uses.size(), "filter") + " \u00b7 " + plural(instances, "instance"),
			Theme.MUTED, Font.PLAIN, 12), BorderLayout.EAST);
		fix(header, DETAIL_WIDTH - 2, USED_ROW);
		JPanel rows = new JPanel();
		rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
		rows.setBackground(Theme.FIELD);
		JScrollPane scroll = new JScrollPane(rows, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		boolean scrolls = uses.size() > USED_ROWS;
		int width = DETAIL_WIDTH - 2 - (scrolls ? scroll.getVerticalScrollBar().getPreferredSize().width : 0);
		for (FilterUse use : uses)
		{
			rows.add(filterRow(use, width));
		}
		JPanel box = new JPanel();
		box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
		box.setBackground(Theme.FIELD);
		box.setBorder(BorderFactory.createLineBorder(Theme.LINE));
		box.add(Theme.left(header));
		if (scrolls)
		{
			scroll.setBorder(null);
			scroll.getViewport().setBackground(Theme.FIELD);
			scroll.getVerticalScrollBar().setUnitIncrement(USED_ROW);
			fix(scroll, DETAIL_WIDTH - 2, USED_ROWS * USED_ROW);
			box.add(Theme.left(scroll));
		}
		else if (!uses.isEmpty())
		{
			box.add(Theme.left(rows));
		}
		fix(box, DETAIL_WIDTH, box.getPreferredSize().height);
		return box;
	}

	private JButton filterRow(FilterUse use, int width)
	{
		boolean here = use.getFile().equals(filterFile);
		JButton row = new FilledButton("");
		row.setLayout(new BorderLayout(8, 0));
		row.setBackground(Theme.FIELD);
		row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(0, 10, 0, 10)));
		JPanel tail = new JPanel();
		tail.setLayout(new BoxLayout(tail, BoxLayout.X_AXIS));
		tail.setOpaque(false);
		tail.add(Theme.label(plural(use.getInstances(), "instance"), Theme.MUTED, Font.PLAIN, 12));
		tail.add(Box.createHorizontalStrut(8));
		if (here)
		{
			JLabel tag = Theme.label("This window", Theme.MUTED, Font.PLAIN, 11);
			tag.setBorder(Theme.box(Theme.LINE, 0, 5, 0, 5));
			tail.add(tag);
		}
		else
		{
			tail.add(new JLabel(Icons.chevron(Theme.MUTED, false)));
		}
		Font font = Theme.font(Font.PLAIN, 12);
		int room = width - 20 - 8 - tail.getPreferredSize().width;
		JLabel name = Theme.label(TextFit.fit(use.getName(), getFontMetrics(font)::stringWidth, room), Theme.TEXT, Font.PLAIN, 12);
		row.add(name, BorderLayout.CENTER);
		row.add(tail, BorderLayout.EAST);
		row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		row.setToolTipText(use.getName() + " \u00b7 filters/" + use.getFile());
		row.getAccessibleContext().setAccessibleName("Open the filter " + use.getName() + (here ? ", the filter of this window" : ""));
		row.addActionListener(e -> listener.openFilter(use.getFile()));
		fix(row, width, USED_ROW);
		return Theme.left(row);
	}

	private static void fix(JComponent component, int width, int height)
	{
		Dimension size = new Dimension(width, height);
		component.setPreferredSize(size);
		component.setMaximumSize(size);
		component.setMinimumSize(size);
	}

	private static JComponent empty(String text)
	{
		JLabel label = Theme.wrapped(text, Theme.MUTED, Font.PLAIN, 13, 420);
		label.setBorder(BorderFactory.createEmptyBorder(24, 4, 24, 4));
		return label;
	}

	private TemplateEntry entry(String file)
	{
		for (TemplateEntry entry : entries)
		{
			if (entry.getFile().equals(file))
			{
				return entry;
			}
		}
		return null;
	}

	private void select(String file)
	{
		selected = file;
		cards.repaint();
		showDetail();
	}

	private void showDetail()
	{
		detail.removeAll();
		TemplateEntry entry = selected == null ? null : entry(selected);
		if (entry == null)
		{
			detail.add(Theme.left(Theme.wrapped("Select a template to see what it holds, and to insert it into "
				+ filterName + ".", Theme.MUTED, Font.PLAIN, 12, DETAIL_WIDTH)));
			detail.revalidate();
			detail.repaint();
			return;
		}
		boolean loads = entry.getErrors().isEmpty();
		detail.add(Theme.left(Theme.overline("Template", Theme.MUTED)));
		detail.add(Box.createVerticalStrut(6));
		detail.add(Theme.left(Theme.wrapped(entry.getName().isEmpty() ? entry.getFile() : entry.getName(), Theme.TEXT, Font.BOLD, 15, DETAIL_WIDTH)));
		detail.add(Box.createVerticalStrut(6));
		Shape shape = shape(entry);
		detail.add(Theme.left(Theme.label("Version " + entry.getVersion() + " \u00b7 " + plural(shape.nodes.size(), "node")
			+ " \u00b7 " + plural(shape.wires.size(), "wire"), Theme.MUTED, Font.PLAIN, 12)));
		detail.add(Box.createVerticalStrut(4));
		JLabel where = Theme.label("templates/" + entry.getFile(), Theme.FAINT, Font.PLAIN, 11);
		where.setFont(Theme.mono(11));
		detail.add(Box.createVerticalStrut(4));
		detail.add(Theme.left(where));
		if (!loads)
		{
			detail.add(Box.createVerticalStrut(12));
			for (String error : entry.getErrors())
			{
				detail.add(Theme.left(Theme.wrapped(error, Theme.DANGER, Font.PLAIN, 12, DETAIL_WIDTH)));
				detail.add(Box.createVerticalStrut(4));
			}
		}
		detail.add(Box.createVerticalStrut(16));
		detail.add(Theme.left(usedIn(usage.getOrDefault(entry.getFile(), Collections.emptyList()))));
		detail.add(Box.createVerticalStrut(16));
		JButton insert = Theme.button("Insert into " + filterName, Theme.ACCENT, Theme.ON_ACCENT, Theme.ACCENT);
		insert.setFont(Theme.font(Font.BOLD, 13));
		insert.setToolTipText("Insert a linked instance. Enter does the same.");
		insert.setEnabled(loads);
		insert.addActionListener(e -> listener.insert(entry, true));
		detail.add(Theme.left(wide(insert)));
		detail.add(Box.createVerticalStrut(8));
		JButton plain = Theme.button("Insert as plain nodes", Theme.PANEL, Theme.BODY, Theme.FIELD_LINE);
		plain.setToolTipText("Insert copies with no link. They do not change when the template changes.");
		plain.setEnabled(loads);
		plain.addActionListener(e -> listener.insert(entry, false));
		detail.add(Theme.left(wide(plain)));
		detail.add(Box.createVerticalStrut(8));
		JButton edit = Theme.button("Edit template", Theme.PANEL, Theme.BODY, Theme.FIELD_LINE);
		edit.setIcon(Icons.pencil(Theme.BODY));
		edit.setIconTextGap(6);
		edit.addActionListener(e -> listener.edit(entry));
		detail.add(Theme.left(wide(edit)));
		detail.add(Box.createVerticalStrut(8));
		JButton rename = Theme.button("Rename\u2026", Theme.PANEL, Theme.BODY, Theme.FIELD_LINE);
		rename.addActionListener(e -> listener.rename(entry));
		detail.add(Theme.left(wide(rename)));
		detail.add(Box.createVerticalStrut(16));
		JButton delete = Theme.button("Delete template\u2026", Theme.PANEL, Theme.DANGER, Theme.DANGER_BORDER);
		delete.setIcon(Icons.bin(Theme.DANGER));
		delete.setIconTextGap(6);
		delete.addActionListener(e -> listener.delete(entry));
		detail.add(Theme.left(wide(delete)));
		detail.revalidate();
		detail.repaint();
	}

	private static JButton wide(JButton button)
	{
		button.setBorder(BorderFactory.createCompoundBorder(button.getBorder(), BorderFactory.createEmptyBorder(2, 0, 2, 0)));
		Dimension size = new Dimension(DETAIL_WIDTH, 34);
		button.setPreferredSize(size);
		button.setMaximumSize(size);
		return button;
	}

	private static String plural(int number, String noun)
	{
		return number + " " + noun + (number == 1 ? "" : "s");
	}

	private static JPanel column()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		return panel;
	}

	private static final class Shape
	{
		private final Map<String, Point> nodes = new HashMap<>();
		private final List<String[]> wires = new ArrayList<>();
	}

	private Shape shape(TemplateEntry entry)
	{
		Shape shape = new Shape();
		JsonObject json;
		try
		{
			json = gson.fromJson(entry.getJson(), JsonObject.class);
		}
		catch (JsonParseException e)
		{
			return shape;
		}
		if (json == null)
		{
			return shape;
		}
		for (JsonObject node : objects(json, "nodes"))
		{
			shape.nodes.put(text(node, "id"), new Point(number(node, "x"), number(node, "y")));
		}
		for (JsonObject wire : objects(json, "connections"))
		{
			String from = text(wire, "from");
			String to = text(wire, "to");
			shape.wires.add(new String[]{from.contains(".") ? from.substring(0, from.lastIndexOf('.')) : from,
				to.contains(".") ? to.substring(0, to.lastIndexOf('.')) : to});
		}
		return shape;
	}

	private static List<JsonObject> objects(JsonObject json, String field)
	{
		List<JsonObject> objects = new ArrayList<>();
		JsonElement element = json.get(field);
		if (element != null && element.isJsonArray())
		{
			for (JsonElement item : (JsonArray) element)
			{
				if (item.isJsonObject())
				{
					objects.add(item.getAsJsonObject());
				}
			}
		}
		return objects;
	}

	private static String text(JsonObject json, String field)
	{
		JsonElement element = json.get(field);
		return element != null && element.isJsonPrimitive() ? element.getAsString() : "";
	}

	private static int number(JsonObject json, String field)
	{
		JsonElement element = json.get(field);
		return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber() ? element.getAsInt() : 0;
	}

	private final class Card extends JComponent
	{
		private final TemplateEntry entry;
		private final Shape shape;

		@Override
		public AccessibleContext getAccessibleContext()
		{
			if (accessibleContext == null)
			{
				accessibleContext = new AccessibleJComponent()
				{
					@Override
					public AccessibleRole getAccessibleRole()
					{
						return AccessibleRole.LIST_ITEM;
					}
				};
			}
			return accessibleContext;
		}

		Card(TemplateEntry entry)
		{
			this.entry = entry;
			this.shape = shape(entry);
			Dimension size = new Dimension(CARD_WIDTH, CARD_HEIGHT);
			setPreferredSize(size);
			setFocusable(true);
			getAccessibleContext().setAccessibleName(entry.getName() + ", version " + entry.getVersion());
			setToolTipText("Double-click to insert into " + filterName);
			addMouseListener(new MouseAdapter()
			{
				@Override
				public void mousePressed(MouseEvent e)
				{
					requestFocusInWindow();
					select(entry.getFile());
					if (e.getClickCount() == 2 && entry.getErrors().isEmpty())
					{
						listener.insert(entry, true);
					}
				}
			});
			addFocusListener(new FocusAdapter()
			{
				@Override
				public void focusGained(FocusEvent e)
				{
					select(entry.getFile());
				}

				@Override
				public void focusLost(FocusEvent e)
				{
					repaint();
				}
			});
			getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "insert");
			getActionMap().put("insert", new AbstractAction()
			{
				@Override
				public void actionPerformed(java.awt.event.ActionEvent e)
				{
					if (entry.getErrors().isEmpty())
					{
						listener.insert(entry, true);
					}
				}
			});
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D graphics = (Graphics2D) g.create();
			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			boolean chosen = entry.getFile().equals(selected);
			graphics.setColor(Theme.PANEL);
			graphics.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
			graphics.setColor(chosen ? Theme.ACCENT : Theme.LINE);
			graphics.setStroke(new BasicStroke(chosen ? 2f : 1f));
			graphics.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
			paintShape(graphics, new Rectangle(12, 12, getWidth() - 24, 92));
			graphics.setColor(Theme.TEXT);
			graphics.setFont(Theme.font(Font.BOLD, 13));
			String name = entry.getName().isEmpty() ? entry.getFile() : entry.getName();
			graphics.drawString(TextFit.fit(name, graphics.getFontMetrics()::stringWidth, getWidth() - 24), 12, 126);
			graphics.setFont(Theme.font(Font.PLAIN, 12));
			boolean loads = entry.getErrors().isEmpty();
			graphics.setColor(loads ? Theme.MUTED : Theme.DANGER);
			int used = usage.getOrDefault(entry.getFile(), Collections.emptyList()).size();
			String line = loads ? "v" + entry.getVersion() + " \u00b7 " + plural(shape.nodes.size(), "node") + " \u00b7 used in " + plural(used, "filter")
				: "Does not load";
			graphics.drawString(TextFit.fit(line, graphics.getFontMetrics()::stringWidth, getWidth() - 24), 12, 146);
			if (hasFocus())
			{
				Theme.focusRing(this, graphics);
			}
			graphics.dispose();
		}

		private void paintShape(Graphics2D graphics, Rectangle area)
		{
			graphics.setColor(Theme.FIELD);
			graphics.fillRoundRect(area.x, area.y, area.width, area.height, 6, 6);
			if (shape.nodes.isEmpty())
			{
				return;
			}
			int left = Integer.MAX_VALUE;
			int top = Integer.MAX_VALUE;
			int right = Integer.MIN_VALUE;
			int bottom = Integer.MIN_VALUE;
			for (Point point : shape.nodes.values())
			{
				left = Math.min(left, point.x);
				top = Math.min(top, point.y);
				right = Math.max(right, point.x + NodeLayout.WIDTH);
				bottom = Math.max(bottom, point.y + 80);
			}
			double scale = Math.min((area.width - 16) / (double) Math.max(1, right - left), (area.height - 16) / (double) Math.max(1, bottom - top));
			scale = Math.min(scale, 0.35);
			int width = (int) Math.round(NodeLayout.WIDTH * scale);
			int height = Math.max(6, (int) Math.round(80 * scale));
			int offsetX = area.x + (area.width - (int) Math.round((right - left) * scale)) / 2;
			int offsetY = area.y + (area.height - (int) Math.round((bottom - top) * scale)) / 2;
			Map<String, Rectangle> boxes = new HashMap<>();
			for (Map.Entry<String, Point> node : shape.nodes.entrySet())
			{
				boxes.put(node.getKey(), new Rectangle(offsetX + (int) Math.round((node.getValue().x - left) * scale),
					offsetY + (int) Math.round((node.getValue().y - top) * scale), width, height));
			}
			graphics.setColor(Theme.FAINT);
			graphics.setStroke(new BasicStroke(1.2f));
			for (String[] wire : shape.wires)
			{
				Rectangle from = boxes.get(wire[0]);
				Rectangle to = boxes.get(wire[1]);
				if (from != null && to != null)
				{
					graphics.drawLine(from.x + from.width, from.y + from.height / 2, to.x, to.y + to.height / 2);
				}
			}
			for (Rectangle box : boxes.values())
			{
				graphics.setColor(Theme.NODE_HEADER);
				graphics.fillRoundRect(box.x, box.y, box.width, box.height, 4, 4);
				graphics.setColor(Theme.LINE);
				graphics.drawRoundRect(box.x, box.y, box.width, box.height, 4, 4);
			}
		}
	}

	private static final class CardsPanel extends JPanel implements Scrollable
	{
		private static final int GAP = 16;

		CardsPanel()
		{
			super(null);
		}

		private int columns()
		{
			int inner = getWidth() - getInsets().left - getInsets().right;
			return Math.max(1, (inner + GAP) / (CARD_WIDTH + GAP));
		}

		@Override
		public void doLayout()
		{
			int columns = columns();
			int index = 0;
			for (java.awt.Component component : getComponents())
			{
				Dimension size = component.getPreferredSize();
				if (component instanceof Card)
				{
					component.setBounds(getInsets().left + index % columns * (CARD_WIDTH + GAP),
						getInsets().top + index / columns * (CARD_HEIGHT + GAP), size.width, size.height);
					index++;
				}
				else
				{
					component.setBounds(getInsets().left, getInsets().top, size.width, size.height);
				}
			}
		}

		@Override
		public Dimension getPreferredSize()
		{
			int count = 0;
			int other = 0;
			for (java.awt.Component component : getComponents())
			{
				if (component instanceof Card)
				{
					count++;
				}
				else
				{
					other = Math.max(other, component.getPreferredSize().height);
				}
			}
			int rows = (count + columns() - 1) / columns();
			int height = Math.max(other, rows * (CARD_HEIGHT + GAP) - GAP);
			return new Dimension(CARD_WIDTH + getInsets().left + getInsets().right, height + getInsets().top + getInsets().bottom);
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
}
