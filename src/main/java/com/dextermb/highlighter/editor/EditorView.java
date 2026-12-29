package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import com.dextermb.highlighter.filter.SettingRange;
import com.dextermb.highlighter.sound.SoundNames;
import com.dextermb.highlighter.sound.SoundVolume;
import com.dextermb.highlighter.ui.FilledButton;
import com.dextermb.highlighter.ui.FilledToggle;
import com.dextermb.highlighter.ui.Icons;
import com.dextermb.highlighter.ui.Switch;
import com.dextermb.highlighter.ui.Theme;
import com.dextermb.highlighter.ui.WrapLayout;
import com.google.gson.JsonElement;
import javax.swing.JOptionPane;
import java.awt.Point;
import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import com.dextermb.highlighter.template.Instance;
import com.dextermb.highlighter.template.DroppedWire;
import com.dextermb.highlighter.library.FilterUse;
import com.dextermb.highlighter.library.TemplateEntry;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

class EditorView extends JPanel
{
	interface Listener
	{
		void changed();

		void setting(String id, String key, JsonElement old, String text);

		void editAsJson();

		void save();

		void preview(boolean on);

		void delete();

		void play(int soundId, int volume);

		void saveAsTemplate(Set<String> ids, String name, boolean linked);

		void editTemplate(String file);

		void openFilter(String file);
	}

	private static final int TEXT_WIDTH = 280;
	private static final int CARD_TEXT = TEXT_WIDTH - 26;
	private static final int LABEL_WIDTH = 96;
	private static final int CONTROL_WIDTH = TEXT_WIDTH - LABEL_WIDTH - 10;
	private static final boolean MAC = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac");

	private final Listener listener;
	private final boolean template;
	private final JLabel versionLabel = Theme.label(" ", Theme.MUTED, Font.PLAIN, 12);
	private final JButton usedButton = new FilledButton(" ");
	private final JPanel staleBar = new JPanel(new BorderLayout(12, 0));
	private Map<String, TemplateEntry> templates = Collections.emptyMap();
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
	private final JLabel tipLabel = Theme.label(GraphCanvas.HINT, Theme.FAINT, Font.PLAIN, 12);
	private JComponent sidePane;
	private Graph graph;
	private GraphCanvas canvas;
	private boolean syncing;
	private String summary = " ";
	private Color summaryDot = Theme.GOOD;
	private String message;
	private String hint;

