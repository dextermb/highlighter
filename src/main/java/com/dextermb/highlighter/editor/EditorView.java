package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import com.dextermb.highlighter.sound.SoundNames;
import com.dextermb.highlighter.sound.SoundVolume;
import com.dextermb.highlighter.ui.FilledButton;
import com.dextermb.highlighter.ui.FilledToggle;
import com.dextermb.highlighter.ui.Icons;
import com.dextermb.highlighter.ui.Switch;
import com.dextermb.highlighter.ui.Theme;
import com.google.gson.JsonElement;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.JViewport;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

class EditorView extends JPanel
{
	interface Listener
	{
		void changed();

		void setting(String id, String key, JsonElement old, String text);

		void editAsJson();

		void save();

		void preview(boolean on);

		void deleteFilter();

		void play(int soundId, int volume);
	}

	private static final int TEXT_WIDTH = 280;

	private final Listener listener;
	private final SoundNames sounds;
	private final EditorWindow.SoundFolderSource folders;
	private final EditorWindow.ItemSource items;
	private final EditorWindow.NpcSource npcs;
	private final Palette palette;
	private final JScrollPane scroll = new JScrollPane();
	private final JLabel zoomLabel = Theme.label("100%", Theme.MUTED, Font.PLAIN, 12);
	private final JTextField name = Theme.field("", false);
	private final JToggleButton pass = new FilledToggle("Pass");
	private final JToggleButton stop = new FilledToggle("Stop");
	private final JComboBox<String> scope = new JComboBox<>(ScopeLabels.labels());
	private final JLabel savedLabel = Theme.label(" ", Theme.FAINT, Font.PLAIN, 12);
	private final JPanel settings = column();
	private final Switch previewSwitch = new Switch();
	private final JLabel previewText = Theme.label("", Theme.MUTED, Font.PLAIN, 12);
	private final JPanel previewLines = column();
	private final JLabel statusLabel = Theme.label(" ", Theme.MUTED, Font.PLAIN, 12);
	private Graph graph;
	private GraphCanvas canvas;
	private boolean syncing;
	private String summary = " ";
	private Color summaryDot = Theme.GOOD;
	private String message;
	private String hint;

	EditorView(String file, SoundNames sounds, EditorWindow.SoundFolderSource folders, EditorWindow.ItemSource items,
		EditorWindow.NpcSource npcs, Listener listener)
	{
		super(new BorderLayout());
		this.listener = listener;
		this.sounds = sounds;
		this.folders = folders;
		this.items = items;
		this.npcs = npcs;
		setBackground(Theme.WINDOW);
		palette = new Palette(type -> canvas.add(type, canvas.visibleOrigin()));
		add(toolbar(), BorderLayout.NORTH);
		JPanel body = new JPanel(new BorderLayout());
		body.add(palette, BorderLayout.WEST);
		body.add(canvasLayer(), BorderLayout.CENTER);
		body.add(side(), BorderLayout.EAST);
		add(body, BorderLayout.CENTER);
		add(statusBar(file), BorderLayout.SOUTH);
		previewOff();
	}

	void use(Graph next)
	{
		double zoom = canvas == null ? 1 : canvas.getZoom();
		graph = next;
		canvas = new GraphCanvas(graph, this::canvasChanged, this::showSettings, this::hint);
		canvas.addPropertyChangeListener("zoom", e -> zoomLabel.setText(Math.round(canvas.getZoom() * 100) + "%"));
		canvas.setZoom(zoom);
		scroll.setViewportView(canvas);
		syncing = true;
		name.setText(graph.getName());
		pass.setSelected(!"stop".equals(graph.getFlow()));
		stop.setSelected("stop".equals(graph.getFlow()));
		scope.setSelectedItem(ScopeLabels.label(graph.getStateScope()));
		syncing = false;
		styleFlow();
		showSettings(Collections.emptySet());
	}

	boolean previewOn()
	{
		return previewSwitch.isSelected();
	}

	void status(String text, boolean error, boolean warning)
	{
		summary = text;
		summaryDot = error ? Theme.DANGER : warning ? Theme.WARNING : Theme.GOOD;
		message = null;
		showStatus();
	}

	void message(String text)
	{
		message = text;
		showStatus();
	}

