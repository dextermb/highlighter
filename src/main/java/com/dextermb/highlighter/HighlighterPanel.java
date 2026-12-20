package com.dextermb.highlighter;

import com.dextermb.highlighter.library.LibraryRow;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

class HighlighterPanel extends PluginPanel
{
	private final PanelActions actions;
	private final JPanel rows = new JPanel();

	HighlighterPanel(PanelActions actions)
	{
		this.actions = actions;
		setLayout(new BorderLayout(0, 6));
		setBorder(new EmptyBorder(8, 8, 8, 8));

		JPanel top = new JPanel(new BorderLayout(0, 6));
		JLabel title = new JLabel("Highlighter");
		title.setFont(FontManager.getRunescapeBoldFont());
		top.add(title, BorderLayout.NORTH);
		JPanel buttons = new JPanel(new GridLayout(1, 3, 4, 0));
		buttons.add(button("+ New", "Make an empty filter", this::askForName));
		buttons.add(button("Import", "Copy a filter file into the filters folder", actions::importFilter));
		buttons.add(button("Folder", "Open the filters folder", actions::openFolder));
		top.add(buttons, BorderLayout.SOUTH);
		add(top, BorderLayout.NORTH);

		rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
		add(rows, BorderLayout.CENTER);
		show(java.util.Collections.emptyList());
	}

	void show(List<LibraryRow> list)
	{
		rows.removeAll();
		if (list.isEmpty())
		{
			JLabel empty = new JLabel("<html>No filters yet. Click New, or put a .json file in the filters folder.</html>");
			empty.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
			rows.add(empty);
		}
		for (LibraryRow row : list)
		{
			rows.add(row(row));
			rows.add(javax.swing.Box.createVerticalStrut(4));
		}
		rows.revalidate();
		rows.repaint();
	}

	private JPanel row(LibraryRow row)
	{
		JPanel panel = new JPanel(new BorderLayout(4, 0));
		panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		panel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
		panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

		JPanel left = new JPanel(new GridLayout(1, 3, 2, 0));
		left.setOpaque(false);
		left.add(small("\u25B2", "Move up", () -> actions.move(row.getFile(), -1)));
		left.add(small("\u25BC", "Move down", () -> actions.move(row.getFile(), 1)));
		JCheckBox on = new JCheckBox();
		on.setOpaque(false);
		on.setSelected(row.isEnabled());
		on.setToolTipText("Turn this filter on or off");
		on.addActionListener(e -> actions.setEnabled(row.getFile(), on.isSelected()));
		left.add(on);
		panel.add(left, BorderLayout.WEST);

		JLabel title = new JLabel(row.getTitle());
		title.setToolTipText(row.getError() != null ? row.getError() : row.getFile());
		if (row.getError() != null)
		{
			title.setForeground(ColorScheme.PROGRESS_ERROR_COLOR);
		}
		panel.add(title, BorderLayout.CENTER);

		JPanel right = new JPanel(new BorderLayout(4, 0));
		right.setOpaque(false);
		JLabel flow = new JLabel(row.getFlow());
		flow.setForeground(row.getError() != null ? ColorScheme.PROGRESS_ERROR_COLOR : ColorScheme.LIGHT_GRAY_COLOR);
		flow.setToolTipText(row.getError());
		right.add(flow, BorderLayout.CENTER);
		right.add(small("\u270E", "Edit this filter", () -> actions.edit(row.getFile())), BorderLayout.EAST);
		panel.add(right, BorderLayout.EAST);
		return panel;
	}

	private void askForName()
	{
		String name = JOptionPane.showInputDialog(this, "Name of the new filter:", "New filter", JOptionPane.PLAIN_MESSAGE);
		if (name != null && !name.trim().isEmpty())
		{
			actions.newFilter(name.trim());
		}
	}

	private static JButton button(String text, String tip, Runnable action)
	{
		JButton button = new JButton(text);
		button.setToolTipText(tip);
		button.setFocusPainted(false);
		button.addActionListener(e -> action.run());
		return button;
	}

	private static JButton small(String text, String tip, Runnable action)
	{
		JButton button = button(text, tip, action);
		button.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
		button.setPreferredSize(new Dimension(18, 18));
		return button;
	}
}
