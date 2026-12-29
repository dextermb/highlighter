package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.GroupNames;
import com.dextermb.highlighter.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Collection;
import java.util.function.BiConsumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class TemplatePopover
{
	private static final int WIDTH = 300;

	private TemplatePopover()
	{
	}

	static void show(Component anchor, int x, int y, int nodes, int wires, boolean linkable, Collection<String> taken,
		BiConsumer<String, Boolean> save)
	{
		JPopupMenu popup = new JPopupMenu();
		popup.setBorder(BorderFactory.createLineBorder(Theme.MENU_LINE));
		popup.setBackground(Theme.PANEL);
		JPanel body = new JPanel();
		body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
		body.setBackground(Theme.PANEL);
		body.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

		body.add(Theme.left(Theme.overline("Save as template", Theme.MUTED)));
		body.add(Box.createVerticalStrut(10));
		body.add(Theme.left(Theme.label("Name", Theme.MUTED, Font.PLAIN, 12)));
		body.add(Box.createVerticalStrut(4));
		JTextField name = Theme.field("", false);
		name.getAccessibleContext().setAccessibleName("Template name");
		Dimension field = new Dimension(WIDTH, 32);
		name.setPreferredSize(field);
		name.setMaximumSize(field);
		body.add(Theme.left(name));
		body.add(Box.createVerticalStrut(4));
		JLabel problem = Theme.label(" ", Theme.DANGER, Font.PLAIN, 12);
		body.add(Theme.left(problem));
		body.add(Box.createVerticalStrut(6));
		body.add(Theme.left(Theme.label(count(nodes, "node") + " \u00b7 " + count(wires, "wire") + " inside the selection",
			Theme.BODY, Font.PLAIN, 12)));
		body.add(Box.createVerticalStrut(2));
		body.add(Theme.left(Theme.wrapped("A wire to a node outside the selection is not part of the template.", Theme.FAINT, Font.PLAIN, 12, WIDTH)));
		body.add(Box.createVerticalStrut(10));

		JCheckBox link = new JCheckBox("Link these nodes to the template");
		link.setOpaque(false);
		link.setForeground(Theme.BODY);
		link.setFont(Theme.font(Font.PLAIN, 12));
		link.setSelected(linkable);
		link.setEnabled(linkable);
		body.add(Theme.left(link));
		body.add(Theme.left(Theme.wrapped(linkable
			? "Linked nodes are locked, and change when the template changes."
			: "The selection holds nodes of an instance, so the nodes stay as they are.", Theme.FAINT, Font.PLAIN, 12, WIDTH)));
		body.add(Box.createVerticalStrut(14));

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		buttons.setOpaque(false);
		JButton cancel = Theme.button("Cancel", Theme.PANEL, Theme.BODY, Theme.FIELD_LINE);
		JButton ok = Theme.button("Save template", Theme.ACCENT, Theme.ON_ACCENT, Theme.ACCENT);
		ok.setFont(Theme.font(Font.BOLD, 13));
		buttons.add(cancel);
		buttons.add(ok);
		JPanel row = new JPanel(new BorderLayout());
		row.setOpaque(false);
		row.add(buttons, BorderLayout.EAST);
		row.setMaximumSize(new Dimension(WIDTH, row.getPreferredSize().height));
		body.add(Theme.left(row));

		Runnable check = () ->
		{
			String text = GroupNames.problem(name.getText(), taken, "template");
			problem.setText(text == null || name.getText().isEmpty() ? " " : text);
			ok.setEnabled(text == null);
		};
		name.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				check.run();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				check.run();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				check.run();
			}
		});
		check.run();
		Runnable submit = () ->
		{
			if (GroupNames.problem(name.getText(), taken, "template") == null)
			{
				popup.setVisible(false);
				save.accept(name.getText().trim(), link.isSelected());
			}
		};
		ok.addActionListener(e -> submit.run());
		cancel.addActionListener(e -> popup.setVisible(false));
		name.addActionListener(e -> submit.run());
		body.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
		body.getActionMap().put("cancel", new AbstractAction()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				popup.setVisible(false);
			}
		});
		popup.add(body);
		popup.show(anchor, x, y);
		SwingUtilities.invokeLater(name::requestFocusInWindow);
	}

	private static String count(int number, String noun)
	{
		return number + " " + noun + (number == 1 ? "" : "s");
	}
}