	void saved(boolean clean)
	{
		savedLabel.setText(clean ? "Saved" : "Unsaved changes");
		savedLabel.setForeground(clean ? Theme.FAINT : Theme.WARNING);
	}

	void saving()
	{
		savedLabel.setText("Saving\u2026");
		savedLabel.setForeground(Theme.FAINT);
	}

	void preview(int stacks, List<Preview.Line> lines)
	{
		previewLines.removeAll();
		boolean broken = !lines.isEmpty() && lines.get(0).isError();
		Theme.wrap(previewText, broken ? "The filter does not load, so the preview cannot run it."
			: stacks + (stacks == 1 ? " stack" : " stacks") + " on the ground near you. The result of this filter only, with the unsaved changes.", TEXT_WIDTH);
		for (Preview.Line line : lines)
		{
			JPanel row = column();
			row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DIVIDER),
				BorderFactory.createEmptyBorder(8, 0, 8, 0)));
			row.add(Theme.left(Theme.wrapped(line.getStack(), line.isError() ? Theme.DANGER : Theme.TEXT, Font.PLAIN, 13, TEXT_WIDTH)));
			row.add(Box.createVerticalStrut(3));
			JLabel styles = Theme.wrapped(line.getStyles(), line.isError() ? Theme.BODY : Theme.MUTED, Font.PLAIN, 12, TEXT_WIDTH - 18);
			if (line.getColour() != null)
			{
				JPanel swatched = new JPanel(new BorderLayout(6, 0));
				swatched.setOpaque(false);
				swatched.add(new JLabel(swatch(line.getColour(), 12)), BorderLayout.WEST);
				swatched.add(styles, BorderLayout.CENTER);
				swatched.setMaximumSize(swatched.getPreferredSize());
				row.add(Theme.left(swatched));
			}
			else
			{
				row.add(Theme.left(styles));
			}
			previewLines.add(Theme.left(row));
		}
		previewLines.revalidate();
		previewLines.repaint();
	}

	private void canvasChanged()
	{
		canvas.revalidate();
		canvas.repaint();
		showSettings(canvas.getSelection());
		listener.changed();
	}

	private void hint(String text)
	{
		hint = text;
		showStatus();
	}

	private void showStatus()
	{
		String text = hint != null ? hint : message != null ? message : summary;
		statusLabel.setText(text);
		statusLabel.setToolTipText(text);
		statusLabel.setIcon(Icons.dot(hint != null ? Theme.ACCENT : summaryDot, 8));
	}

	private JPanel toolbar()
	{
		JPanel bar = new JPanel();
		bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));
		bar.setBackground(Theme.PANEL);
		bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(12, 16, 12, 16)));

		bar.add(Theme.label("Name", Theme.MUTED, Font.PLAIN, 12));
		bar.add(Box.createHorizontalStrut(8));
		fixed(name, 170, 32);
		name.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				nameChanged();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				nameChanged();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				nameChanged();
			}
		});
		bar.add(name);
		bar.add(Box.createHorizontalStrut(20));

		bar.add(Theme.label("Flow", Theme.MUTED, Font.PLAIN, 12));
		bar.add(Box.createHorizontalStrut(8));
		JPanel flow = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 2));
		flow.setBackground(Theme.FIELD);
		flow.setBorder(BorderFactory.createLineBorder(Theme.FIELD_LINE));
		ButtonGroup group = new ButtonGroup();
		for (JToggleButton button : new JToggleButton[]{pass, stop})
		{
			button.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
			group.add(button);
			flow.add(button);
			button.addActionListener(e ->
			{
				if (!syncing)
				{
					graph.setFlow(stop.isSelected() ? "stop" : "pass");
					styleFlow();
					listener.changed();
				}
			});
		}
		pass.setToolTipText("The filters below this one also run on the item");
		stop.setToolTipText("When this filter matches, the filters below it do not run on the item");
		flow.setMaximumSize(flow.getPreferredSize());
		bar.add(flow);
		bar.add(Box.createHorizontalStrut(20));

		bar.add(Theme.label("State resets", Theme.MUTED, Font.PLAIN, 12));
		bar.add(Box.createHorizontalStrut(8));
		scope.setBackground(Theme.FIELD);
		scope.setForeground(Theme.TEXT);
		scope.setMaximumSize(new Dimension(190, 32));
		scope.setToolTipText("When the counters and variables of this filter go back to empty");
		scope.addActionListener(e ->
		{
			if (!syncing)
			{
				graph.setStateScope(ScopeLabels.value((String) scope.getSelectedItem()));
				listener.changed();
			}
		});
		bar.add(scope);
		bar.add(Box.createHorizontalGlue());

		JButton delete = Theme.button("Delete filter", Theme.PANEL, Theme.DANGER, Theme.DANGER_BORDER);
		delete.setIcon(Icons.bin(Theme.DANGER));
		delete.setIconTextGap(6);
		delete.setToolTipText("Delete this filter file and its saved state");
		delete.addActionListener(e -> listener.deleteFilter());
		bar.add(delete);
		bar.add(Box.createHorizontalStrut(8));

		JButton json = Theme.button("Edit as JSON", Theme.PANEL, Theme.BODY, Theme.FIELD_LINE);
		json.setIcon(Icons.code(Theme.BODY));
		json.setIconTextGap(6);
		json.addActionListener(e -> listener.editAsJson());
		bar.add(json);
		bar.add(Box.createHorizontalStrut(12));
		JButton save = Theme.button("Save", Theme.ACCENT, Theme.ON_ACCENT, Theme.ACCENT);
		save.setFont(Theme.font(Font.BOLD, 13));
		save.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
		save.addActionListener(e -> listener.save());
		bar.add(save);
		return bar;
	}

	private void nameChanged()
	{
		if (!syncing && graph != null)
		{
			graph.setName(name.getText());
			listener.changed();
		}
	}

	private void styleFlow()
	{
		for (JToggleButton button : new JToggleButton[]{pass, stop})
		{
			button.setBackground(button.isSelected() ? Theme.ACCENT : Theme.FIELD);
			button.setForeground(button.isSelected() ? Theme.ON_ACCENT : Theme.MUTED);
			button.setFont(Theme.font(button.isSelected() ? Font.BOLD : Font.PLAIN, 12));
		}
	}

	private JLayeredPane canvasLayer()
	{
		scroll.setBorder(null);
		scroll.getViewport().setBackground(Theme.FIELD);
		scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
		JPanel zoom = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		zoom.setBackground(Theme.PANEL);
		zoom.setBorder(BorderFactory.createLineBorder(Theme.FIELD_LINE));
		zoom.add(zoomButton("-", "Zoom out", -1));
		zoomLabel.setHorizontalAlignment(JLabel.CENTER);
		fixed(zoomLabel, 48, 30);
		zoom.add(zoomLabel);
		zoom.add(zoomButton("+", "Zoom in", 1));
		JLayeredPane layer = new JLayeredPane()
		{
			@Override
			public void doLayout()
			{
				scroll.setBounds(0, 0, getWidth(), getHeight());
				Dimension size = zoom.getPreferredSize();
				int scrollbar = scroll.getVerticalScrollBar().isVisible() ? scroll.getVerticalScrollBar().getWidth() : 0;
				int bottom = scroll.getHorizontalScrollBar().isVisible() ? scroll.getHorizontalScrollBar().getHeight() : 0;
				zoom.setBounds(getWidth() - size.width - 16 - scrollbar, getHeight() - size.height - 16 - bottom, size.width, size.height);
			}
		};
		layer.add(scroll, JLayeredPane.DEFAULT_LAYER);
		layer.add(zoom, JLayeredPane.PALETTE_LAYER);
		return layer;
	}

	private JButton zoomButton(String text, String tip, int direction)
	{
		JButton button = Theme.button(text, Theme.PANEL, Theme.BODY, Theme.PANEL);
		button.setBorder(BorderFactory.createEmptyBorder());
		button.setFont(Theme.font(Font.PLAIN, 16));
		button.setToolTipText(tip);
		button.getAccessibleContext().setAccessibleName(tip);
		fixed(button, 32, 30);
		button.addActionListener(e -> canvas.zoomStep(direction));
		return button;
	}

	private JComponent side()
	{
		JPanel side = column();
		side.setBackground(Theme.PANEL);
		settings.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(16, 16, 16, 16)));
		side.add(Theme.left(settings));

		JPanel preview = column();
		preview.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
		JPanel header = new JPanel(new BorderLayout());
		header.setOpaque(false);
		header.add(Theme.label("Preview", Theme.TEXT, Font.BOLD, 15), BorderLayout.WEST);
		previewSwitch.setToolTipText("Preview the stacks on the ground");
		previewSwitch.getAccessibleContext().setAccessibleName("Preview the stacks on the ground");
		previewSwitch.addActionListener(e ->
		{
			if (previewSwitch.isSelected())
			{
				Theme.wrap(previewText, "Reading the stacks on the ground\u2026", TEXT_WIDTH);
			}
			else
			{
				previewOff();
			}
			listener.preview(previewSwitch.isSelected());
		});
		header.add(previewSwitch, BorderLayout.EAST);
		header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		preview.add(Theme.left(header));
		preview.add(Box.createVerticalStrut(10));
		preview.add(Theme.left(previewText));
		preview.add(Box.createVerticalStrut(6));
		preview.add(Theme.left(previewLines));
		preview.add(Box.createVerticalStrut(10));
		preview.add(Theme.left(Theme.wrapped("Counters and variables use a copy here. The preview never changes the real state.", Theme.FAINT, Font.PLAIN, 12, TEXT_WIDTH)));
		side.add(Theme.left(preview));

		JPanel top = new JPanel(new BorderLayout());
		top.setBackground(Theme.PANEL);
		top.add(side, BorderLayout.NORTH);
		JScrollPane pane = new JScrollPane(top, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		pane.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.DIVIDER));
		pane.getViewport().setBackground(Theme.PANEL);
		pane.setPreferredSize(new Dimension(320, 400));
		return pane;
	}

	private void previewOff()
	{
		previewLines.removeAll();
		previewLines.revalidate();
		Theme.wrap(previewText, "Turn on to see what this filter does to the stacks on the ground near you.", TEXT_WIDTH);
	}

	private void showSettings(Set<String> ids)
	{
		settings.removeAll();
		GraphNode node = null;
		for (GraphNode each : graph.nodes())
		{
			if (ids.size() == 1 && ids.contains(each.getId()))
			{
				node = each;
			}
		}
		if (ids.size() > 1)
		{
			settings.add(Theme.left(Theme.label("Settings", Theme.TEXT, Font.BOLD, 15)));
			settings.add(Box.createVerticalStrut(8));
			settings.add(Theme.left(Theme.wrapped(ids.size() + " nodes selected. Drag one of them to move them all.",
				Theme.MUTED, Font.PLAIN, 12, TEXT_WIDTH)));
		}
		else if (node == null)
		{
			settings.add(Theme.left(Theme.label("Settings", Theme.TEXT, Font.BOLD, 15)));
			settings.add(Box.createVerticalStrut(8));
			settings.add(Theme.left(Theme.wrapped("Select a node to change its settings. Right-click the canvas,"
				+ " or drag a type from the palette, to add a node.", Theme.MUTED, Font.PLAIN, 12, TEXT_WIDTH)));
		}
		else
		{
			nodeSettings(node);
		}
		settings.revalidate();
		settings.repaint();
	}

	private void nodeSettings(GraphNode node)
	{
		JPanel header = new JPanel(new BorderLayout(8, 0));
		header.setOpaque(false);
		header.add(Theme.label(NodeLabels.name(node.getType()), Theme.TEXT, Font.BOLD, 15), BorderLayout.WEST);
		header.add(Theme.label(NodeLabels.heading(node.getType()).toUpperCase(Locale.ROOT) + " NODE", Theme.FAINT, Font.BOLD, 11), BorderLayout.EAST);
		header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
		settings.add(Theme.left(header));

		for (Map.Entry<String, JsonElement> setting : node.getSettings().entrySet())
		{
			settings.add(Box.createVerticalStrut(12));
			settings.add(Theme.left(settingField(node.getId(), node.getType(), setting.getKey(), setting.getValue())));
		}
		String help = help(node.getType());
		if (help != null)
		{
			settings.add(Box.createVerticalStrut(12));
			settings.add(Theme.left(Theme.wrapped(help, Theme.MUTED, Font.PLAIN, 12, TEXT_WIDTH)));
		}
		if (GraphCheck.idle(graph).contains(node.getId()))
		{
			settings.add(Box.createVerticalStrut(12));
			settings.add(Theme.left(Theme.wrapped("This node is not connected, so it has no effect.", Theme.WARNING, Font.PLAIN, 12, TEXT_WIDTH)));
		}
		settings.add(Box.createVerticalStrut(14));
		settings.add(Theme.left(deleteButton()));
	}

	private JComponent settingField(String id, String type, String key, JsonElement value)
	{
		if ("style.sound".equals(type) && "soundId".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber())
		{
			return soundField(id, key, value);
		}
		if (type.startsWith("lookup.") && "item".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber())
		{
			return itemField(id, key, value);
		}
		if ("npc.match".equals(type) && "npc".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber())
		{
			return npcField(id, key, value);
		}
		if ("style.sound".equals(type) && "volume".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber())
		{
			return volumeField(id, type, key, value);
		}
		List<String> choices = NodeCatalog.choices(type, key);
		if (!choices.isEmpty())
		{
			return choiceField(id, type, key, value, choices);
		}
		if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean())
		{
			JCheckBox box = new JCheckBox(NodeLabels.setting(type, key), value.getAsBoolean());
			box.setOpaque(false);
			box.setForeground(Theme.BODY);
			box.setFont(Theme.font(Font.PLAIN, 13));
			box.addActionListener(e -> applySetting(id, key, value, String.valueOf(box.isSelected())));
			return box;
		}
		JPanel field = column();
		field.add(Theme.left(Theme.label(NodeLabels.setting(type, key), Theme.MUTED, Font.PLAIN, 12)));
		field.add(Box.createVerticalStrut(6));
		String text = value.isJsonPrimitive() ? value.getAsString() : value.toString();
		Color colour = GraphCanvas.colour(text);
		if (colour != null)
		{
			ColourField picker = new ColourField(NodeLabels.setting(type, key), colour, hex -> applySetting(id, key, value, hex));
			picker.setPreferredSize(new Dimension(TEXT_WIDTH, 32));
			picker.setMaximumSize(new Dimension(TEXT_WIDTH, 32));
			field.add(Theme.left(picker));
			return field;
		}
		JTextField input = Theme.field(text, true);
		input.getAccessibleContext().setAccessibleName(NodeLabels.setting(type, key));
		input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		field.add(Theme.left(input));
		input.addActionListener(e -> applySetting(id, key, value, input.getText()));
		input.addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusLost(FocusEvent e)
			{
				applySetting(id, key, value, input.getText());
			}
		});
		return field;
	}

	private JComponent choiceField(String id, String type, String key, JsonElement value, List<String> choices)
	{
		List<String> values = new ArrayList<>(choices);
		String current = value.isJsonPrimitive() ? value.getAsString() : value.toString();
		if (!values.contains(current))
		{
			values.add(current);
		}
		JComboBox<String> box = new JComboBox<>();
		for (String each : values)
		{
			box.addItem(choices.contains(each) ? NodeLabels.choice(each) : each);
		}
		box.setSelectedIndex(values.indexOf(current));
		box.setBackground(Theme.FIELD);
		box.setForeground(Theme.TEXT);
		box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		box.getAccessibleContext().setAccessibleName(NodeLabels.setting(type, key));
		box.addActionListener(e -> applySetting(id, key, value, values.get(box.getSelectedIndex())));
		JPanel field = column();
		field.add(Theme.left(Theme.label(NodeLabels.setting(type, key), Theme.MUTED, Font.PLAIN, 12)));
		field.add(Box.createVerticalStrut(6));
		field.add(Theme.left(box));
		return field;
	}

	private JComponent soundField(String id, String key, JsonElement value)
	{
		JPanel field = column();
		field.add(Theme.left(Theme.label("Sound", Theme.MUTED, Font.PLAIN, 12)));
		field.add(Box.createVerticalStrut(6));
		SoundField sound = new SoundField(sounds, folders, each -> listener.play(each, SoundVolume.toClient(volume(id))), value.getAsInt(),
			text -> applySetting(id, key, value, text));
		sound.setPreferredSize(new Dimension(TEXT_WIDTH, 32));
		sound.setMaximumSize(new Dimension(TEXT_WIDTH, 32));
		field.add(Theme.left(sound));
		return field;
	}

	private JComponent itemField(String id, String key, JsonElement value)
	{
		JPanel field = column();
		field.add(Theme.left(Theme.label("Item", Theme.MUTED, Font.PLAIN, 12)));
		field.add(Box.createVerticalStrut(6));
		ItemField item = new ItemField(items, value.getAsInt(), text -> applySetting(id, key, value, text));
		item.setPreferredSize(new Dimension(TEXT_WIDTH, 32));
		item.setMaximumSize(new Dimension(TEXT_WIDTH, 32));
		field.add(Theme.left(item));
		return field;
	}

	private JComponent npcField(String id, String key, JsonElement value)
	{
		JPanel field = column();
		field.add(Theme.left(Theme.label("NPC", Theme.MUTED, Font.PLAIN, 12)));
		field.add(Box.createVerticalStrut(6));
		NpcField npc = new NpcField(npcs, value.getAsInt(), text -> applySetting(id, key, value, text));
		npc.setPreferredSize(new Dimension(TEXT_WIDTH, 32));
		npc.setMaximumSize(new Dimension(TEXT_WIDTH, 32));
		field.add(Theme.left(npc));
		return field;
	}

	private JComponent volumeField(String id, String type, String key, JsonElement value)
	{
		int percent = Math.max(1, Math.min(100, value.getAsInt()));
		JSlider slider = new JSlider(1, 100, percent);
		slider.setOpaque(false);
		slider.setForeground(Theme.BODY);
		slider.getAccessibleContext().setAccessibleName(NodeLabels.setting(type, key));
		JLabel shown = Theme.label(percent + "%", Theme.BODY, Font.PLAIN, 13);
		shown.setPreferredSize(new Dimension(44, 20));
		shown.setHorizontalAlignment(JLabel.RIGHT);
		slider.addChangeListener(e ->
		{
			shown.setText(slider.getValue() + "%");
			if (!slider.getValueIsAdjusting())
			{
				applySetting(id, key, value, String.valueOf(slider.getValue()));
			}
		});
		JPanel line = new JPanel(new BorderLayout(8, 0));
		line.setOpaque(false);
		line.add(slider, BorderLayout.CENTER);
		line.add(shown, BorderLayout.EAST);
		line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		JPanel field = column();
		field.add(Theme.left(Theme.label(NodeLabels.setting(type, key), Theme.MUTED, Font.PLAIN, 12)));
		field.add(Box.createVerticalStrut(6));
		field.add(Theme.left(line));
		return field;
	}

	private int volume(String id)
	{
		for (GraphNode node : graph.nodes())
		{
			JsonElement volume = node.getSettings().get("volume");
			if (node.getId().equals(id) && volume != null && volume.isJsonPrimitive() && volume.getAsJsonPrimitive().isNumber())
			{
				return Math.max(1, Math.min(100, volume.getAsInt()));
			}
		}
		return SoundVolume.DEFAULT_PERCENT;
	}

	private void applySetting(String id, String key, JsonElement old, String text)
	{
		listener.setting(id, key, old, text);
		canvas.revalidate();
		canvas.repaint();
	}

	private JButton deleteButton()
	{
		JButton delete = new FilledButton("");
		delete.setBackground(Theme.PANEL);
		delete.setLayout(new BorderLayout(8, 0));
		JLabel left = Theme.label("Delete node", Theme.DANGER, Font.PLAIN, 13);
		left.setIcon(Icons.bin(Theme.DANGER));
		left.setIconTextGap(8);
		delete.add(left, BorderLayout.WEST);
		delete.add(Theme.label("Delete key", Theme.DANGER_MUTED, Font.PLAIN, 11), BorderLayout.EAST);
		delete.getAccessibleContext().setAccessibleName("Delete node");
		delete.setBorder(Theme.box(Theme.DANGER_BORDER, 8, 12, 8, 12));
		delete.setPreferredSize(new Dimension(TEXT_WIDTH, 36));
		delete.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
		delete.addActionListener(e -> canvas.deleteSelection());
		return delete;
	}

	private static String help(String type)
	{
		String help = typeHelp(type);
		if (!NodeCatalog.defaults(type).has(NodeCatalog.NO_VALUE_IS_ZERO))
		{
			return help;
		}
		String zero = "Tick No value gives 0 to get 0 in place of no value.";
		return help == null ? zero : help + " " + zero;
	}

	private static String typeHelp(String type)
	{
		switch (type)
		{
			case "text.wildcard":
				return "* matches any text. ? matches one character. Upper and lower case are the same. The input is usually the item name,"
					+ " so *rune* matches Nature rune and Rune scimitar.";
			case "text.regex":
				return "A Java regular expression. A slow pattern stops at the step limit.";
			case "text.regexGroup":
				return "Gives the text of one group of the pattern. Group 0 is the whole match, and 1 is the first group in ( )."
					+ " No match gives no value.";
			case "text.toNumber":
				return "Reads a whole number, such as 75 or 1,234. Any other text gives no value.";
			case "text.fromNumber":
				return "Shows the number with digit groups, for example 1,234, as Format text does. No value gives no value.";
			case "item.charges":
				return "The charges of one item, for example 4 for Amulet of glory(4) and 0 for Amulet of glory."
					+ " A Barrows piece gives its charges after you click Check on it."
					+ " An item with unlimited charges, or with no known count, gives no value."
					+ " An item with unlimited charges gives no value also when No value gives 0 is ticked.";
			case "item.canHaveCharges":
				return "Yes for an item that has charges, even 0 or unlimited charges, for example Amulet of glory and Prayer potion(3)."
					+ " A Barrows piece gives yes also before you click Check on it.";
			case "item.canDegrade":
				return "Yes for an item that degrades, for example each form of a Barrows piece, from repaired to broken."
					+ " When Track Barrows wear is off in the settings, a Barrows piece gives no.";
			case "item.chargesText":
				return "Gives Infinity for an item with unlimited charges, or the charges as text, for example 2,500."
					+ " Wire it into the Text input of a label.";
			case "item.gePrice":
			case "item.stackGeValue":
				return "An item with no Grand Exchange price gives no value, so no compare matches it.";
			case "item.tradeable":
			case "lookup.tradeable":
				return "Yes for an item that you can sell on the Grand Exchange. A noted item gives the answer for the item itself.";
			case "lookup.gePrice":
				return "The Grand Exchange price of the chosen item, for example Nature rune for the profit of High Alchemy."
					+ " An item with no price gives no value. A noted item gives the price of the item itself.";
			case "lookup.haPrice":
				return "The High Alchemy price of the chosen item. A noted item gives the price of the item itself.";
			case "text.format":
				return "Write {a}, {b}, {c} or {d} in the template. Each one shows the value on that input."
					+ " A number shows with digit groups, for example 1,234.";
			case "item.ownership":
				return "Yes when one of the ticked owners owns the stack. Anyone's also matches a stack with no owner.";
			case "item.ownershipText":
				return "Gives Mine, My group, Other player or No owner. Wire it into Format text to show it in a label.";
			case "style.sound":
				return "Search by name, or type an ID. The sound plays also when game sounds are muted."
					+ " The volume applies only when game sounds are muted. When they are on, the game volume applies.";
			case "style.despawnCountdown":
				return "A stack with no timer shows no countdown.";
			case "style.label":
			case "style.notification":
				return "A text wired into the input Text, for example from Format text, replaces the fixed text.";
			default:
				return null;
		}
	}

	private JPanel statusBar(String file)
	{
		JPanel bar = new JPanel(new BorderLayout(16, 0));
		bar.setBackground(Theme.BAR);
		bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(8, 16, 8, 16)));
		statusLabel.setIconTextGap(8);
		bar.add(statusLabel, BorderLayout.CENTER);
		JLabel where = Theme.label("filters/" + file, Theme.MUTED, Font.PLAIN, 11);
		where.setFont(Theme.mono(11));
		JPanel right = new JPanel();
		right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
		right.setOpaque(false);
		right.add(savedLabel);
		right.add(Box.createHorizontalStrut(16));
		right.add(where);
		bar.add(right, BorderLayout.EAST);
		return bar;
	}

	private static JPanel column()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		return panel;
	}

	private static void fixed(JComponent component, int width, int height)
	{
		Dimension size = new Dimension(width, height);
		component.setPreferredSize(size);
		component.setMaximumSize(size);
		component.setMinimumSize(size);
	}

	private static Icon swatch(Color colour, int size)
	{
		return new Icon()
		{
			@Override
			public void paintIcon(Component component, Graphics g, int x, int y)
			{
				g.setColor(colour);
				g.fillRoundRect(x, y, size, size, 5, 5);
			}

			@Override
			public int getIconWidth()
			{
				return size;
			}

			@Override
			public int getIconHeight()
			{
				return size;
			}
		};
	}
}
