package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.NpcValues;
import com.dextermb.highlighter.item.ItemNames;
import com.dextermb.highlighter.library.FilterUse;
import com.dextermb.highlighter.library.GroupNames;
import com.dextermb.highlighter.library.Published;
import com.dextermb.highlighter.library.PublishPlan;
import com.dextermb.highlighter.library.SaveResult;
import com.dextermb.highlighter.library.TemplateEntry;
import com.dextermb.highlighter.npc.NpcNames;
import com.dextermb.highlighter.sound.SoundFolders;
import com.dextermb.highlighter.sound.SoundNames;
import com.dextermb.highlighter.template.Instances;
import com.dextermb.highlighter.ui.FilledButton;
import com.dextermb.highlighter.ui.Icons;
import com.dextermb.highlighter.ui.Theme;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

public class EditorWindow extends JFrame
{
	public interface Saver
	{
		void save(String file, String json, Consumer<SaveResult> done);
	}

	public interface Deleter
	{
		void delete(String file);
	}

	public interface SoundPlayer
	{
		void play(int soundId, int volume);
	}

	public interface SoundFolderSource
	{
		SoundFolders folders();

		boolean foldersShown();
	}

	public interface StackSource
	{
		void current(Set<Integer> lookupIds, BiConsumer<List<ItemValues>, FilterEngine> done);
	}

	public interface ItemSource
	{
		ItemNames names();

		void name(int id, Consumer<String> done);
	}

	public interface NpcSource
	{
		NpcNames names();

		void named(Runnable done);

		void scene(Consumer<List<NpcValues>> done);
	}

	public interface TemplateSource
	{
		void create(String name, JsonObject template, Consumer<String> done);

		void plan(String file, Consumer<PublishPlan> done);

		void publish(String file, String json, Consumer<Published> done);

		void rename(String file, String name, Consumer<String> done);

		void delete(String file, Consumer<Boolean> done);

		void open(String file, EditorWindow from);

		void closed(String file);

		void openFilter(String file);
	}