	EditorView(String file, boolean template, SoundNames sounds, EditorWindow.SoundFolderSource folders, EditorWindow.ItemSource items,
		EditorWindow.NpcSource npcs, Listener listener)
	{
		super(new BorderLayout());
		this.listener = listener;
		this.template = template;
		this.sounds = sounds;
		this.folders = folders;
		this.items = items;
		this.npcs = npcs;
		setBackground(Theme.WINDOW);
		palette = new Palette(type -> canvas.add(type, canvas.visibleCentre()));
		add(toolbar(), BorderLayout.NORTH);
		JPanel body = new JPanel(new BorderLayout());
		body.add(palette, BorderLayout.WEST);
		JPanel centre = new JPanel(new BorderLayout());
		staleBar.setBackground(Theme.PANEL);
		staleBar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(8, 16, 8, 16)));
		staleBar.setVisible(false);
		centre.add(staleBar, BorderLayout.NORTH);
		centre.add(canvasLayer(), BorderLayout.CENTER);
		body.add(centre, BorderLayout.CENTER);
		sidePane = side();
		body.add(sidePane, BorderLayout.EAST);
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
		showInstances();
		showSettings(Collections.emptySet());
	}

	boolean previewOn()
	{
		return !template && previewSwitch.isSelected();
	}

	void insert(String templateFile, JsonObject template, boolean linked)
	{
		Point centre = canvas.visibleCentre();
		int width = 0;
		int height = 0;
		JsonElement nodes = template.get("nodes");
		if (nodes != null && nodes.isJsonArray())
		{
			for (JsonElement node : nodes.getAsJsonArray())
			{
				if (node.isJsonObject() && node.getAsJsonObject().has("x") && node.getAsJsonObject().has("y"))
				{
					width = Math.max(width, node.getAsJsonObject().get("x").getAsInt() + GraphCanvas.WIDTH);
					height = Math.max(height, node.getAsJsonObject().get("y").getAsInt() + 80);
				}
			}
		}
		int x = Math.max(0, centre.x - width / 2);
		int y = Math.max(InstanceFrames.TAB_HEIGHT + InstanceFrames.MARGIN, centre.y - height / 2);
		List<String> ids = linked ? graph.insert(templateFile, template, x, y).getNodes() : graph.insertPlain(template, x, y);
		canvas.selectAll(ids);
		canvasChanged();
		canvas.requestFocusInWindow();
	}

	void link(Set<String> ids, String templateFile)
	{
		graph.link(ids, templateFile);
		canvasChanged();
	}

	void templates(Map<String, TemplateEntry> next)
	{
		templates = next;
		if (graph != null)
		{
			showInstances();
			showSettings(canvas.getSelection());
		}
	}

	private void showInstances()
	{
		Map<String, String> labels = new HashMap<>();
		Set<String> stale = new java.util.LinkedHashSet<>();
		for (Instance instance : graph.instances().values())
		{
			TemplateEntry entry = templates.get(instance.getTemplate());
			labels.put(instance.getId(), entry == null ? "Template missing" : entry.getName() + " · v" + instance.getVersion());
			if (entry == null || entry.getVersion() != instance.getVersion())
			{
				stale.add(instance.getId());
			}
		}
		canvas.instances(labels, stale, template ? null : new GraphCanvas.TemplateActions()
		{
			@Override
			public void saveAsTemplate(Set<String> ids)
			{
				askTemplate(ids);
			}

			@Override
			public void decouple(String instance)
			{
				askDecouple(instance);
			}

			@Override
			public boolean deletes(Set<String> ids, Set<String> partial)
			{
				return askPartialDelete(ids, partial);
			}
		});
		showStale(stale);
	}

	private void showStale(Set<String> stale)
	{
		staleBar.removeAll();
		staleBar.setVisible(!stale.isEmpty());
		if (stale.isEmpty())
		{
			staleBar.revalidate();
			return;
		}
		Instance instance = graph.instances().get(stale.iterator().next());
		TemplateEntry entry = templates.get(instance.getTemplate());
		String more = stale.size() > 1 ? " (and " + (stale.size() - 1) + " more)" : "";
		String text = entry == null
			? "The template of an instance is gone, so the instance cannot update" + more + ". Decouple it to keep its nodes as plain nodes."
			: "An instance of '" + entry.getName() + "' uses version " + instance.getVersion() + ". The template is at version "
			+ entry.getVersion() + more + ".";
		JLabel label = Theme.label(text, Theme.WARNING, Font.PLAIN, 12);
		label.setIcon(Icons.warning(Theme.WARNING));
		label.setIconTextGap(8);
		label.setToolTipText(text);
		staleBar.add(label, BorderLayout.CENTER);
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		buttons.setOpaque(false);
		JButton select = Theme.button("Select", Theme.PANEL, Theme.BODY, Theme.FIELD_LINE);
		select.addActionListener(e -> canvas.selectAll(instance.getNodes()));
		buttons.add(select);
		if (entry != null)
		{
			JButton update = Theme.button("Update instance", Theme.ACCENT, Theme.ON_ACCENT, Theme.ACCENT);
			update.setFont(Theme.font(Font.BOLD, 12));
			update.addActionListener(e -> updateInstance(instance.getId(), entry));
			buttons.add(update);
		}
		JButton decouple = Theme.button("Decouple", Theme.PANEL, Theme.BODY, Theme.FIELD_LINE);
		decouple.addActionListener(e -> askDecouple(instance.getId()));
		buttons.add(decouple);
		staleBar.add(buttons, BorderLayout.EAST);
		staleBar.revalidate();
		staleBar.repaint();
	}

	private void updateInstance(String instance, TemplateEntry entry)
	{
		JsonObject json = new JsonParser().parse(entry.getJson()).getAsJsonObject();
		List<DroppedWire> dropped = graph.updateInstance(instance, json);
		canvasChanged();
		message(dropped.isEmpty() ? "The instance uses version " + entry.getVersion() + " now."
			: "The instance uses version " + entry.getVersion() + " now. " + dropped.size()
			+ (dropped.size() == 1 ? " wire outside the instance no longer fits, so it is removed." : " wires outside the instance no longer fit, so they are removed."));
	}

	private void askDecouple(String instance)
	{
		Instance found = graph.instances().get(instance);
		if (found == null)
		{
			return;
		}
		TemplateEntry entry = templates.get(found.getTemplate());
		String name = entry == null ? "its template" : "'" + entry.getName() + "'";
		String[] options = {"Decouple", "Cancel"};
		int answer = JOptionPane.showOptionDialog(this, "Decouple this instance from " + name + "? Its " + found.getNodes().size()
			+ " nodes become plain nodes, and do not change when the template changes. Undo brings the link back.",
			"Decouple instance", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
		if (answer == 0)
		{
			graph.decouple(instance);
			canvasChanged();
		}
	}

	private boolean askPartialDelete(Set<String> ids, Set<String> partial)
	{
		Set<String> whole = new java.util.LinkedHashSet<>(ids);
		for (String instance : partial)
		{
			whole.addAll(graph.instances().get(instance).getNodes());
		}
		String[] options = {"Cancel", "Decouple, then delete", "Delete " + whole.size() + " nodes"};
		int answer = JOptionPane.showOptionDialog(this, "The selection holds part of an instance, and an instance cannot lose a node. "
			+ "Decouple the instance and delete only the selection, or delete the whole instance.",
			"Delete part of an instance", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[0]);
		if (answer == 1)
		{
			partial.forEach(graph::decouple);
			return true;
		}
		if (answer == 2)
		{
			canvas.selectAll(whole);
			return true;
		}
		return false;
	}

	private void askTemplate(Set<String> ids)
	{
		boolean linkable = true;
		for (GraphNode node : graph.nodes())
		{
			if (ids.contains(node.getId()) && node.getInstance() != null)
			{
				linkable = false;
			}
		}
		List<String> taken = new ArrayList<>();
		templates.values().forEach(entry -> taken.add(entry.getName()));
		JViewport viewport = scroll.getViewport();
		TemplatePopover.show(viewport, Math.max(16, viewport.getWidth() / 2 - 165), 40, ids.size(), NodeWires.group(graph, ids).getInside(),
			linkable, taken, (name, linked) -> listener.saveAsTemplate(ids, name, linked));
	}

	void templateInfo(int version, List<FilterUse> uses)
	{
		int filters = uses.size();
		versionLabel.setText("Version " + version);
		usedButton.setText(filters == 0 ? "Used in no filter" : "Used in " + filters + (filters == 1 ? " filter" : " filters"));
		usedButton.setIcon(filters == 0 ? null : Icons.chevron(Theme.MUTED, true));
		usedButton.setCursor(Cursor.getPredefinedCursor(filters == 0 ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
		usedButton.setToolTipText(filters == 0 ? null : "Open a filter that uses this template");
		usedButton.setComponentPopupMenu(filters == 0 ? null : filterMenu(uses));
	}

	private JPopupMenu filterMenu(List<FilterUse> uses)
	{
		JPopupMenu menu = new JPopupMenu();
		JLabel heading = Theme.overline("Open a filter", Theme.MUTED);
		heading.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
		menu.add(heading);
		for (FilterUse use : uses)
		{
			JMenuItem item = new JMenuItem(use.getName());
			item.setToolTipText("filters/" + use.getFile());
			item.addActionListener(e -> listener.openFilter(use.getFile()));
			menu.add(item);
		}
		return menu;
	}

	private JButton usedButton()
	{
		usedButton.setBackground(Theme.PANEL);
		usedButton.setForeground(Theme.MUTED);
		usedButton.setFont(Theme.font(Font.PLAIN, 12));
		usedButton.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
		usedButton.setHorizontalTextPosition(SwingConstants.LEADING);
		usedButton.setIconTextGap(4);
		usedButton.addActionListener(e ->
		{
			JPopupMenu menu = usedButton.getComponentPopupMenu();
			if (menu != null)
			{
				menu.show(usedButton, 0, usedButton.getHeight());
			}
		});
		return usedButton;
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
		showInstances();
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
		tipLabel.setText(hint != null ? GraphCanvas.WIRE_HINT : GraphCanvas.HINT);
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
		if (template)
		{
			bar.add(versionLabel);
			bar.add(Box.createHorizontalStrut(16));
			bar.add(usedButton());
		}
		else
		{
			flowAndScope(bar);
		}
		bar.add(Box.createHorizontalGlue());

		JButton delete = Theme.button(template ? "Delete template" : "Delete filter", Theme.PANEL, Theme.DANGER, Theme.DANGER_BORDER);
		delete.setIcon(Icons.bin(Theme.DANGER));
		delete.setIconTextGap(6);
		delete.setToolTipText(template ? "Delete this template file. Each instance becomes plain nodes." : "Delete this filter file and its saved state");
		delete.addActionListener(e -> listener.delete());
		bar.add(delete);
		bar.add(Box.createHorizontalStrut(8));

		JButton json = Theme.button("Edit as JSON", Theme.PANEL, Theme.BODY, Theme.FIELD_LINE);
		json.setIcon(Icons.code(Theme.BODY));
		json.setIconTextGap(6);
		json.addActionListener(e -> listener.editAsJson());
		bar.add(json);
		bar.add(Box.createHorizontalStrut(12));
		JButton save = Theme.button(template ? "Save template" : "Save", Theme.ACCENT, Theme.ON_ACCENT, Theme.ACCENT);
		save.setFont(Theme.font(Font.BOLD, 13));
		save.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
		save.addActionListener(e -> listener.save());
		bar.add(save);
		return bar;
	}

	private void flowAndScope(JPanel bar)
	{
		bar.add(Theme.label("Flow", Theme.MUTED, Font.PLAIN, 12));
		bar.add(Box.createHorizontalStrut(8));
		JPanel flow = new JPanel(new GridLayout(1, 2, 2, 0));
		flow.setBackground(Theme.FIELD);
		flow.setBorder(Theme.box(Theme.FIELD_LINE, 2, 2, 2, 2));
		ButtonGroup group = new ButtonGroup();
		for (JToggleButton button : new JToggleButton[]{pass, stop})
		{
			button.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
			button.setFont(Theme.font(Font.BOLD, 12));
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
		fixed(flow, flow.getPreferredSize().width, 32);
		bar.add(flow);
		bar.add(Box.createHorizontalStrut(20));

		bar.add(Theme.label("State resets", Theme.MUTED, Font.PLAIN, 12));
		bar.add(Box.createHorizontalStrut(8));
		scope.setBackground(Theme.FIELD);
		scope.setForeground(Theme.TEXT);
		scope.setMaximumSize(new Dimension(190, 32));
		scope.putClientProperty("FlatLaf.style", "padding: 3,6,1,6");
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
		if (!template)
		{
			side.add(Theme.left(previewPanel()));
		}

		JPanel top = new JPanel(new BorderLayout());
		top.setBackground(Theme.PANEL);
		top.add(side, BorderLayout.NORTH);
		JScrollPane pane = new JScrollPane(top, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		pane.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.DIVIDER));
		pane.getViewport().setBackground(Theme.PANEL);
		pane.getVerticalScrollBar().setUnitIncrement(16);
		pane.setPreferredSize(new Dimension(320 + pane.getVerticalScrollBar().getPreferredSize().width, 400));
		return pane;
	}

	private JPanel previewPanel()
	{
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
		header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		preview.add(Theme.left(header));
		preview.add(Box.createVerticalStrut(10));
		preview.add(Theme.left(previewText));
		preview.add(Box.createVerticalStrut(6));
		preview.add(Theme.left(previewLines));
		preview.add(Box.createVerticalStrut(10));
		preview.add(Theme.left(Theme.wrapped("Counters and variables use a copy here. The preview never changes the real state.", Theme.FAINT, Font.PLAIN, 12, TEXT_WIDTH)));
		return preview;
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
		Map<String, GraphNode> byId = new LinkedHashMap<>();
		graph.nodes().forEach(node -> byId.put(node.getId(), node));
		if (ids.size() > 1)
		{
			groupSettings(ids, byId);
		}
		else if (ids.size() == 1 && byId.containsKey(ids.iterator().next()))
		{
			nodeSettings(byId.get(ids.iterator().next()), byId);
		}
		boolean shown = settings.getComponentCount() > 0;
		if (sidePane.isVisible() != shown)
		{
			sidePane.setVisible(shown);
			revalidate();
		}
		settings.revalidate();
		settings.repaint();
	}

	private void nodeSettings(GraphNode node, Map<String, GraphNode> byId)
	{
		String type = node.getType();
		boolean idle = GraphCheck.idle(graph).contains(node.getId());
		JComponent tag = idle ? noEffect() : Theme.overline(NodeLabels.heading(type), Theme.MUTED);
		JPanel card = card(Glyphs.category(type, Theme.MUTED, 16), NodeLabels.name(type), tag);
		JPanel body = column();
		body.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
		String summary = NodeHelp.summary(type);
		if (summary != null)
		{
			body.add(Theme.left(Theme.wrapped(summary, Theme.BODY, Font.PLAIN, 12, CARD_TEXT)));
		}
		String more = NodeHelp.more(type);
		if (more != null)
		{
			JLabel moreText = Theme.wrapped(more, Theme.MUTED, Font.PLAIN, 12, CARD_TEXT);
			moreText.setVisible(false);
			JButton toggle = link("More about this node");
			toggle.addActionListener(e ->
			{
				moreText.setVisible(!moreText.isVisible());
				toggle.setText(moreText.isVisible() ? "Less about this node" : "More about this node");
				settings.revalidate();
			});
			body.add(Box.createVerticalStrut(4));
			body.add(Theme.left(toggle));
			body.add(Theme.left(moreText));
		}
		if (body.getComponentCount() > 0)
		{
			card.add(Theme.left(body));
		}
		settings.add(Theme.left(card));
		if (node.getInstance() != null)
		{
			settings.add(Box.createVerticalStrut(12));
			instanceBanner(node.getInstance());
		}
		if (idle)
		{
			settings.add(Box.createVerticalStrut(12));
			JLabel warning = Theme.wrapped(NodeCatalog.outputType(type) == null
				? "The When input is not wired, so this style never applies. Wire a Yes / no output into When."
				: "Nothing uses the output of this node, so it has no effect. Wire the output into another node.",
				Theme.WARNING, Font.PLAIN, 12, TEXT_WIDTH - 20);
			JPanel line = new JPanel(new BorderLayout(6, 0));
			line.setOpaque(false);
			JLabel icon = new JLabel(Icons.warning(Theme.WARNING));
			icon.setVerticalAlignment(JLabel.TOP);
			line.add(icon, BorderLayout.WEST);
			line.add(warning, BorderLayout.CENTER);
			line.setMaximumSize(new Dimension(TEXT_WIDTH, line.getPreferredSize().height));
			settings.add(Theme.left(line));
		}

		NodeWires wires = NodeWires.of(graph, node.getId());
		section("Inputs");
		if (wires.getInputs().isEmpty())
		{
			settings.add(Theme.left(note("None.")));
		}
		for (NodeWires.Input input : wires.getInputs())
		{
			if (input != wires.getInputs().get(0))
			{
				settings.add(Box.createVerticalStrut(4));
			}
			settings.add(Theme.left(portRow(Glyphs.port(input.getType(), input.getSource() != null, Theme.PANEL),
				NodeLabels.port(type, input.getPort()), inputChip(node, input, byId))));
		}

		section("Output");
		String output = wires.getOutputType();
		if (output == null)
		{
			settings.add(Theme.left(note("None. This node changes how the game shows a match.")));
		}
		else
		{
			String label = NodeLabels.output(type);
			String word = NodeLabels.typeName(output);
			boolean wired = !wires.getTargets().isEmpty();
			settings.add(Theme.left(portRow(Glyphs.port(output, wired, Theme.PANEL), label.equals(word) ? label : label + " \u00b7 " + word,
				wired ? null : Theme.label("Not wired", idle ? Theme.WARNING : Theme.MUTED, Font.PLAIN, 12))));
			if (wired)
			{
				JPanel targets = new JPanel(new WrapLayout(TEXT_WIDTH, 6));
				targets.setOpaque(false);
				for (NodeWires.Target target : wires.getTargets())
				{
					GraphNode to = byId.get(target.getNode());
					if (to != null)
					{
						String text = NodeLabels.name(to.getType()) + " \u00b7 " + NodeLabels.port(to.getType(), target.getPort());
						JButton chip = chip(Glyphs.category(to.getType(), Theme.MUTED, 12), text);
						chip.getAccessibleContext().setAccessibleName("Select " + text);
						chip.addActionListener(e -> canvas.show(to.getId()));
						targets.add(chip);
					}
				}
				settings.add(Box.createVerticalStrut(4));
				settings.add(Theme.left(targets));
			}
		}

		if (node.getSettings().size() > 0)
		{
			section("Settings");
			boolean first = true;
			for (Map.Entry<String, JsonElement> setting : node.getSettings().entrySet())
			{
				if (!first)
				{
					settings.add(Box.createVerticalStrut(8));
				}
				first = false;
				settings.add(Theme.left(node.getInstance() != null ? lockedSetting(type, setting.getKey(), setting.getValue())
					: settingField(node.getId(), type, setting.getKey(), setting.getValue())));
			}
		}
		settings.add(Box.createVerticalStrut(16));
		settings.add(Theme.left(dangerButton("Delete node", canvas::deleteSelection)));
	}

	private void instanceBanner(String id)
	{
		Instance instance = graph.instances().get(id);
		if (instance == null)
		{
			return;
		}
		TemplateEntry entry = templates.get(instance.getTemplate());
		JPanel banner = column();
		banner.setOpaque(true);
		banner.setBackground(Theme.NODE);
		banner.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createDashedBorder(Theme.HANDLE, 4, 3),
			BorderFactory.createEmptyBorder(10, 12, 12, 12)));
		JLabel title = Theme.label(entry == null ? "Template missing" : entry.getName(), Theme.TEXT, Font.BOLD, 13);
		title.setIcon(Icons.link(Theme.MUTED));
		title.setIconTextGap(8);
		banner.add(Theme.left(title));
		banner.add(Box.createVerticalStrut(4));
		boolean stale = entry == null || entry.getVersion() != instance.getVersion();
		String version = entry == null ? "Version " + instance.getVersion() + ". The template file is gone."
			: stale ? "Version " + instance.getVersion() + ". The template is at version " + entry.getVersion() + "."
			: "Version " + instance.getVersion() + ", the newest.";
		banner.add(Theme.left(Theme.wrapped(version, stale ? Theme.WARNING : Theme.MUTED, Font.PLAIN, 12, CARD_TEXT)));
		banner.add(Box.createVerticalStrut(6));
		JLabel lock = Theme.wrapped("The settings and the inner wires are locked. You can move the nodes, and wire them to other nodes.",
			Theme.BODY, Font.PLAIN, 12, CARD_TEXT - 20);
		JPanel line = new JPanel(new BorderLayout(6, 0));
		line.setOpaque(false);
		JLabel icon = new JLabel(Icons.lock(Theme.MUTED));
		icon.setVerticalAlignment(JLabel.TOP);
		line.add(icon, BorderLayout.WEST);
		line.add(lock, BorderLayout.CENTER);
		line.setMaximumSize(new Dimension(CARD_TEXT, line.getPreferredSize().height));
		banner.add(Theme.left(line));
		banner.add(Box.createVerticalStrut(10));
		JButton select = link("Select the instance");
		select.addActionListener(e -> canvas.selectAll(instance.getNodes()));
		banner.add(Theme.left(select));
		if (entry != null)
		{
			JButton edit = link("Edit template");
			edit.addActionListener(e -> listener.editTemplate(instance.getTemplate()));
			banner.add(Theme.left(edit));
		}
		if (stale && entry != null)
		{
			JButton update = link("Update instance");
			update.addActionListener(e -> updateInstance(id, entry));
			banner.add(Theme.left(update));
		}
		JButton decouple = link("Decouple instance\u2026");
		decouple.addActionListener(e -> askDecouple(id));
		banner.add(Theme.left(decouple));
		banner.setMaximumSize(new Dimension(TEXT_WIDTH, banner.getPreferredSize().height));
		settings.add(Theme.left(banner));
	}

	private JComponent lockedSetting(String type, String key, JsonElement value)
	{
		String text = value.isJsonPrimitive() ? value.getAsString() : value.toString();
		JLabel shown = Theme.wrapped(text.isEmpty() ? "(empty)" : text, Theme.MUTED, Font.PLAIN, 13, CONTROL_WIDTH);
		shown.setIcon(Icons.lock(Theme.FAINT));
		shown.setIconTextGap(6);
		shown.setToolTipText("Locked. Edit the template to change this setting.");
		return gridRow(NodeLabels.setting(type, key), shown);
	}

	private void groupSettings(Set<String> ids, Map<String, GraphNode> byId)
	{
		String count = ids.size() + " nodes";
		JPanel card = card(null, count, Theme.overline("Selection", Theme.MUTED));
		JPanel body = column();
		body.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
		body.add(Theme.left(Theme.wrapped("Drag one of them to move them all.", Theme.BODY, Font.PLAIN, 12, CARD_TEXT)));
		card.add(Theme.left(body));
		settings.add(Theme.left(card));
		for (Instance instance : graph.instances().values())
		{
			if (ids.containsAll(instance.getNodes()) && instance.getNodes().containsAll(ids))
			{
				settings.add(Box.createVerticalStrut(12));
				instanceBanner(instance.getId());
			}
		}

		section("Nodes");
		for (GraphNode node : byId.values())
		{
			if (ids.contains(node.getId()))
			{
				JButton row = new FilledButton("");
				row.setBackground(Theme.PANEL);
				row.setLayout(new BorderLayout(8, 0));
				row.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
				JLabel name = Theme.label(NodeLabels.name(node.getType()), Theme.BODY, Font.PLAIN, 13);
				name.setIcon(Glyphs.category(node.getType(), Theme.MUTED, 14));
				name.setIconTextGap(8);
				row.add(name, BorderLayout.WEST);
				row.add(Theme.overline(NodeLabels.heading(node.getType()), Theme.MUTED), BorderLayout.EAST);
				row.getAccessibleContext().setAccessibleName("Select " + NodeLabels.name(node.getType()));
				row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
				row.addActionListener(e -> canvas.show(node.getId()));
				settings.add(Theme.left(row));
			}
		}

		section("Wires");
		NodeWires.Group group = NodeWires.group(graph, ids);
		settings.add(Theme.left(gridRow("Inside the selection", Theme.label(String.valueOf(group.getInside()), Theme.TEXT, Font.PLAIN, 13))));
		settings.add(Box.createVerticalStrut(4));
		settings.add(Theme.left(gridRow("With other nodes", Theme.label(String.valueOf(group.getOutside()), Theme.TEXT, Font.PLAIN, 13))));
		settings.add(Box.createVerticalStrut(8));
		settings.add(Theme.left(note("Duplicate copies only the wires inside the selection.")));

		settings.add(Box.createVerticalStrut(16));
		JButton duplicate = actionButton("Duplicate " + count, Theme.BODY, Theme.FIELD_LINE, MAC ? "\u2318 D" : "Ctrl D");
		duplicate.addActionListener(e -> canvas.duplicateSelection());
		settings.add(Theme.left(duplicate));
		if (!template)
		{
			settings.add(Box.createVerticalStrut(8));
			JButton save = actionButton("Save as template\u2026", Theme.BODY, Theme.FIELD_LINE, null);
			save.addActionListener(e -> askTemplate(ids));
			settings.add(Theme.left(save));
		}
		settings.add(Box.createVerticalStrut(8));
		JButton disconnect = actionButton("Disconnect all", Theme.BODY, Theme.FIELD_LINE, null);
		disconnect.setEnabled(group.getInside() + group.getOutside() > 0);
		disconnect.addActionListener(e -> canvas.disconnectSelection());
		settings.add(Theme.left(disconnect));
		settings.add(Box.createVerticalStrut(8));
		settings.add(Theme.left(dangerButton("Delete " + count, canvas::deleteSelection)));
	}

	private JButton inputChip(GraphNode node, NodeWires.Input input, Map<String, GraphNode> byId)
	{
		GraphNode source = input.getSource() == null ? null : byId.get(input.getSource());
		String port = NodeLabels.port(node.getType(), input.getPort());
		JButton chip = chip(source == null ? null : Glyphs.category(source.getType(), Theme.MUTED, 12),
			source == null ? "Connect\u2026" : NodeLabels.name(source.getType()));
		chip.getAccessibleContext().setAccessibleName(source == null ? "Connect " + port
			: port + " from " + NodeLabels.name(source.getType()) + ". Change the wire");
		chip.addActionListener(e -> connectMenu(node, input.getPort(), port, source, byId).show(chip, 0, chip.getHeight()));
		return chip;
	}

	private JPopupMenu connectMenu(GraphNode node, String port, String portName, GraphNode source, Map<String, GraphNode> byId)
	{
		JPopupMenu menu = new JPopupMenu();
		JLabel heading = Theme.overline("Connect " + portName, Theme.MUTED);
		heading.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
		menu.add(heading);
		if (source != null)
		{
			JMenuItem go = new JMenuItem("Select " + NodeLabels.name(source.getType()));
			go.addActionListener(e -> canvas.show(source.getId()));
			menu.add(go);
			menu.addSeparator();
		}
		List<String> sources = graph.sources(node.getId(), port);
		sources.remove(source == null ? null : source.getId());
		Map<String, Integer> names = new HashMap<>();
		sources.forEach(id -> names.merge(byId.get(id).getType(), 1, Integer::sum));
		for (String id : sources)
		{
			GraphNode from = byId.get(id);
			String text = NodeLabels.name(from.getType()) + " \u00b7 " + NodeLabels.output(from.getType())
				+ (names.get(from.getType()) > 1 ? " (" + id + ")" : "");
			JMenuItem item = new JMenuItem(text, Glyphs.category(from.getType(), Theme.MUTED, 12));
			item.addChangeListener(e ->
			{
				if (item.isArmed())
				{
					canvas.previewWire(id, node.getId(), port);
				}
			});
			item.addActionListener(e -> canvas.connect(id, node.getId(), port));
			menu.add(item);
		}
		if (sources.isEmpty())
		{
			JMenuItem none = new JMenuItem(source == null ? "No output fits this input" : "No other output fits this input");
			none.setEnabled(false);
			menu.add(none);
		}
		if (source != null && graph.innerWireInto(node.getId(), port))
		{
			menu.addSeparator();
			JMenuItem locked = new JMenuItem("This wire is inside an instance, so it is locked");
			locked.setEnabled(false);
			menu.add(locked);
		}
		else if (source != null)
		{
			menu.addSeparator();
			JMenuItem cut = new JMenuItem("Disconnect");
			cut.addActionListener(e -> canvas.disconnect(node.getId(), port));
			menu.add(cut);
		}
		menu.addPopupMenuListener(new PopupMenuListener()
		{
			@Override
			public void popupMenuWillBecomeVisible(PopupMenuEvent e)
			{
			}

			@Override
			public void popupMenuWillBecomeInvisible(PopupMenuEvent e)
			{
				canvas.previewWire(null, null, null);
			}

			@Override
			public void popupMenuCanceled(PopupMenuEvent e)
			{
				canvas.previewWire(null, null, null);
			}
		});
		return menu;
	}

	private JPanel card(Icon glyph, String title, JComponent tag)
	{
		JPanel card = column();
		card.setOpaque(true);
		card.setBackground(Theme.NODE);
		card.setBorder(BorderFactory.createLineBorder(Theme.LINE));
		JPanel header = new JPanel(new BorderLayout(8, 0));
		header.setBackground(Theme.NODE_HEADER);
		header.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
		JLabel name = Theme.label(title, Theme.TEXT, Font.BOLD, 15);
		name.setIcon(glyph);
		name.setIconTextGap(8);
		header.add(name, BorderLayout.CENTER);
		header.add(tag, BorderLayout.EAST);
		header.setMaximumSize(new Dimension(Integer.MAX_VALUE, header.getPreferredSize().height));
		card.add(Theme.left(header));
		card.setMaximumSize(new Dimension(TEXT_WIDTH, Integer.MAX_VALUE));
		return card;
	}

	private static JLabel noEffect()
	{
		JLabel label = Theme.label("No effect", Theme.WARNING, Font.BOLD, 11);
		label.setIcon(Icons.warning(Theme.WARNING));
		label.setIconTextGap(4);
		return label;
	}

	private void section(String title)
	{
		settings.add(Box.createVerticalStrut(20));
		settings.add(Theme.left(Theme.overline(title, Theme.MUTED)));
		settings.add(Box.createVerticalStrut(6));
	}

	private static JLabel note(String text)
	{
		return Theme.wrapped(text, Theme.MUTED, Font.PLAIN, 12, TEXT_WIDTH);
	}

	private static JComponent portRow(Icon port, String label, JComponent right)
	{
		JPanel row = new JPanel(new BorderLayout(8, 0));
		row.setOpaque(false);
		JLabel name = Theme.label(label, Theme.BODY, Font.PLAIN, 13);
		name.setIcon(port);
		name.setIconTextGap(8);
		row.add(name, BorderLayout.WEST);
		if (right != null)
		{
			JPanel centred = new JPanel(new GridBagLayout());
			centred.setOpaque(false);
			centred.add(right);
			row.add(centred, BorderLayout.EAST);
		}
		Dimension size = new Dimension(TEXT_WIDTH, 30);
		row.setPreferredSize(size);
		row.setMaximumSize(size);
		return row;
	}

	private static JButton chip(Icon glyph, String text)
	{
		JButton chip = Theme.button(text, Theme.FIELD, Theme.BODY, Theme.FIELD_LINE);
		chip.setFont(Theme.font(Font.PLAIN, 12));
		chip.setBorder(Theme.box(Theme.FIELD_LINE, 2, 8, 2, 8));
		chip.setIcon(glyph);
		chip.setIconTextGap(6);
		return chip;
	}

	private static JButton link(String text)
	{
		JButton link = new FilledButton(text);
		link.setBackground(Theme.NODE);
		link.setForeground(Theme.ACCENT);
		link.setFont(Theme.font(Font.PLAIN, 12));
		link.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
		return link;
	}

	private static JComponent gridRow(String label, JComponent control)
	{
		JPanel row = new JPanel(new BorderLayout(10, 0));
		row.setOpaque(false);
		JLabel name = Theme.wrapped(label, Theme.MUTED, Font.PLAIN, 12, LABEL_WIDTH);
		JPanel left = new JPanel(new BorderLayout());
		left.setOpaque(false);
		left.add(name, BorderLayout.CENTER);
		row.add(left, BorderLayout.WEST);
		row.add(control, BorderLayout.CENTER);
		int height = Math.max(30, Math.max(name.getPreferredSize().height, control.getPreferredSize().height));
		row.setPreferredSize(new Dimension(TEXT_WIDTH, height));
		row.setMaximumSize(new Dimension(TEXT_WIDTH, height));
		return row;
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
		SettingRange range = NodeCatalog.range(type, key);
		if (range != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber())
		{
			return gridRow(NodeLabels.setting(type, key), rangeField(id, type, key, value, range));
		}
		List<String> choices = NodeCatalog.choices(type, key);
		if (!choices.isEmpty())
		{
			return gridRow(NodeLabels.setting(type, key), choiceField(id, type, key, value, choices));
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
		String text = value.isJsonPrimitive() ? value.getAsString() : value.toString();
		Color colour = GraphCanvas.colour(text);
		if (colour != null)
		{
			ColourField picker = new ColourField(NodeLabels.setting(type, key), colour, hex -> applySetting(id, key, value, hex));
			picker.setPreferredSize(new Dimension(CONTROL_WIDTH, 32));
			picker.setMaximumSize(new Dimension(CONTROL_WIDTH, 32));
			return gridRow(NodeLabels.setting(type, key), picker);
		}
		JTextField input = Theme.field(text, true);
		input.getAccessibleContext().setAccessibleName(NodeLabels.setting(type, key));
		input.setPreferredSize(new Dimension(CONTROL_WIDTH, 32));
		JComponent field = gridRow(NodeLabels.setting(type, key), input);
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
		return box;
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

	private JComponent rangeField(String id, String type, String key, JsonElement value, SettingRange range)
	{
		String unit = key.toLowerCase(Locale.ROOT).contains("opacity") || "volume".equals(key) ? "%" : "width".equals(key) ? " px" : "";
		int current = Math.max(range.getMin(), Math.min(range.getMax(), value.getAsInt()));
		JSlider slider = new JSlider(range.getMin(), range.getMax(), current);
		slider.setOpaque(false);
		slider.setForeground(Theme.BODY);
		slider.getAccessibleContext().setAccessibleName(NodeLabels.setting(type, key));
		JLabel shown = Theme.label(current + unit, Theme.BODY, Font.PLAIN, 13);
		shown.setPreferredSize(new Dimension(44, 20));
		shown.setHorizontalAlignment(JLabel.RIGHT);
		slider.addChangeListener(e ->
		{
			shown.setText(slider.getValue() + unit);
			if (!slider.getValueIsAdjusting())
			{
				applySetting(id, key, value, String.valueOf(slider.getValue()));
			}
		});
		JPanel line = new JPanel(new BorderLayout(8, 0));
		line.setOpaque(false);
		line.add(slider, BorderLayout.CENTER);
		line.add(shown, BorderLayout.EAST);
		line.setPreferredSize(new Dimension(CONTROL_WIDTH, 30));
		return line;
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

	private JButton dangerButton(String text, Runnable action)
	{
		JButton button = actionButton(text, Theme.DANGER, Theme.DANGER_BORDER, "Delete");
		button.addActionListener(e -> action.run());
		return button;
	}

	private static JButton actionButton(String text, Color colour, Color line, String key)
	{
		JButton button = new FilledButton("");
		button.setBackground(Theme.PANEL);
		button.setLayout(new BorderLayout(8, 0));
		JLabel left = Theme.label(text, colour, Font.PLAIN, 13);
		if (Theme.DANGER.equals(colour))
		{
			left.setIcon(Icons.bin(Theme.DANGER));
			left.setIconTextGap(8);
		}
		button.add(left, BorderLayout.WEST);
		if (key != null)
		{
			button.add(Theme.keyCap(key), BorderLayout.EAST);
		}
		button.getAccessibleContext().setAccessibleName(text);
		button.setBorder(Theme.box(line, 7, 12, 7, 12));
		button.setPreferredSize(new Dimension(TEXT_WIDTH, 36));
		button.setMaximumSize(new Dimension(TEXT_WIDTH, 36));
		button.addPropertyChangeListener("enabled", e -> left.setForeground(button.isEnabled() ? colour : Theme.FAINT));
		return button;
	}

	private JPanel statusBar(String file)
	{
		JPanel bar = new JPanel(new BorderLayout(16, 0));
		bar.setBackground(Theme.BAR);
		bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(8, 16, 8, 16)));
		statusLabel.setIconTextGap(8);
		bar.add(statusLabel, BorderLayout.CENTER);
		JLabel where = Theme.label((template ? "templates/" : "filters/") + file, Theme.MUTED, Font.PLAIN, 11);
		where.setFont(Theme.mono(11));
		JPanel right = new JPanel();
		right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
		right.setOpaque(false);
		right.add(tipLabel);
		right.add(Box.createHorizontalStrut(16));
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
