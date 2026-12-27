package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NpcValues;
import com.dextermb.highlighter.npc.NpcName;
import com.dextermb.highlighter.npc.NpcNames;
import com.dextermb.highlighter.ui.Icons;
import com.dextermb.highlighter.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.AbstractListModel;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class NpcField extends JPanel
{

	private static final int ROWS = 8;
	private static final int ROW_HEIGHT = 34;

	private final EditorWindow.NpcSource source;
	private final Consumer<String> apply;
	private final JTextField input = new JTextField();
	private final JLabel idLabel = new JLabel();
	private final JPanel box = new JPanel(new BorderLayout(6, 0));
	private final Rows model = new Rows();
	private final JList<NpcRows.Row> list = new JList<>(model);
	private final JScrollPane scroll = new JScrollPane(list);
	private final JLabel empty = Theme.label("No NPC has this name.", Theme.MUTED, Font.PLAIN, 12);
	private final JLabel count = Theme.label(" ", Theme.FAINT, Font.PLAIN, 11);
	private final JPopupMenu popup = new JPopupMenu();
	private int chosen;
	private List<NpcValues> scene = Collections.emptyList();
	private boolean syncing;

	NpcField(EditorWindow.NpcSource source, int chosen, Consumer<String> apply)
	{
		super(new BorderLayout());
		this.source = source;
		this.chosen = chosen;
		this.apply = apply;
		setOpaque(false);

		input.setBorder(BorderFactory.createEmptyBorder());
		input.setOpaque(false);
		input.setForeground(Theme.TEXT);
		input.setCaretColor(Theme.TEXT);
		input.setFont(Theme.font(Font.PLAIN, 13));
		input.putClientProperty("JTextField.placeholderText", "Search by name or ID");
		input.getAccessibleContext().setAccessibleName("NPC");
		idLabel.setForeground(Theme.MUTED);
		idLabel.setFont(Theme.mono(12));

		box.setBackground(Theme.FIELD);
		box.setBorder(Theme.box(Theme.FIELD_LINE, 4, 8, 4, 8));
		box.add(new JLabel(Icons.search(Theme.FAINT)), BorderLayout.WEST);
		box.add(input, BorderLayout.CENTER);
		box.add(idLabel, BorderLayout.EAST);

		add(box, BorderLayout.CENTER);
		setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

		buildPopup();
		listen();
		showChosen(true);
		source.scene(npcs -> scene = npcs);
		source.named(() ->
		{
			if (popup.isVisible())
			{
				typed();
			}
			showChosen(!input.isFocusOwner());
		});
	}

	private NpcNames names()
	{
		return source.names();
	}

	private void buildPopup()
	{
		list.setFocusable(false);
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setBackground(Theme.FIELD);
		list.setCellRenderer(new Cell());
		list.setFixedCellHeight(ROW_HEIGHT);
		list.getAccessibleContext().setAccessibleName("NPCs");
		list.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				int index = list.locationToIndex(e.getPoint());
				Rectangle bounds = index < 0 ? null : list.getCellBounds(index, index);
				if (bounds != null && bounds.contains(e.getPoint()) && model.getElementAt(index).getNpc() != null)
				{
					choose(model.getElementAt(index).getNpc());
				}
			}
		});

		empty.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
		count.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(6, 8, 6, 8)));

		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.setFocusable(false);
		scroll.getVerticalScrollBar().setFocusable(false);
		scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.getViewport().setBackground(Theme.FIELD);

		JPanel content = new JPanel(new BorderLayout());
		content.setBackground(Theme.FIELD);
		content.add(scroll, BorderLayout.CENTER);
		content.add(count, BorderLayout.SOUTH);
		popup.setFocusable(false);
		popup.setBorder(BorderFactory.createLineBorder(Theme.MENU_LINE));
		popup.setBackground(Theme.FIELD);
		popup.add(content);
	}

	private void listen()
	{
		input.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				typed();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				typed();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				typed();
			}
		});
		input.addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusGained(FocusEvent e)
			{
				box.setBorder(Theme.box(Theme.ACCENT, 4, 8, 4, 8));
				showChosen(false);
				input.selectAll();
				showAll();
			}

			@Override
			public void focusLost(FocusEvent e)
			{
				box.setBorder(Theme.box(Theme.FIELD_LINE, 4, 8, 4, 8));
				popup.setVisible(false);
				showChosen(true);
			}
		});
		input.addComponentListener(new ComponentAdapter()
		{
			@Override
			public void componentResized(ComponentEvent e)
			{
				if (!input.isFocusOwner())
				{
					showChosen(true);
				}
			}
		});
		input.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				if (input.isFocusOwner() && !popup.isVisible())
				{
					showAll();
				}
			}
		});
		input.addKeyListener(new KeyAdapter()
		{
			@Override
			public void keyPressed(KeyEvent e)
			{
				switch (e.getKeyCode())
				{
					case KeyEvent.VK_DOWN:
						move(1);
						e.consume();
						break;
					case KeyEvent.VK_UP:
						move(-1);
						e.consume();
						break;
					case KeyEvent.VK_ENTER:
						enter();
						e.consume();
						break;
					case KeyEvent.VK_ESCAPE:
						popup.setVisible(false);
						showChosen(false);
						input.selectAll();
						e.consume();
						break;
					default:
						break;
				}
			}
		});
	}

	private void typed()
	{
		if (syncing)
		{
			return;
		}
		idLabel.setVisible(false);
		show(input.getText());
	}

	private void showAll()
	{
		show("");
	}

	private void show(String query)
	{
		NpcRows rows = NpcRows.of(names(), scene, query, chosen);
		showResults(rows.getRows(), Math.max(0, rows.getSelected()), rows.getTotal());
	}

	private void showResults(List<NpcRows.Row> rows, int selected, String total)
	{
		model.set(rows);
		JPanel content = (JPanel) popup.getComponent(0);
		content.remove(scroll);
		content.remove(empty);
		content.add(rows.isEmpty() ? empty : scroll, BorderLayout.CENTER);
		list.setVisibleRowCount(Math.max(1, Math.min(ROWS, rows.size())));
		count.setText(total);
		if (!rows.isEmpty())
		{
			list.setSelectedIndex(selected);
		}
		content.revalidate();
		popup.setPreferredSize(null);
		popup.setPopupSize(new Dimension(box.getWidth(), popup.getPreferredSize().height));
		if (popup.isVisible())
		{
			popup.pack();
		}
		else
		{
			popup.show(box, 0, box.getHeight() + 2);
		}
		input.requestFocusInWindow();
		if (!rows.isEmpty())
		{
			SwingUtilities.invokeLater(() -> reveal(selected));
		}
	}

	private void reveal(int index)
	{
		Rectangle cell = list.getCellBounds(index, index);
		if (cell == null)
		{
			return;
		}
		int view = scroll.getViewport().getExtentSize().height;
		int most = Math.max(0, list.getHeight() - view);
		int top = Math.max(0, Math.min(most, cell.y - (view - cell.height) / 2));
		scroll.getViewport().setViewPosition(new Point(0, top));
	}

	private void move(int step)
	{
		if (!popup.isVisible())
		{
			showAll();
			return;
		}
		if (model.getSize() == 0)
		{
			return;
		}
		int index = list.getSelectedIndex() + step;
		while (index >= 0 && index < model.getSize() && model.getElementAt(index).getNpc() == null)
		{
			index += step;
		}
		if (index < 0 || index >= model.getSize())
		{
			return;
		}
		list.setSelectedIndex(index);
		list.ensureIndexIsVisible(index);
	}

	private void enter()
	{
		NpcRows.Row row = list.getSelectedValue();
		if (popup.isVisible() && row != null && row.getNpc() != null)
		{
			choose(row.getNpc());
			return;
		}
		Integer number = NpcRows.number(input.getText().trim());
		if (number != null)
		{
			choose(new NpcName(number, NpcRows.UNKNOWN, 0, null));
		}
	}

	private void choose(NpcName npc)
	{
		chosen = npc.getId();
		popup.setVisible(false);
		showChosen(false);
		input.selectAll();
		apply.accept(String.valueOf(chosen));
	}

	private String chosenName()
	{
		NpcName row = names().row(chosen);
		if (row == null)
		{
			return null;
		}
		return row.getName() != null ? row.getName() : row.getConstant();
	}

	private void showChosen(boolean cut)
	{
		String name = chosenName();
		String text = name == null ? NpcRows.UNKNOWN : name;
		int room = input.getWidth() - input.getInsets().left - input.getInsets().right;
		syncing = true;
		input.setText(cut && room > 0 ? TextFit.fit(text, input.getFontMetrics(input.getFont())::stringWidth, room) : text);
		input.setToolTipText(text);
		input.setCaretPosition(0);
		syncing = false;
		input.setForeground(name == null ? Theme.MUTED : Theme.TEXT);
		idLabel.setText(String.valueOf(chosen));
		idLabel.setVisible(true);
	}

	private static final class Rows extends AbstractListModel<NpcRows.Row>
	{
		private List<NpcRows.Row> rows = Collections.emptyList();

		void set(List<NpcRows.Row> next)
		{
			int old = rows.size();
			rows = next;
			if (old > next.size())
			{
				fireIntervalRemoved(this, next.size(), old - 1);
			}
			else if (next.size() > old)
			{
				fireIntervalAdded(this, old, next.size() - 1);
			}
			if (!next.isEmpty())
			{
				fireContentsChanged(this, 0, next.size() - 1);
			}
		}

		@Override
		public int getSize()
		{
			return rows.size();
		}

		@Override
		public NpcRows.Row getElementAt(int index)
		{
			return rows.get(index);
		}
	}

	private static final class Cell extends JPanel implements ListCellRenderer<NpcRows.Row>
	{
		private final JLabel heading = new JLabel();
		private final JLabel name = new JLabel();
		private final JLabel detail = new JLabel();
		private final JLabel id = new JLabel();
		private final JPanel row = new JPanel(new BorderLayout(8, 0));

		Cell()
		{
			super(new BorderLayout());
			heading.setFont(Theme.font(Font.BOLD, 11));
			heading.setForeground(Theme.FAINT);
			heading.setBorder(BorderFactory.createEmptyBorder(12, 8, 4, 8));
			name.setFont(Theme.font(Font.PLAIN, 13));
			detail.setFont(Theme.mono(10));
			detail.setForeground(Theme.FAINT);
			detail.setPreferredSize(new Dimension(1, ROW_HEIGHT - 14));
			id.setFont(Theme.mono(12));
			id.setForeground(Theme.MUTED);
			JPanel text = new JPanel(new BorderLayout(8, 0));
			text.setOpaque(false);
			text.add(name, BorderLayout.WEST);
			text.add(detail, BorderLayout.CENTER);
			row.setOpaque(false);
			row.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
			row.add(text, BorderLayout.CENTER);
			row.add(id, BorderLayout.EAST);
		}

		@Override
		public Component getListCellRendererComponent(JList<? extends NpcRows.Row> list, NpcRows.Row value, int index, boolean selected, boolean focused)
		{
			removeAll();
			setBackground(Theme.FIELD);
			if (value.getHeading() != null)
			{
				heading.setText(value.getHeading().toUpperCase(java.util.Locale.ROOT));
				add(heading, BorderLayout.CENTER);
				return this;
			}
			NpcName npc = value.getNpc();
			boolean unknown = NpcRows.UNKNOWN.equals(npc.getName());
			name.setText(npc.getName() != null ? npc.getName() : npc.getConstant());
			name.setForeground(unknown || npc.getName() == null ? Theme.MUTED : selected ? Theme.TEXT : Theme.BODY);
			String constant = npc.getName() != null && npc.getConstant() != null ? npc.getConstant() : "";
			detail.setText(npc.getLevel() > 0 ? (constant.isEmpty() ? "" : constant + " · ") + "lvl " + npc.getLevel() : constant);
			id.setText(String.valueOf(npc.getId()));
			add(row, BorderLayout.CENTER);
			setBackground(selected ? Theme.ACCENT_BACKGROUND : Theme.FIELD);
			return this;
		}
	}
}
