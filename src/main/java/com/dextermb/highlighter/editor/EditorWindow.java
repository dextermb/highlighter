package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.NodeCatalog;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.Timer;
import javax.swing.WindowConstants;

public class EditorWindow extends JFrame
{
	public interface Saver
	{
		void save(String file, String json, Consumer<List<String>> done);
	}

	public interface StackSource
	{
		void current(Consumer<List<ItemValues>> done);
	}

	private static final int PREVIEW_MILLIS = 2000;

	private final Gson gson;
	private final String file;
	private final Saver saver;
	private final StackSource stacks;
	private final FilterLoader loader;
	private final FilterEngine engine = new FilterEngine();
	private final JCheckBox previewOn = new JCheckBox("Preview the stacks on the ground");
	private final JTextArea preview = new JTextArea(12, 24);
	private final Timer previewTimer = new Timer(PREVIEW_MILLIS, e -> refreshPreview());
	private final JScrollPane scroll = new JScrollPane();
	private final JPanel settings = new JPanel(new GridBagLayout());
	private final JLabel status = new JLabel(" ");
	private final JTextField name = new JTextField(16);
	private final JComboBox<String> flow = new JComboBox<>(new String[]{"pass", "stop"});
	private final JComboBox<String> scope = new JComboBox<>(new String[]{"logout", "bank", "session", "persisted"});
	private Graph graph;
	private GraphCanvas canvas;

	public EditorWindow(Gson gson, String file, String json, Saver saver, StackSource stacks, Runnable closed)
	{
		super("Highlighter - " + file);
		this.gson = gson;
		this.file = file;
		this.saver = saver;
		this.stacks = stacks;
		this.loader = new FilterLoader(gson);
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		addWindowListener(new WindowAdapter()
		{
			@Override
			public void windowClosed(WindowEvent e)
			{
				previewTimer.stop();
				closed.run();
			}
		});
		setLayout(new BorderLayout());
		add(toolbar(), BorderLayout.NORTH);
		add(palette(), BorderLayout.WEST);
		add(scroll, BorderLayout.CENTER);
		settings.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		JScrollPane side = new JScrollPane(settings);
		JPanel right = new JPanel(new BorderLayout());
		right.add(side, BorderLayout.CENTER);
		right.add(previewPanel(), BorderLayout.SOUTH);
		right.setPreferredSize(new Dimension(300, 400));
		add(right, BorderLayout.EAST);
		status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
		add(status, BorderLayout.SOUTH);
		setSize(1200, 760);
		setLocationByPlatform(true);

		Graph parsed = Graph.parse(gson, json);
		if (parsed == null)
		{
			use(Graph.parse(gson, com.dextermb.highlighter.library.NewFilter.json(gson, file)));
			status.setText("This file is not a JSON object. Fix it in \"Edit as JSON\".");
			editAsJson(json);
		}
		else
		{
			use(parsed);
		}
	}

	private JToolBar toolbar()
	{
		JToolBar bar = new JToolBar();
		bar.setFloatable(false);
		bar.add(new JLabel("Name "));
		bar.add(name);
		name.addActionListener(e -> graph.setName(name.getText()));
		name.addFocusListener(new java.awt.event.FocusAdapter()
		{
			@Override
			public void focusLost(java.awt.event.FocusEvent e)
			{
				graph.setName(name.getText());
			}
		});
		bar.addSeparator();
		bar.add(new JLabel("Flow "));
		bar.add(flow);
		flow.addActionListener(e -> graph.setFlow((String) flow.getSelectedItem()));
		bar.addSeparator();
		bar.add(new JLabel("State "));
		bar.add(scope);
		scope.addActionListener(e -> graph.setStateScope((String) scope.getSelectedItem()));
		bar.addSeparator();
		JButton json = new JButton("Edit as JSON");
		json.addActionListener(e -> editAsJson(graph.toJson(gson)));
		bar.add(json);
		JButton save = new JButton("Save");
		save.addActionListener(e -> save());
		bar.add(save);
		return bar;
	}

	private JPanel previewPanel()
	{
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
		preview.setEditable(false);
		preview.setLineWrap(true);
		preview.setWrapStyleWord(true);
		previewOn.addActionListener(e ->
		{
			if (previewOn.isSelected())
			{
				previewTimer.start();
				refreshPreview();
			}
			else
			{
				previewTimer.stop();
				preview.setText("");
			}
		});
		panel.add(previewOn, BorderLayout.NORTH);
		panel.add(new JScrollPane(preview), BorderLayout.CENTER);
		return panel;
	}

	private void refreshPreview()
	{
		if (!previewOn.isSelected())
		{
			return;
		}
		String json = graph.toJson(gson);
		stacks.current(values ->
		{
			if (!previewOn.isSelected())
			{
				return;
			}
			List<String> lines = Preview.run(loader, engine, json, values);
			preview.setText(lines.isEmpty() ? "No stacks on the ground." : String.join("\n", lines));
		});
	}

