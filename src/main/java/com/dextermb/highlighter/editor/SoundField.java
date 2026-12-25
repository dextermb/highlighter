package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.sound.Sound;
import com.dextermb.highlighter.sound.SoundNames;
import com.dextermb.highlighter.ui.Icons;
import com.dextermb.highlighter.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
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
import java.util.function.IntConsumer;
import javax.swing.AbstractListModel;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class SoundField extends JPanel
{
	static final String NO_NAME = "No name";

	private static final int ROWS = 8;
	private static final int ROW_HEIGHT = 34;
	private static final int SEARCH_LIMIT = 500;
	private static final int ROW_PLAY_WIDTH = 28;
	private static final int MAX_ID = 65535;
	private static final int PLAYING_MILLIS = 1400;

	private final SoundNames names;
	private final IntConsumer play;
	private final Consumer<String> apply;
	private final JTextField input = new JTextField();
	private final JLabel idLabel = new JLabel();
	private final JButton playButton = new JButton(Icons.play(Theme.TEXT, 12));
	private final JPanel box = new JPanel(new BorderLayout(6, 0));
	private final Rows model = new Rows();
	private final JList<Sound> list = new JList<>(model);
	private final JScrollPane scroll = new JScrollPane(list);
	private final JLabel empty = Theme.label("No sound has this name.", Theme.MUTED, Font.PLAIN, 12);
	private final JLabel count = Theme.label(" ", Theme.FAINT, Font.PLAIN, 11);
	private final JPopupMenu popup = new JPopupMenu();
	private final Timer playing = new Timer(PLAYING_MILLIS, e -> showPlaying(false));
	private int chosen;
	private boolean syncing;

	SoundField(SoundNames names, IntConsumer play, int chosen, Consumer<String> apply)
	{
		super(new BorderLayout(6, 0));
		this.names = names;
		this.play = play;
		this.chosen = chosen;
		this.apply = apply;
		setOpaque(false);
		playing.setRepeats(false);

		input.setBorder(BorderFactory.createEmptyBorder());
		input.setOpaque(false);
		input.setForeground(Theme.TEXT);
		input.setCaretColor(Theme.TEXT);
		input.setFont(Theme.font(Font.PLAIN, 13));
		input.putClientProperty("JTextField.placeholderText", "Search by name or ID");
		input.getAccessibleContext().setAccessibleName("Sound");
		idLabel.setForeground(Theme.MUTED);
		idLabel.setFont(Theme.mono(12));

		box.setBackground(Theme.FIELD);
		box.setBorder(Theme.box(Theme.LINE, 4, 8, 4, 8));
		box.add(new JLabel(Icons.search(Theme.FAINT)), BorderLayout.WEST);
		box.add(input, BorderLayout.CENTER);
		box.add(idLabel, BorderLayout.EAST);

		playButton.setPreferredSize(new Dimension(32, 32));
		playButton.setFocusPainted(false);
		playButton.setToolTipText("Play");
		playButton.addActionListener(e -> play(this.chosen));
		showPlaying(false);

		add(box, BorderLayout.CENTER);
		add(playButton, BorderLayout.EAST);
		setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

		buildPopup();
		listen();
		showChosen();
	}

	private void buildPopup()
	{
		list.setFocusable(false);
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setBackground(Theme.FIELD);
		list.setCellRenderer(new Row());
		list.setFixedCellHeight(ROW_HEIGHT);
		list.getAccessibleContext().setAccessibleName("Sounds");
		list.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				int index = list.locationToIndex(e.getPoint());
				Rectangle bounds = index < 0 ? null : list.getCellBounds(index, index);
				if (bounds == null || !bounds.contains(e.getPoint()))
				{
					return;
				}
				Sound sound = model.getElementAt(index);
				if (e.getX() >= bounds.x + bounds.width - ROW_PLAY_WIDTH)
				{
					list.setSelectedIndex(index);
					play(sound.getId());
				}
				else
				{
					choose(sound);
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
				input.selectAll();
				showAll();
			}

			@Override
			public void focusLost(FocusEvent e)
			{
				box.setBorder(Theme.box(Theme.LINE, 4, 8, 4, 8));
				popup.setVisible(false);
				showChosen();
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
						showChosen();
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
		String text = input.getText().trim();
		if (text.isEmpty())
		{
			showAll();
			return;
		}
		List<Sound> found = new ArrayList<>(names.search(text, SEARCH_LIMIT));
		Integer number = number(text);
		if (number != null && (found.isEmpty() || found.get(0).getId() != number))
		{
			found.add(0, new Sound(number, NO_NAME));
		}
		String total = found.size() >= SEARCH_LIMIT ? "First " + SEARCH_LIMIT + " sounds" : sounds(found.size());
		showResults(found, 0, total);
	}

	private void showAll()
	{
		List<Sound> all = names.all();
		int index = names.position(chosen);
		if (index < 0)
		{
			all = new ArrayList<>(all);
			all.add(0, new Sound(chosen, NO_NAME));
			index = 0;
		}
		showResults(all, index, sounds(names.size()));
	}

	private static String sounds(int size)
	{
		return size == 1 ? "1 sound" : String.format("%,d sounds", size);
	}

	private void showResults(List<Sound> rows, int selected, String total)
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
		int index = Math.max(0, Math.min(model.getSize() - 1, list.getSelectedIndex() + step));
		list.setSelectedIndex(index);
		list.ensureIndexIsVisible(index);
	}

	private void enter()
	{
		if (popup.isVisible() && list.getSelectedValue() != null)
		{
			choose(list.getSelectedValue());
			return;
		}
		Integer number = number(input.getText().trim());
		if (number != null)
		{
			choose(new Sound(number, NO_NAME));
		}
	}

	private void choose(Sound sound)
	{
		chosen = sound.getId();
		popup.setVisible(false);
		showChosen();
		input.selectAll();
		apply.accept(String.valueOf(chosen));
	}

	private void play(int id)
	{
		play.accept(id);
		showPlaying(true);
		playing.restart();
	}

	private void showPlaying(boolean on)
	{
		playButton.setBackground(on ? Theme.ACCENT : Theme.NODE);
		playButton.setIcon(Icons.play(on ? Theme.ON_ACCENT : Theme.TEXT, 12));
		playButton.setBorder(BorderFactory.createLineBorder(on ? Theme.ACCENT : Theme.LINE));
		String name = names.name(chosen);
		playButton.getAccessibleContext().setAccessibleName("Play " + (name == null ? "sound " + chosen : name));
	}

	private void showChosen()
	{
		String name = names.name(chosen);
		syncing = true;
		input.setText(name == null ? NO_NAME : name);
		input.setCaretPosition(0);
		syncing = false;
		input.setForeground(name == null ? Theme.MUTED : Theme.TEXT);
		idLabel.setText(String.valueOf(chosen));
		idLabel.setVisible(true);
		showPlaying(playing.isRunning());
	}

	private static Integer number(String text)
	{
		if (!text.matches("\\d{1,5}"))
		{
			return null;
		}
		int value = Integer.parseInt(text);
		return value <= MAX_ID ? value : null;
	}

	private static final class Rows extends AbstractListModel<Sound>
	{
		private List<Sound> rows = Collections.emptyList();

		void set(List<Sound> next)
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
		public Sound getElementAt(int index)
		{
			return rows.get(index);
		}
	}

	private static final class Row extends JPanel implements ListCellRenderer<Sound>
	{
		private final JLabel name = new JLabel();
		private final JLabel id = new JLabel();
		private final JLabel play = new JLabel(Icons.play(Theme.BODY, 10));

		Row()
		{
			super(new BorderLayout(8, 0));
			name.setFont(Theme.font(Font.PLAIN, 13));
			id.setFont(Theme.mono(12));
			id.setForeground(Theme.MUTED);
			play.setPreferredSize(new Dimension(ROW_PLAY_WIDTH - 8, 20));
			play.setHorizontalAlignment(JLabel.CENTER);
			JPanel right = new JPanel(new BorderLayout(4, 0));
			right.setOpaque(false);
			right.add(id, BorderLayout.CENTER);
			right.add(play, BorderLayout.EAST);
			add(name, BorderLayout.CENTER);
			add(right, BorderLayout.EAST);
			setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 4));
		}

		@Override
		public Component getListCellRendererComponent(JList<? extends Sound> list, Sound sound, int index, boolean selected, boolean focused)
		{
			name.setText(sound.getName());
			name.setForeground(NO_NAME.equals(sound.getName()) ? Theme.MUTED : selected ? Theme.TEXT : Theme.BODY);
			id.setText(String.valueOf(sound.getId()));
			setBackground(selected ? Theme.ACCENT_BACKGROUND : Theme.FIELD);
			return this;
		}
	}
}
