package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import com.dextermb.highlighter.ui.Theme;
import com.dextermb.highlighter.ui.WrapLayout;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.TransferHandler;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

class Palette extends JPanel
{
	private static final int CHIPS_WIDTH = 176;

	private final Consumer<String> add;
	private final JTextField search = Theme.field("", false);
	private final JPanel groups = new JPanel();
	private final Map<String, JLabel> chips = new HashMap<>();
	private Set<String> used = Collections.emptySet();

	Palette(Consumer<String> add)
	{
		super(new BorderLayout(0, 12));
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
				rebuild();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				rebuild();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				rebuild();
			}
		});
		add(search, BorderLayout.NORTH);
		groups.setLayout(new BoxLayout(groups, BoxLayout.Y_AXIS));
		groups.setBackground(Theme.PANEL);
		JPanel top = new JPanel(new BorderLayout());
		top.setBackground(Theme.PANEL);
		top.add(groups, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(top, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(null);
		scroll.getViewport().setBackground(Theme.PANEL);
		add(scroll, BorderLayout.CENTER);
		rebuild();
	}

	void markUsed(Set<String> types)
	{
		used = types;
		chips.forEach(this::paintChip);
	}

	private void rebuild()
	{
		groups.removeAll();
		chips.clear();
		Map<String, List<String>> palette = NodeLabels.palette(NodeCatalog.types(), search.getText());
		if (palette.isEmpty())
		{
			groups.add(Theme.left(Theme.label("No node has that name.", Theme.FAINT, Font.PLAIN, 12)));
		}
		for (Map.Entry<String, List<String>> group : palette.entrySet())
		{
			groups.add(Theme.left(Theme.label(group.getKey().toUpperCase(Locale.ROOT), Theme.FAINT, Font.BOLD, 11)));
			groups.add(Box.createVerticalStrut(6));
			JPanel row = new JPanel(new WrapLayout(CHIPS_WIDTH, 4));
			row.setOpaque(false);
			for (String type : group.getValue())
			{
				row.add(chip(type));
			}
			groups.add(Theme.left(row));
			groups.add(Box.createVerticalStrut(12));
		}
		groups.revalidate();
		groups.repaint();
	}

	private JLabel chip(String type)
	{
		JLabel chip = new JLabel(NodeLabels.name(type));
		chip.setFont(Theme.font(Font.PLAIN, 12));
		chip.setOpaque(true);
		chip.setToolTipText("Drag to the canvas, or double-click, to add a " + NodeLabels.name(type) + " node");
		chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		chip.setTransferHandler(new TransferHandler()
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
			public void mouseClicked(MouseEvent e)
			{
				if (e.getClickCount() == 2)
				{
					add.accept(type);
				}
			}

			@Override
			public void mouseDragged(MouseEvent e)
			{
				chip.getTransferHandler().exportAsDrag(chip, e, TransferHandler.COPY);
			}
		};
		chip.addMouseListener(mouse);
		chip.addMouseMotionListener(mouse);
		chips.put(type, chip);
		paintChip(type, chip);
		return chip;
	}

	private void paintChip(String type, JLabel chip)
	{
		boolean inGraph = used.contains(type);
		chip.setBackground(inGraph ? Theme.ACCENT_BACKGROUND : Theme.NODE);
		chip.setForeground(inGraph ? Theme.TEXT : Theme.BODY);
		chip.setBorder(Theme.box(inGraph ? Theme.ACCENT : Theme.LINE, 3, 8, 3, 8));
	}
}