	private JScrollPane palette()
	{
		JList<String> types = new JList<>(NodeCatalog.types().toArray(new String[0]));
		types.setToolTipText("Double-click a type to add a node");
		types.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				if (e.getClickCount() == 2 && types.getSelectedValue() != null)
				{
					Point view = scroll.getViewport().getViewPosition();
					canvas.add(types.getSelectedValue(), new Point(view.x + 40, view.y + 40));
				}
			}
		});
		JScrollPane pane = new JScrollPane(types);
		pane.setPreferredSize(new Dimension(190, 400));
		return pane;
	}

	private void use(Graph next)
	{
		graph = next;
		canvas = new GraphCanvas(graph, this::changed, this::showSettings);
		scroll.setViewportView(canvas);
		name.setText(graph.getName());
		flow.setSelectedItem(graph.getFlow());
		scope.setSelectedItem(graph.getStateScope());
		showSettings(null);
	}

	private void changed()
	{
		refreshPreview();
		canvas.revalidate();
		canvas.repaint();
		showSettings(canvas.getSelection());
	}

	private void showSettings(String id)
	{
		settings.removeAll();
		GridBagConstraints at = new GridBagConstraints();
		at.gridx = 0;
		at.gridy = 0;
		at.anchor = GridBagConstraints.NORTHWEST;
		at.fill = GridBagConstraints.HORIZONTAL;
		at.weightx = 1;
		at.insets = new Insets(2, 0, 2, 0);
		GraphNode node = null;
		for (GraphNode each : graph.nodes())
		{
			if (each.getId().equals(id))
			{
				node = each;
			}
		}
		if (node == null)
		{
			settings.add(new JLabel("<html>Right-click the canvas to add a node. Drag from an output to an input to connect.</html>"), at);
		}
		else
		{
			JLabel title = new JLabel(node.getId() + " (" + node.getType() + ")");
			title.setFont(title.getFont().deriveFont(Font.BOLD));
			settings.add(title, at);
			for (Map.Entry<String, JsonElement> setting : node.getSettings().entrySet())
			{
				at.gridy++;
				settings.add(new JLabel(setting.getKey()), at);
				at.gridy++;
				JTextField field = new JTextField(setting.getValue().isJsonPrimitive() ? setting.getValue().getAsString() : setting.getValue().toString());
				String nodeId = node.getId();
				JsonElement old = setting.getValue();
				Runnable apply = () -> graph.setSetting(nodeId, setting.getKey(), value(old, field.getText()));
				field.addActionListener(e -> apply.run());
				field.addFocusListener(new java.awt.event.FocusAdapter()
				{
					@Override
					public void focusLost(java.awt.event.FocusEvent e)
					{
						apply.run();
					}
				});
				settings.add(field, at);
			}
			at.gridy++;
			JButton delete = new JButton("Delete node");
			delete.addActionListener(e -> canvas.deleteSelection());
			settings.add(delete, at);
		}
		at.gridy++;
		at.weighty = 1;
		settings.add(new JPanel(), at);
		settings.revalidate();
		settings.repaint();
	}

	private static JsonElement value(JsonElement old, String text)
	{
		if (old.isJsonPrimitive() && old.getAsJsonPrimitive().isBoolean())
		{
			return new JsonPrimitive(Boolean.parseBoolean(text.trim()));
		}
		if (old.isJsonPrimitive() && old.getAsJsonPrimitive().isNumber())
		{
			try
			{
				return new JsonPrimitive(Long.parseLong(text.trim()));
			}
			catch (NumberFormatException e)
			{
				return new JsonPrimitive(text);
			}
		}
		return new JsonPrimitive(text);
	}

	private void editAsJson(String json)
	{
		JTextArea area = new JTextArea(json, 30, 80);
		area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		int answer = JOptionPane.showConfirmDialog(this, new JScrollPane(area), "Edit as JSON", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (answer != JOptionPane.OK_OPTION)
		{
			return;
		}
		Graph edited = Graph.parse(gson, area.getText());
		if (edited == null)
		{
			status.setText("That text is not a JSON object, so the editor did not change.");
			return;
		}
		use(edited);
		status.setText("The JSON is in the editor. Click Save to write the file.");
	}

	private void save()
	{
		graph.setName(name.getText());
		status.setText("Saving...");
		saver.save(file, graph.toJson(gson), errors ->
		{
			if (errors == null || errors.isEmpty())
			{
				status.setText("Saved.");
			}
			else
			{
				status.setText("Saved, but the filter does not load: " + String.join(" | ", errors));
			}
		});
	}
}