	private static final KeyStroke NEXT_TAB = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, InputEvent.CTRL_DOWN_MASK);
	private static final KeyStroke PREVIOUS_TAB = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, InputEvent.CTRL_DOWN_MASK);

	private final Gson gson;
	private final String file;
	private final Saver saver;
	private final Deleter deleter;
	private final TemplateSource templates;
	private final StackSource stacks;
	private final SoundNames sounds;
	private final SoundFolderSource folders;
	private final ItemSource items;
	private final NpcSource npcs;
	private final SoundPlayer play;
	private final TabStrip tabs = new TabStrip();
	private final JPanel tabBar = new JPanel();
	private final CardLayout cardLayout = new CardLayout();
	private final JPanel cards = new JPanel(cardLayout);
	private final GraphPage filterPage;
	private final TemplatesView templatesView;
	private final Map<String, GraphPage> templatePages = new LinkedHashMap<>();
	private List<TemplateEntry> entries = Collections.emptyList();
	private Map<String, List<FilterUse>> usage = Collections.emptyMap();

	public EditorWindow(Gson gson, String file, String json, Saver saver, Deleter deleter, TemplateSource templates, StackSource stacks,
		SoundNames sounds, SoundFolderSource folders, ItemSource items, NpcSource npcs, SoundPlayer play, Runnable closed)
	{
		super("Highlighter");
		this.gson = gson;
		this.file = file;
		this.saver = saver;
		this.deleter = deleter;
		this.templates = templates;
		this.stacks = stacks;
		this.sounds = sounds;
		this.folders = folders;
		this.items = items;
		this.npcs = npcs;
		this.play = play;
		setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter()
		{
			@Override
			public void windowClosing(WindowEvent e)
			{
				applyFocusedField();
				if (EditorClose.closes(allClean(), EditorWindow.this::confirmLoss))
				{
					dispose();
				}
			}

			@Override
			public void windowClosed(WindowEvent e)
			{
				filterPage.stop();
				for (String template : new ArrayList<>(templatePages.keySet()))
				{
					templates.closed(template);
				}
				closed.run();
			}
		});
		templatesView = new TemplatesView(gson, file, new TemplatesView.Listener()
		{
			@Override
			public void insert(TemplateEntry entry, boolean linked)
			{
				insertTemplate(entry, linked);
			}

			@Override
			public void edit(TemplateEntry entry)
			{
				templates.open(entry.getFile(), EditorWindow.this);
			}

			@Override
			public void rename(TemplateEntry entry)
			{
				renameTemplate(entry.getFile());
			}

			@Override
			public void delete(TemplateEntry entry)
			{
				deleteTemplate(entry.getFile());
			}

			@Override
			public void openFilter(String filterFile)
			{
				EditorWindow.this.openFilter(filterFile);
			}
		});
		filterPage = page(file, false, json);
		cards.add(filterPage.view(), TabStrip.FILTER);
		cards.add(templatesView, TabStrip.TEMPLATES);
		freeTabKeys(cards);

		tabBar.setLayout(new BoxLayout(tabBar, BoxLayout.X_AXIS));
		tabBar.setBackground(Theme.BAR);
		tabBar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DIVIDER),
			BorderFactory.createEmptyBorder(6, 8, 0, 8)));
		Container content = getContentPane();
		content.setLayout(new BorderLayout());
		content.add(tabBar, BorderLayout.NORTH);
		content.add(cards, BorderLayout.CENTER);
		bindTabKeys();
		setSize(1440, 900);
		setLocationByPlatform(true);
		showTabs();
	}

	private GraphPage page(String pageFile, boolean template, String json)
	{
		return new GraphPage(gson, pageFile, template, json, new GraphPage.Host()
		{
			@Override
			public void changed(GraphPage page)
			{
				if (page == filterPage)
				{
					setTitle("Highlighter \u2014 Filter editor \u2014 " + page.name());
					templatesView.filterName(page.name());
				}
				showTabs();
			}

			@Override
			public void save(GraphPage page, String text, Consumer<SaveResult> done)
			{
				if (page.template())
				{
					saveTemplate(page, text, done);
				}
				else
				{
					saver.save(file, text, done);
				}
			}

			@Override
			public void delete(GraphPage page)
			{
				if (page.template())
				{
					deleteTemplate(page.file());
				}
				else
				{
					deleteFilter();
				}
			}

			@Override
			public void play(int soundId, int volume)
			{
				play.play(soundId, volume);
			}

			@Override
			public void saveAsTemplate(GraphPage page, Set<String> ids, String name, boolean linked)
			{
				EditorWindow.this.saveAsTemplate(ids, name, linked);
			}

			@Override
			public void editTemplate(String templateFile)
			{
				templates.open(templateFile, EditorWindow.this);
			}

			@Override
			public void openFilter(String filterFile)
			{
				EditorWindow.this.openFilter(filterFile);
			}
		}, stacks, sounds, folders, items, npcs);
	}

	public void templates(List<TemplateEntry> next, Map<String, List<FilterUse>> nextUsage)
	{
		entries = next;
		usage = nextUsage;
		templatesView.show(entries, usage);
		Map<String, TemplateEntry> byFile = new LinkedHashMap<>();
		entries.forEach(entry -> byFile.put(entry.getFile(), entry));
		filterPage.view().templates(byFile);
		for (GraphPage page : new ArrayList<>(templatePages.values()))
		{
			TemplateEntry entry = entry(page.file());
			if (entry == null)
			{
				if (page.clean())
				{
					closeTab(page.file());
				}
				else
				{
					page.message("The file of this template is gone. Save template writes it again.");
				}
				continue;
			}
			page.view().templateInfo(entry.getVersion(), uses(entry.getFile()));
			Graph stored = Graph.parse(gson, entry.getJson());
			if (page.clean() && stored != null && !stored.toJson(gson).equals(page.graph().toJson(gson)))
			{
				page.reload(entry.getJson());
			}
		}
		showTabs();
	}

	public boolean filterClean()
	{
		return filterPage.clean();
	}

	public void reloadFilter(String json)
	{
		if (filterPage.clean())
		{
			filterPage.reload(json);
		}
	}

	public void showTemplate(String templateFile)
	{
		if (!templatePages.containsKey(templateFile))
		{
			TemplateEntry entry = entry(templateFile);
			if (entry == null)
			{
				return;
			}
			GraphPage page = page(templateFile, true, entry.getJson());
			page.view().templateInfo(entry.getVersion(), uses(templateFile));
			templatePages.put(templateFile, page);
			cards.add(page.view(), templateFile);
			freeTabKeys(page.view());
		}
		tabs.open(templateFile);
		showTabs();
		toFront();
	}

	public void closeTemplate(String templateFile)
	{
		closeTab(templateFile);
	}

	private TemplateEntry entry(String templateFile)
	{
		for (TemplateEntry entry : entries)
		{
			if (entry.getFile().equals(templateFile))
			{
				return entry;
			}
		}
		return null;
	}

	private List<FilterUse> uses(String templateFile)
	{
		return usage.getOrDefault(templateFile, Collections.emptyList());
	}

	public void showFilter()
	{
		select(TabStrip.FILTER);
		toFront();
	}

	private void openFilter(String filterFile)
	{
		if (filterFile.equals(file))
		{
			showFilter();
			return;
		}
		templates.openFilter(filterFile);
	}

	private void insertTemplate(TemplateEntry entry, boolean linked)
	{
		JsonObject template = gson.fromJson(entry.getJson(), JsonObject.class);
		filterPage.view().insert(entry.getFile(), template, linked);
		select(TabStrip.FILTER);
	}

	private void select(String tab)
	{
		tabs.select(tab);
		showTabs();
	}

	private void showTabs()
	{
		if (filterPage == null)
		{
			return;
		}
		tabBar.removeAll();
		for (String tab : tabs.tabs())
		{
			tabBar.add(tab(tab));
			tabBar.add(Box.createHorizontalStrut(2));
		}
		tabBar.add(Box.createHorizontalGlue());
		tabBar.revalidate();
		tabBar.repaint();
		cardLayout.show(cards, tabs.active());
	}

	private JComponent tab(String tab)
	{
		boolean active = tab.equals(tabs.active());
		GraphPage page = TabStrip.FILTER.equals(tab) ? filterPage : templatePages.get(tab);
		String text = TabStrip.TEMPLATES.equals(tab) ? "Templates" : page == null ? tab : page.name();
		JPanel holder = new JPanel(new BorderLayout());
		holder.setBackground(active ? Theme.PANEL : Theme.BAR);
		holder.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, active ? Theme.ACCENT : Theme.BAR));
		JButton button = new FilledButton(text);
		button.setBackground(active ? Theme.PANEL : Theme.BAR);
		button.setForeground(active ? Theme.TEXT : Theme.MUTED);
		button.setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 13));
		button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, page != null && page.template() ? 4 : 14));
		if (TabStrip.TEMPLATES.equals(tab))
		{
			button.setText("Templates (" + entries.size() + ")");
		}
		else if (page != null && page.template())
		{
			button.setIcon(Icons.link(active ? Theme.TEXT : Theme.MUTED));
			button.setIconTextGap(6);
		}
		if (page != null && !page.clean())
		{
			button.setToolTipText(text + " has unsaved changes");
			button.setText(button.getText() + " \u2022");
		}
		button.getAccessibleContext().setAccessibleName(button.getText() + " tab" + (active ? ", selected" : ""));
		button.addActionListener(e -> select(tab));
		holder.add(button, BorderLayout.CENTER);
		if (page != null && page.template())
		{
			JButton close = new FilledButton("");
			close.setIcon(Icons.close(Theme.MUTED));
			close.setBackground(holder.getBackground());
			close.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 10));
			close.setToolTipText("Close " + text);
			close.getAccessibleContext().setAccessibleName("Close " + text);
			close.addActionListener(e -> askCloseTab(tab));
			holder.add(close, BorderLayout.EAST);
		}
		holder.setMaximumSize(holder.getPreferredSize());
		return holder;
	}

	private void askCloseTab(String tab)
	{
		GraphPage page = templatePages.get(tab);
		if (page == null)
		{
			return;
		}
		if (!page.clean())
		{
			String[] options = {"Close without saving", "Keep editing"};
			int answer = JOptionPane.showOptionDialog(this, "The template '" + page.name() + "' has unsaved changes. If you close the tab now, you lose them.",
				"Unsaved changes", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
			if (answer != 0)
			{
				return;
			}
		}
		closeTab(tab);
	}

	private void closeTab(String tab)
	{
		GraphPage page = templatePages.remove(tab);
		if (page == null)
		{
			return;
		}
		page.stop();
		cards.remove(page.view());
		tabs.close(tab);
		templates.closed(tab);
		showTabs();
	}

	private void bindTabKeys()
	{
		JComponent root = getRootPane();
		root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(NEXT_TAB, "next-tab");
		root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(PREVIOUS_TAB, "previous-tab");
		root.getActionMap().put("next-tab", new AbstractAction()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				tabs.next();
				showTabs();
			}
		});
		root.getActionMap().put("previous-tab", new AbstractAction()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				tabs.previous();
				showTabs();
			}
		});
	}

	private static void freeTabKeys(Component component)
	{
		if (component instanceof JScrollPane)
		{
			JScrollPane scroll = (JScrollPane) component;
			scroll.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(NEXT_TAB, "none");
			scroll.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(PREVIOUS_TAB, "none");
		}
		if (component instanceof Container)
		{
			for (Component child : ((Container) component).getComponents())
			{
				freeTabKeys(child);
			}
		}
	}

	private boolean allClean()
	{
		if (!filterPage.clean())
		{
			return false;
		}
		for (GraphPage page : templatePages.values())
		{
			if (!page.clean())
			{
				return false;
			}
		}
		return true;
	}

	private void applyFocusedField()
	{
		Component focus = getMostRecentFocusOwner();
		if (focus instanceof JTextField)
		{
			((JTextField) focus).postActionEvent();
		}
	}

	private boolean confirmLoss()
	{
		String[] options = {"Close without saving", "Keep editing"};
		int answer = JOptionPane.showOptionDialog(this, "This window has unsaved changes. If you close the editor now, you lose them.",
			"Unsaved changes", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
		return answer == 0;
	}

	private void deleteFilter()
	{
		int answer = JOptionPane.showConfirmDialog(this, "Delete the filter '" + filterPage.name() + "'? You cannot undo this.",
			"Delete filter", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (answer != JOptionPane.YES_OPTION)
		{
			return;
		}
		deleter.delete(file);
		dispose();
	}

	private void saveTemplate(GraphPage page, String json, Consumer<SaveResult> done)
	{
		List<String> taken = new ArrayList<>();
		entries.stream().filter(entry -> !entry.getFile().equals(page.file())).forEach(entry -> taken.add(entry.getName()));
		String problem = GroupNames.problem(page.graph().getName(), taken, "template");
		if (problem != null)
		{
			page.refresh();
			page.message("The template is not saved. " + problem);
			return;
		}
		templates.plan(page.file(), plan ->
		{
			if (!plan.getFilters().isEmpty() && !confirmPublish(page, plan))
			{
				page.refresh();
				page.message("The template is not saved. Your changes are still in the tab.");
				return;
			}
			templates.publish(page.file(), json, published ->
			{
				if (published == null)
				{
					done.accept(SaveResult.failed("the template file cannot be written"));
					return;
				}
				done.accept(SaveResult.written(Collections.emptyList()));
				page.reload(published.getTemplate());
				page.message(TemplateMessages.published(published, plan.getSkipped()));
			});
		});
	}

	private boolean confirmPublish(GraphPage page, PublishPlan plan)
	{
		JPanel body = new JPanel();
		body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
		int instances = plan.getFilters().values().stream().mapToInt(Integer::intValue).sum();
		body.add(Theme.left(new JLabel(TemplateMessages.confirm(page.name(), instances, plan.getFilters().size()))));
		body.add(Box.createVerticalStrut(8));
		for (Map.Entry<String, Integer> filter : plan.getFilters().entrySet())
		{
			boolean skipped = plan.getSkipped().contains(filter.getKey());
			String line = "\u2022 " + filter.getKey() + " (" + filter.getValue() + ")" + (skipped ? " \u2014 open with unsaved changes, not updated" : "");
			body.add(Theme.left(new JLabel(line)));
		}
		body.add(Box.createVerticalStrut(8));
		body.add(Theme.left(new JLabel("A wire outside an instance that no longer fits is removed.")));
		String[] options = {"Save and update", "Cancel"};
		int answer = JOptionPane.showOptionDialog(this, body, "Save template", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
			null, options, options[0]);
		return answer == 0;
	}

	private void renameTemplate(String templateFile)
	{
		TemplateEntry entry = entry(templateFile);
		if (entry == null)
		{
			return;
		}
		Object answer = JOptionPane.showInputDialog(this, "A new name for the template:", "Rename template",
			JOptionPane.PLAIN_MESSAGE, null, null, entry.getName());
		if (answer == null)
		{
			return;
		}
		templates.rename(templateFile, answer.toString(), problem ->
		{
			if (problem != null)
			{
				JOptionPane.showMessageDialog(this, problem, "Rename template", JOptionPane.WARNING_MESSAGE);
			}
		});
	}

	private void deleteTemplate(String templateFile)
	{
		TemplateEntry entry = entry(templateFile);
		String name = entry == null || entry.getName().isEmpty() ? templateFile : entry.getName();
		int filters = uses(templateFile).size();
		int answer = JOptionPane.showConfirmDialog(this, TemplateMessages.delete(name, filters), "Delete template",
			JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (answer != JOptionPane.YES_OPTION)
		{
			return;
		}
		templates.delete(templateFile, deleted ->
		{
			if (deleted)
			{
				closeTab(templateFile);
			}
		});
	}

	private void saveAsTemplate(Set<String> ids, String name, boolean linked)
	{
		JsonObject template = Instances.template(gson.fromJson(filterPage.graph().toJson(gson), JsonObject.class), ids, name);
		templates.create(name, template, created ->
		{
			if (created == null)
			{
				filterPage.message("The template is not saved. The file cannot be written.");
				return;
			}
			if (linked)
			{
				filterPage.view().link(ids, created);
			}
			filterPage.message("The template '" + name + "' is saved. It is in the Templates tab.");
		});
	}
}
