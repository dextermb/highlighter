package com.dextermb.highlighter;

import com.dextermb.highlighter.editor.EditorWindow;
import com.dextermb.highlighter.filter.Charges;
import com.dextermb.highlighter.filter.Display;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterGroup;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.FilterState;
import com.dextermb.highlighter.filter.FilterStates;
import com.dextermb.highlighter.filter.ItemLookup;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.NpcValues;
import com.dextermb.highlighter.item.ItemNames;
import com.dextermb.highlighter.npc.NpcName;
import com.dextermb.highlighter.npc.NpcNames;
import com.dextermb.highlighter.tracker.InventoryStyles;
import com.dextermb.highlighter.filter.Ownership;
import com.dextermb.highlighter.filter.Place;
import com.dextermb.highlighter.filter.SavedStates;
import com.dextermb.highlighter.filter.StateCodec;
import com.dextermb.highlighter.filter.StateScope;
import com.dextermb.highlighter.library.FileNames;
import com.dextermb.highlighter.library.FilterLibrary;
import com.dextermb.highlighter.library.FilterUse;
import com.dextermb.highlighter.library.GroupRow;
import com.dextermb.highlighter.library.LibraryGroup;
import com.dextermb.highlighter.library.NewFilter;
import com.dextermb.highlighter.library.LibraryEntry;
import com.dextermb.highlighter.library.Published;
import com.dextermb.highlighter.library.PublishPlan;
import com.dextermb.highlighter.library.SaveResult;
import com.dextermb.highlighter.library.StateFiles;
import com.dextermb.highlighter.library.TemplateEntry;
import com.dextermb.highlighter.library.TemplateLibrary;
import com.dextermb.highlighter.library.TemplatePublish;
import com.dextermb.highlighter.library.WearFiles;
import com.dextermb.highlighter.sound.SoundFolder;
import com.dextermb.highlighter.sound.SoundFolders;
import com.dextermb.highlighter.sound.SoundNames;
import com.dextermb.highlighter.tracker.Alerts;
import com.dextermb.highlighter.tracker.Despawn;
import com.dextermb.highlighter.tracker.NpcTracker;
import com.dextermb.highlighter.tracker.StackTracker;
import com.dextermb.highlighter.tracker.TrackedStack;
import com.dextermb.highlighter.tracker.SavedWear;
import com.dextermb.highlighter.tracker.WearState;
import com.dextermb.highlighter.filter.BarrowsCheck;
import com.dextermb.highlighter.filter.BarrowsPiece;
import com.dextermb.highlighter.filter.ChargeMessage;
import com.dextermb.highlighter.filter.ChargedItem;
import com.dextermb.highlighter.filter.CombatClock;
import com.dextermb.highlighter.filter.TeleportUse;
import com.dextermb.highlighter.filter.Wear;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.inject.Provides;
import java.awt.Color;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.GameState;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.Menu;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.Point;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.GraphicChanged;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.events.ItemQuantityChanged;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.PostMenuSort;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.events.WorldViewUnloaded;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.Notifier;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.http.api.item.ItemPrice;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.slayer.SlayerPlugin;
import net.runelite.client.plugins.slayer.SlayerPluginService;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;
import net.runelite.client.callback.Hooks;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Renderable;
import net.runelite.api.WorldView;
import net.runelite.client.util.Filepath;
import net.runelite.client.util.GameEventManager;
import net.runelite.client.util.Text;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDependency(SlayerPlugin.class)
@PluginDescriptor(
	name = "Highlighter",
	internalName = "highlighter"
)
public class HighlighterPlugin extends Plugin
{
	private static final long POLL_SECONDS = 1;
	private static final long SAVE_SECONDS = 60;
	private static final int NPC_NAMES_EACH_FRAME = 1000;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private GameEventManager gameEventManager;

	@Inject
	private HighlighterConfig config;

	@Inject
	private EventBus eventBus;

	@Inject
	private WearLog wearLog;

	@Inject
	private ItemManager itemManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ConfigManager configManager;

	@Inject
	private Notifier notifier;

	@Inject
	private Gson gson;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private Hooks hooks;

	@Inject
	private ModelOutlineRenderer modelOutlineRenderer;

	@Inject
	private SlayerPluginService slayer;

	private ScheduledExecutorService executor;
	private ScheduledFuture<?> poll;
	private ScheduledFuture<?> save;
	private FilterLibrary library;
	private TemplateLibrary templateLibrary;
	private TemplatePublish templatePublish;
	private List<TemplateEntry> templateEntries = Collections.emptyList();
	private Map<String, List<FilterUse>> templateUsage = Collections.emptyMap();
	private final Map<String, EditorWindow> templateTabs = new HashMap<>();
	private StateFiles stateFiles;
	private WearFiles wearFiles;
	private WearState wear;
	private CombatClock combat;
	private TeleportUse teleports;
	private WorldPoint lastPlace;
	private boolean dialogOpened;
	private int[] worn = new int[0];
	private String checkTarget;
	private int checkTick;
	private boolean wearChanged;
	private StackTracker<TileItem, Tile> tracker;
	private NpcTracker<NPC> npcs;
	private NpcOverlay npcOverlay;
	private final Hooks.RenderableDrawListener hideNpcs = this::shouldDraw;
	private FilterStates states;
	private List<FilterGroup> groups = Collections.emptyList();
	private Beams beams;
	private HighlighterOverlay overlay;
	private InventoryStyles inventoryStyles;
	private OutlineCache outlines;
	private InventoryOverlay inventoryOverlay;
	private HighlighterPanel panel;
	private NavigationButton navigationButton;
	private Filepath directory;
	private FilepathStore store;
	private final Map<String, EditorWindow> editors = new java.util.HashMap<>();
	private SoundNames soundNames;
	private ItemNames itemNames;
	private NpcNames npcNames;
	private boolean npcNamesAsked;
	private final List<Runnable> npcNamesWaiting = new ArrayList<>();
	private PluginItemLookup lookup;
	private volatile SoundFolders soundFolders;
	private final List<ColouredEntry> colouredEntries = new ArrayList<>();
	private MenuEntry hoveredEntry;

	@Provides
	HighlighterConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(HighlighterConfig.class);
	}

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Highlighter started!");
		eventBus.register(wearLog);

		states = new FilterStates();
		wear = new WearState();
		combat = new CombatClock();
		teleports = new TeleportUse();
		lastPlace = null;
		dialogOpened = false;
		lookup = new PluginItemLookup(client, itemManager);
		tracker = new StackTracker<>(new FilterEngine(lookup, config.groundItemOwnership()));
		tracker.setAlerts(new Alerts()
		{
			@Override
			public void sound(int soundId, int volume)
			{
				client.playSoundEffect(soundId, volume);
			}

			@Override
			public void notify(String message)
			{
				notifier.notify(message);
			}
		});
		npcs = new NpcTracker<>(new FilterEngine(lookup));
		npcOverlay = new NpcOverlay(client, modelOutlineRenderer, () -> npcs);
		overlayManager.add(npcOverlay);
		hooks.registerRenderableDrawListener(hideNpcs);
		beams = new Beams(client);
		overlay = new HighlighterOverlay(client, itemManager, () -> tracker);
		overlayManager.add(overlay);
		inventoryStyles = new InventoryStyles(new FilterEngine(lookup), this::inventoryValues);
		outlines = new OutlineCache((id, quantity, colour) ->
			client.createItemSprite(id, quantity, 1, 0, 0, false, Constants.CLIENT_DEFAULT_ZOOM).toBufferedOutline(colour));
		inventoryOverlay = new InventoryOverlay(itemManager, inventoryStyles, outlines);
		overlayManager.add(inventoryOverlay);
		panel = new HighlighterPanel(new Actions());
		navigationButton = NavigationButton.builder()
			.tooltip("Highlighter")
			.icon(ImageUtil.loadImageResource(getClass(), "panel.png"))
			.priority(7)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navigationButton);

		executor = Executors.newSingleThreadScheduledExecutor();
		ScheduledExecutorService runner = executor;
		runner.execute(() ->
		{
			try
			{
				directory = getPluginDirectory();
				store = new FilepathStore(directory);
				library = new FilterLibrary(store, new FilterLoader(gson), gson);
				templateLibrary = new TemplateLibrary(store, gson);
				templatePublish = new TemplatePublish(store, library, templateLibrary, new FilterLoader(gson), gson);
				stateFiles = new StateFiles(store, new StateCodec(gson));
				wearFiles = new WearFiles(store, gson);
			}
			catch (IOException e)
			{
				log.warn("Highlighter cannot open its plugin data directory", e);
				return;
			}
			poll = runner.scheduleWithFixedDelay(this::poll, 0, POLL_SECONDS, TimeUnit.SECONDS);
			save = runner.scheduleWithFixedDelay(() -> clientThread.invoke(this::savePersisted), SAVE_SECONDS, SAVE_SECONDS, TimeUnit.SECONDS);
			clientThread.invoke(() ->
			{
				gameEventManager.simulateGameEvents(this);
				gameEventManager.simulateGameEvents(wearLog);
				accountChanged();
			});
		});
	}

	@Override
	protected void shutDown() throws Exception
	{
		eventBus.unregister(wearLog);
		overlayManager.remove(overlay);
		overlayManager.remove(inventoryOverlay);
		overlayManager.remove(npcOverlay);
		hooks.unregisterRenderableDrawListener(hideNpcs);
		clientToolbar.removeNavigation(navigationButton);
		SwingUtilities.invokeLater(() ->
		{
			new ArrayList<>(editors.values()).forEach(EditorWindow::dispose);
			editors.clear();
			templateTabs.clear();
		});
		soundFolders = null;
		if (poll != null)
		{
			poll.cancel(false);
		}
		if (save != null)
		{
			save.cancel(false);
		}
		ScheduledExecutorService runner = executor;
		StateFiles files = stateFiles;
		FilterStates last = states;
		WearFiles lastWearFiles = wearFiles;
		WearState lastWear = wear;
		Beams oldBeams = beams;
		OutlineCache oldOutlines = outlines;
		clientThread.invoke(() ->
		{
			oldBeams.clear();
			oldOutlines.clear();
			SavedStates saved = last.persisted();
			if (saved != null && files != null)
			{
				runner.execute(() -> write(files, saved));
			}
			SavedWear savedWear = lastWear.persisted();
			if (savedWear != null && lastWearFiles != null)
			{
				runner.execute(() -> write(lastWearFiles, savedWear));
			}
			runner.shutdown();
		});
		log.debug("Highlighter stopped!");
	}

	private void poll()
	{
		boolean filters = library.poll();
		boolean templates = templateLibrary.poll();
		if (filters)
		{
			publish();
		}
		if (filters || templates)
		{
			publishTemplates();
		}
	}

	private void publishTemplates()
	{
		List<TemplateEntry> entries = templateLibrary.entries();
		Map<String, List<FilterUse>> usage = templatePublish.usage();
		SwingUtilities.invokeLater(() ->
		{
			templateEntries = entries;
			templateUsage = usage;
			editors.values().forEach(window -> window.templates(entries, usage));
		});
	}

	private Set<String> unsavedFilters()
	{
		Set<String> unsaved = new HashSet<>();
		editors.forEach((file, window) ->
		{
			if (!window.filterClean())
			{
				unsaved.add(file);
			}
		});
		return unsaved;
	}

	private void reloadEditors(Map<String, String> written)
	{
		written.forEach((file, json) ->
		{
			EditorWindow window = editors.get(file);
			if (window != null)
			{
				window.reloadFilter(json);
			}
		});
	}

	private EditorWindow.TemplateSource templateSource()
	{
		return new EditorWindow.TemplateSource()
		{
			@Override
			public void create(String name, JsonObject template, Consumer<String> done)
			{
				executor.execute(() ->
				{
					String created;
					try
					{
						created = templateLibrary.create(name, template);
					}
					catch (IOException e)
					{
						log.warn("Highlighter cannot write the template {}", name, e);
						created = null;
					}
					publishTemplates();
					String file = created;
					SwingUtilities.invokeLater(() -> done.accept(file));
				});
			}

			@Override
			public void plan(String file, Consumer<PublishPlan> done)
			{
				Set<String> unsaved = unsavedFilters();
				executor.execute(() ->
				{
					Map<String, Integer> plan = templatePublish.plan(file);
					Set<String> skipped = new HashSet<>(unsaved);
					skipped.retainAll(plan.keySet());
					SwingUtilities.invokeLater(() -> done.accept(new PublishPlan(plan, skipped)));
				});
			}

			@Override
			public void publish(String file, String json, Consumer<Published> done)
			{
				Set<String> unsaved = unsavedFilters();
				executor.execute(() ->
				{
					Published published;
					try
					{
						published = templatePublish.publish(file, json, unsaved);
					}
					catch (IOException e)
					{
						log.warn("Highlighter cannot write the template {}", file, e);
						published = null;
					}
					HighlighterPlugin.this.publish();
					publishTemplates();
					Published result = published;
					SwingUtilities.invokeLater(() ->
					{
						if (result != null)
						{
							reloadEditors(result.getFilters());
						}
						done.accept(result);
					});
				});
			}

			@Override
			public void rename(String file, String name, Consumer<String> done)
			{
				executor.execute(() ->
				{
					String problem;
					try
					{
						problem = templateLibrary.rename(file, name);
					}
					catch (IOException e)
					{
						problem = "The template file cannot be written: " + e.getMessage();
					}
					publishTemplates();
					String result = problem;
					SwingUtilities.invokeLater(() -> done.accept(result));
				});
			}

			@Override
			public void delete(String file, Consumer<Boolean> done)
			{
				Set<String> unsaved = unsavedFilters();
				executor.execute(() ->
				{
					Map<String, String> written;
					try
					{
						written = templatePublish.delete(file, unsaved);
					}
					catch (IOException e)
					{
						log.warn("Highlighter cannot delete the template {}", file, e);
						written = null;
					}
					HighlighterPlugin.this.publish();
					publishTemplates();
					Map<String, String> result = written;
					SwingUtilities.invokeLater(() ->
					{
						if (result != null)
						{
							reloadEditors(result);
							EditorWindow open = templateTabs.get(file);
							if (open != null)
							{
								open.closeTemplate(file);
							}
						}
						done.accept(result != null);
					});
				});
			}

			@Override
			public void open(String file, EditorWindow from)
			{
				EditorWindow open = templateTabs.get(file);
				EditorWindow target = open != null && open.isDisplayable() ? open : from;
				templateTabs.put(file, target);
				target.showTemplate(file);
			}

			@Override
			public void closed(String file)
			{
				templateTabs.remove(file);
			}

			@Override
			public void openFilter(String file)
			{
				editFilter(file);
			}
		};
	}

	private void publish()
	{
		List<LibraryEntry> entries = library.entries();
		List<GroupRow> rows = new ArrayList<>();
		for (LibraryGroup group : library.groups())
		{
			rows.add(GroupRow.of(group));
		}
		HighlighterPanel shown = panel;
		SwingUtilities.invokeLater(() -> shown.show(rows));
		List<FilterGroup> enabled = library.enabledGroups();
		clientThread.invoke(() ->
		{
			for (LibraryEntry entry : entries)
			{
				if (entry.getFilter() != null)
				{
					states.attach(entry.getFile(), entry.getFilter());
				}
			}
			groups = enabled;
			tracker.groupsChanged(enabled);
			npcs.groupsChanged(enabled);
			inventoryStyles.setGroups(enabled);
			beams.update(tracker.stacks());
		});
	}

	private class Actions implements PanelActions
	{
		@Override
		public void newFilter(String name, String group)
		{
			onLibrary(() ->
			{
				List<String> taken = new ArrayList<>();
				library.entries().forEach(entry -> taken.add(entry.getFile()));
				String file = FileNames.free(name, taken);
				library.save(file, NewFilter.json(gson, name));
				library.moveFilter(file, group, Integer.MAX_VALUE);
			});
		}

		@Override
		public void importFilter()
		{
			List<Filepath> chosen = new Filepath.Chooser()
				.setIsOpen()
				.setAcceptsFiles()
				.setDialogTitle("Import a filter")
				.addExtensionFilter("Filter files", "json")
				.showDialog(panel);
			if (chosen == null || chosen.isEmpty())
			{
				return;
			}
			Filepath source = chosen.get(0);
			onLibrary(() ->
			{
				String json = readAll(source);
				List<String> taken = new ArrayList<>();
				library.entries().forEach(entry -> taken.add(entry.getFile()));
				String name = source.getFileName().replaceAll("(?i)\\.json$", "");
				library.save(FileNames.free(name, taken), json);
			});
		}

		@Override
		public void setEnabled(String file, boolean on)
		{
			onLibrary(() -> library.setEnabled(file, on));
		}

		@Override
		public void moveFilter(String file, String group, int index)
		{
			onLibrary(() -> library.moveFilter(file, group, index));
		}

		@Override
		public void newGroup()
		{
			onLibrary(() ->
			{
				String name = library.newGroup();
				HighlighterPanel shown = panel;
				SwingUtilities.invokeLater(() -> shown.startRename(name));
			});
		}

		@Override
		public void renameGroup(String name, String wanted)
		{
			onLibrary(() -> library.renameGroup(name, wanted));
		}

		@Override
		public void moveGroup(String name, int places)
		{
			onLibrary(() -> library.moveGroup(name, places));
		}

		@Override
		public void deleteGroup(String name)
		{
			onLibrary(() -> library.deleteGroup(name));
		}

		@Override
		public void setCollapsed(String name, boolean collapsed)
		{
			onLibrary(() -> library.setCollapsed(name, collapsed));
		}

		@Override
		public void edit(String file)
		{
			editFilter(file);
		}
	}

	private SoundNames soundNames()
	{
		if (soundNames == null)
		{
			soundNames = SoundNames.load();
		}
		return soundNames;
	}

	private void readSoundFolders(SoundNames names)
	{
		if (soundFolders != null)
		{
			return;
		}
		clientThread.invoke(() ->
		{
			try
			{
				List<Integer> rows = client.getDBTableRows(DBTableID.Synth.ID);
				SoundFolders read = SoundFolders.read(rows, client::getDBTableField, names);
				List<SoundFolder> top = read.top().getFolders();
				int loose = top.isEmpty() ? 0 : top.get(top.size() - 1).getCount();
				log.debug("Read {} rows of the sound folder table: {} sounds in all, {} in no folder", rows.size(), read.top().getCount(), loose);
				if (!read.isEmpty())
				{
					soundFolders = read;
				}
			}
			catch (RuntimeException e)
			{
				log.debug("Could not read the sound folder table", e);
			}
		});
	}

	private EditorWindow.NpcSource npcSource()
	{
		return new EditorWindow.NpcSource()
		{
			@Override
			public NpcNames names()
			{
				if (npcNames == null)
				{
					npcNames = NpcNames.load();
				}
				return npcNames;
			}

			@Override
			public void named(Runnable done)
			{
				if (npcNamesAsked && npcNamesWaiting.isEmpty())
				{
					return;
				}
				npcNamesWaiting.add(done);
				if (!npcNamesAsked)
				{
					npcNamesAsked = true;
					List<Integer> ids = names().ids();
					clientThread.invoke(() -> readNpcNames(ids, 0, new ArrayList<>()));
				}
			}

			@Override
			public void scene(Consumer<List<NpcValues>> done)
			{
				clientThread.invoke(() ->
				{
					List<NpcValues> scene = new ArrayList<>(npcs.currentValues());
					SwingUtilities.invokeLater(() -> done.accept(scene));
				});
			}
		};
	}

	private void readNpcNames(List<Integer> ids, int from, List<NpcName> read)
	{
		int to = Math.min(ids.size(), from + NPC_NAMES_EACH_FRAME);
		for (int id : ids.subList(from, to))
		{
			NPCComposition definition = client.getNpcDefinition(id);
			if (definition != null)
			{
				read.add(new NpcName(id, definition.getName(), definition.getCombatLevel(), null));
			}
		}
		if (to < ids.size())
		{
			clientThread.invokeLater(() -> readNpcNames(ids, to, read));
			return;
		}
		SwingUtilities.invokeLater(() ->
		{
			npcNames = npcNames.named(read);
			List<Runnable> waiting = new ArrayList<>(npcNamesWaiting);
			npcNamesWaiting.clear();
			waiting.forEach(Runnable::run);
		});
	}

	private EditorWindow.ItemSource itemSource()
	{
		return new EditorWindow.ItemSource()
		{
			@Override
			public ItemNames names()
			{
				if (itemNames == null || itemNames.size() == 0)
				{
					Map<Integer, String> names = new HashMap<>();
					for (ItemPrice price : itemManager.search(""))
					{
						names.put(price.getId(), price.getName());
					}
					itemNames = ItemNames.of(names);
				}
				return itemNames;
			}

			@Override
			public void name(int id, Consumer<String> done)
			{
				clientThread.invoke(() ->
				{
					String name = lookup.name(id);
					SwingUtilities.invokeLater(() -> done.accept(name));
				});
			}
		};
	}

	private EditorWindow.SoundFolderSource soundFolderSource()
	{
		return new EditorWindow.SoundFolderSource()
		{
			@Override
			public SoundFolders folders()
			{
				return soundFolders;
			}

			@Override
			public boolean foldersShown()
			{
				return config.soundListFolders();
			}
		};
	}

	private void playFromEditor(int soundId, int volume)
	{
		clientThread.invoke(() -> client.playSoundEffect(soundId, volume));
	}

	private void editFilter(String file)
	{
		EditorWindow open = editors.get(file);
		if (open != null)
		{
			open.showFilter();
			return;
		}
		executor.execute(() ->
		{
			String json;
			try
			{
				json = store.read("filters/" + file);
			}
			catch (IOException e)
			{
				log.warn("Highlighter cannot read the filter {}", file, e);
				return;
			}
			SwingUtilities.invokeLater(() -> openEditor(file, json));
		});
	}

	private void openEditor(String file, String json)
	{
		EditorWindow open = editors.get(file);
		if (open != null)
		{
			open.showFilter();
			return;
		}
		SoundNames names = soundNames();
		readSoundFolders(names);
		EditorWindow window = new EditorWindow(gson, file, json, this::saveFromEditor, this::deleteFilter, templateSource(), (lookupIds, done) -> clientThread.invoke(() ->
		{
			List<ItemValues> values = new ArrayList<>(tracker.currentValues());
			values.addAll(inventoryItems());
			FilterEngine engine = new FilterEngine(ItemLookup.snapshot(lookup, lookupIds), config.groundItemOwnership());
			SwingUtilities.invokeLater(() -> done.accept(values, engine));
		}), names, soundFolderSource(), itemSource(), npcSource(), this::playFromEditor, () ->
		{
			editors.remove(file);
			panel.showOpen(editors.keySet());
		});
		editors.put(file, window);
		panel.showOpen(editors.keySet());
		window.templates(templateEntries, templateUsage);
		window.setVisible(true);
	}

	private void saveFromEditor(String file, String json, java.util.function.Consumer<SaveResult> done)
	{
		executor.execute(() ->
		{
			SaveResult result = library.trySave(file, json);
			publish();
			publishTemplates();
			SwingUtilities.invokeLater(() -> done.accept(result));
		});
	}

	private void deleteFilter(String file)
	{
		clientThread.invoke(() ->
		{
			states.forget(file);
			onLibrary(() ->
			{
				library.delete(file);
				stateFiles.delete(file);
			});
		});
	}

	private interface LibraryWork
	{
		void run() throws IOException;
	}

	private void onLibrary(LibraryWork work)
	{
		executor.execute(() ->
		{
			if (library == null)
			{
				return;
			}
			try
			{
				work.run();
			}
			catch (IOException e)
			{
				log.warn("Highlighter cannot change the filter library", e);
			}
			publish();
		});
	}

	private static String readAll(Filepath file) throws IOException
	{
		StringBuilder text = new StringBuilder();
		char[] buffer = new char[8192];
		try (Reader reader = file.openReader())
		{
			for (int count = reader.read(buffer); count >= 0; count = reader.read(buffer))
			{
				text.append(buffer, 0, count);
			}
		}
		return text.toString();
	}

	private void savePersisted()
	{
		SavedStates saved = states.persisted();
		StateFiles files = stateFiles;
		if (saved != null && files != null)
		{
			executor.execute(() -> write(files, saved));
		}
		SavedWear savedWear = wear.persisted();
		WearFiles currentWearFiles = wearFiles;
		if (wearChanged && savedWear != null && currentWearFiles != null)
		{
			wearChanged = false;
			executor.execute(() -> write(currentWearFiles, savedWear));
		}
	}

	private static void write(WearFiles files, SavedWear saved)
	{
		try
		{
			files.save(saved);
		}
		catch (IOException e)
		{
			log.warn("Highlighter cannot save the wear and charges of items", e);
		}
	}

	private static void write(StateFiles files, SavedStates saved)
	{
		try
		{
			files.save(saved);
		}
		catch (IOException e)
		{
			log.warn("Highlighter cannot save its state", e);
		}
	}

	private void accountChanged()
	{
		String account = configManager.getRSProfileKey();
		SavedStates old = states.accountChanged(account);
		SavedWear oldWear = wear.accountChanged(account);
		wearChanged = false;
		StateFiles files = stateFiles;
		WearFiles currentWearFiles = wearFiles;
		if (files == null)
		{
			return;
		}
		executor.execute(() ->
		{
			if (old != null)
			{
				write(files, old);
			}
			if (oldWear != null)
			{
				write(currentWearFiles, oldWear);
			}
			if (account == null)
			{
				return;
			}
			try
			{
				SavedWear savedWear = currentWearFiles.load(account);
				clientThread.invoke(() ->
				{
					wear.loaded(account, savedWear.getPoints());
					wear.loadedCharges(account, savedWear.getCharges());
				});
			}
			catch (IOException e)
			{
				log.warn("Highlighter cannot load the wear and charges of items", e);
			}
			try
			{
				Map<String, FilterState> saved = files.load(account);
				clientThread.invoke(() ->
				{
					states.loaded(account, saved);
					tracker.groupsChanged(groups);
					npcs.groupsChanged(groups);
					beams.update(tracker.stacks());
				});
			}
			catch (IOException e)
			{
				log.warn("Highlighter cannot load its state", e);
			}
		});
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		accountChanged();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		GameState state = gameStateChanged.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			npcs.clear();
		}
		if (state == GameState.LOGIN_SCREEN)
		{
			states.clear(StateScope.LOGOUT);
			tracker.groupsChanged(groups);
		}
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		int group = event.getGroupId();
		if (group == InterfaceID.OBJECTBOX || group == InterfaceID.OBJECTBOX_DOUBLE || group == InterfaceID.MESSAGEBOX)
		{
			dialogOpened = true;
		}
		if (group == InterfaceID.BANKMAIN || group == InterfaceID.BANK_DEPOSITBOX || group == InterfaceID.SHARED_BANK)
		{
			states.clear(StateScope.BANK);
			tracker.groupsChanged(groups);
			npcs.groupsChanged(groups);
			beams.update(tracker.stacks());
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (HighlighterConfig.GROUP.equals(event.getGroup()) && HighlighterConfig.GROUND_ITEM_OWNERSHIP.equals(event.getKey()))
		{
			clientThread.invoke(() ->
			{
				tracker.setOwnershipRule(config.groundItemOwnership());
				beams.update(tracker.stacks());
			});
		}
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned event)
	{
		Tile tile = event.getTile();
		TileItem item = event.getItem();
		int tick = client.getTickCount();
		boolean owned = item.getOwnership() != TileItem.OWNERSHIP_NONE;
		tracker.spawned(item, tile.getLocalLocation().getWorldView(), tile, values(item),
			Despawn.tick(item.getDespawnTime(), owned, tick), tick);
		beams.update(tracker.stacks());
	}

	@Subscribe
	public void onItemQuantityChanged(ItemQuantityChanged event)
	{
		tracker.quantityChanged(event.getItem(), event.getNewQuantity());
		beams.update(tracker.stacks());
	}

	@Subscribe
	public void onItemDespawned(ItemDespawned event)
	{
		tracker.despawned(event.getItem());
		beams.update(tracker.stacks());
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		WorldView view = npc.getWorldView();
		npcs.spawned(npc, view == null ? -1 : view.getId(), npcValues(npc));
	}

	@Subscribe
	public void onNpcChanged(NpcChanged event)
	{
		npcs.changed(event.getNpc(), npcValues(event.getNpc()));
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		npcs.despawned(event.getNpc());
	}

	private NpcValues npcValues(NPC npc)
	{
		return NpcRead.values(npc, slayer.getTargets().contains(npc));
	}

	private boolean shouldDraw(Renderable renderable, boolean drawingUI)
	{
		return !(renderable instanceof NPC) || !npcs.isHidden((NPC) renderable);
	}

	@Subscribe
	public void onWorldViewUnloaded(WorldViewUnloaded event)
	{
		tracker.worldViewUnloaded(event.getWorldView().getId());
		npcs.worldViewUnloaded(event.getWorldView().getId());
		beams.update(tracker.stacks());
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		chargesTick();
		if (combat.tick(client.getTickCount()) && config.trackBarrowsWear() && wear.lose(wornPieces()))
		{
			wearChanged = true;
			if (log.isDebugEnabled())
			{
				for (int id : worn)
				{
					Integer counted = wear.charges(id);
					if (counted != null)
					{
						log.debug("Barrows wear {} charges={} tick={}", id, counted, client.getTickCount());
					}
				}
			}
		}
		tracker.tick(client.getTickCount());
		npcs.tick(this::npcValues);
		inventoryStyles.clear();
		beams.update(tracker.stacks());
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		ChargedItem teleport = ChargedItem.teleportedBy(Text.removeTags(event.getMenuTarget()),
			Text.removeTags(event.getMenuOption()));
		if (teleport != null && tracked(teleport))
		{
			teleports.clicked(teleport, client.getTickCount());
			log.debug("Item charges {} teleport clicked tick={}", teleport, client.getTickCount());
		}
		if (config.trackBarrowsWear() && "Check".equals(Text.removeTags(event.getMenuOption())))
		{
			checkTarget = Text.removeTags(event.getMenuTarget());
			checkTick = client.getTickCount();
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		ChatMessageType type = event.getType();
		if (config.trackMessageCharges()
			&& (type == ChatMessageType.GAMEMESSAGE || type == ChatMessageType.SPAM || type == ChatMessageType.MESBOX))
		{
			readCharges(event.getMessage(), "a message");
		}
		if (type != ChatMessageType.GAMEMESSAGE || checkTarget == null
			|| client.getTickCount() - checkTick > 1)
		{
			return;
		}
		BarrowsCheck check = BarrowsCheck.parse(checkTarget, Text.removeTags(event.getMessage()));
		if (check != null)
		{
			wear.checked(check);
			wearChanged = true;
			checkTarget = null;
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (!config.trackMessageCharges() || event.getActor() != client.getLocalPlayer())
		{
			return;
		}
		ChargedItem item = ChargedItem.usedBy(event.getActor().getAnimation());
		if (item != null && carried(item) && tracked(item) && wear.used(item))
		{
			wearChanged = true;
			log.debug("Item charges {} = {} after a use tick={}", item, wear.counted(item.getId()),
				client.getTickCount());
		}
	}

	private void readCharges(String text, String source)
	{
		ChargeMessage read = ChargeMessage.parse(text, item -> tracked(item) && carried(item));
		if (read != null)
		{
			wear.read(read);
			wearChanged = true;
			log.debug("Item charges {} = {} from {} tick={}", read.getItem(), read.getCharges(), source,
				client.getTickCount());
		}
	}

	private void chargesTick()
	{
		if (!config.trackMessageCharges())
		{
			dialogOpened = false;
			lastPlace = null;
			return;
		}
		if (dialogOpened)
		{
			dialogOpened = false;
			for (int component : new int[]{InterfaceID.Objectbox.TEXT, InterfaceID.ObjectboxDouble.TEXT,
				InterfaceID.Messagebox.TEXT})
			{
				Widget widget = client.getWidget(component);
				if (widget != null && !widget.isHidden() && widget.getText() != null)
				{
					readCharges(widget.getText(), "a dialog");
				}
			}
		}
		WorldPoint place = client.getLocalPlayer() == null ? null : client.getLocalPlayer().getWorldLocation();
		ChargedItem used = teleports.moved(lastPlace, place, client.getTickCount());
		lastPlace = place;
		if (used != null && tracked(used) && wear.used(used))
		{
			wearChanged = true;
			log.debug("Item charges {} = {} after a teleport tick={}", used, wear.counted(used.getId()),
				client.getTickCount());
		}
	}

	private boolean tracked(ChargedItem item)
	{
		return item.isTracked(config.trackMessageCharges(), config.trackExperimentalCharges());
	}

	private boolean carried(ChargedItem item)
	{
		for (int id : worn)
		{
			if (ChargedItem.of(id) == item)
			{
				return true;
			}
		}
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory != null)
		{
			for (Item carried : inventory.getItems())
			{
				if (ChargedItem.of(carried.getId()) == item)
				{
					return true;
				}
			}
		}
		return false;
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (config.trackBarrowsWear() && event.getHitsplat().isMine())
		{
			combat.attacked(client.getTickCount());
		}
	}

	@Subscribe
	public void onGraphicChanged(GraphicChanged event)
	{
		if (config.trackBarrowsWear() && event.getActor() == client.getLocalPlayer()
			&& event.getActor().hasSpotAnim(SpotanimID.FAILEDSPELL_IMPACT))
		{
			combat.attacked(client.getTickCount());
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() != InventoryID.WORN)
		{
			return;
		}
		Item[] items = event.getItemContainer().getItems();
		int[] next = new int[items.length];
		for (int slot = 0; slot < items.length; slot++)
		{
			next[slot] = items[slot].getId();
			BarrowsPiece piece = config.trackBarrowsWear() && slot < worn.length ? Wear.degraded(worn[slot], next[slot]) : null;
			if (piece != null)
			{
				wear.degraded(piece);
				wearChanged = true;
			}
		}
		worn = next;
	}

	private List<BarrowsPiece> wornPieces()
	{
		List<BarrowsPiece> pieces = new ArrayList<>();
		for (int id : worn)
		{
			BarrowsPiece piece = BarrowsPiece.of(id);
			if (piece != null && piece.tier(id) > 0)
			{
				pieces.add(piece);
			}
		}
		return pieces;
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		MenuEntry entry = event.getMenuEntry();
		Display display = menuDisplay(entry);
		if (display != null && display.isDeprioritised())
		{
			entry.setDeprioritized(true);
		}
	}

	@Subscribe(priority = -1)
	public void onMenuOpened(MenuOpened event)
	{
		colouredEntries.clear();
		hoveredEntry = null;
		for (MenuEntry entry : client.getMenu().getMenuEntries())
		{
			Display display = menuDisplay(entry);
			if (display != null && display.getMenuTextColour() != null)
			{
				colouredEntries.add(new ColouredEntry(entry, entry.getOption(), entry.getTarget(), display.getMenuTextColour()));
			}
		}
		showMenuColours(true);
	}

	@Subscribe
	public void onBeforeRender(BeforeRender event)
	{
		if (colouredEntries.isEmpty())
		{
			return;
		}
		if (!client.isMenuOpen())
		{
			colouredEntries.clear();
			return;
		}
		showMenuColours(false);
	}

	private void showMenuColours(boolean always)
	{
		Menu menu = client.getMenu();
		MenuEntry[] entries = menu.getMenuEntries();
		Point mouse = client.getMouseCanvasPosition();
		int index = MenuHover.index(menu.getMenuX(), menu.getMenuY(), menu.getMenuWidth(), entries.length,
			mouse.getX(), mouse.getY());
		MenuEntry hovered = index == MenuHover.NONE ? null : entries[index];
		if (!always && hovered == hoveredEntry)
		{
			return;
		}
		hoveredEntry = hovered;
		for (ColouredEntry coloured : colouredEntries)
		{
			MenuEntry entry = coloured.getEntry();
			if (entry == hovered)
			{
				entry.setOption(coloured.getOption());
				entry.setTarget(coloured.getTarget());
			}
			else
			{
				entry.setOption(MenuText.colour(coloured.getOption(), coloured.getColour()));
				entry.setTarget(MenuText.colour(coloured.getTarget(), coloured.getColour()));
			}
		}
	}

	@Subscribe
	public void onPostMenuSort(PostMenuSort event)
	{
		if (client.isMenuOpen())
		{
			return;
		}
		Menu menu = client.getMenu();
		MenuEntry[] entries = menu.getMenuEntries();
		boolean anyItem = false;
		for (MenuEntry entry : entries)
		{
			if (isItemToSort(entry))
			{
				anyItem = true;
				break;
			}
		}
		if (!anyItem)
		{
			return;
		}
		Map<EntryKey, Integer> priorities = new HashMap<>();
		for (TrackedStack<TileItem, Tile> stack : tracker.stacks())
		{
			Integer priority = stack.getDisplay().getMenuPriority();
			if (priority != null)
			{
				Tile tile = stack.getLocation();
				EntryKey key = new EntryKey(stack.getWorldViewId(), stack.getValues().getId(),
					tile.getSceneLocation().getX(), tile.getSceneLocation().getY());
				priorities.merge(key, priority, Math::max);
			}
		}
		if (priorities.isEmpty())
		{
			return;
		}
		MenuEntry[] sorted = MenuOrder.sortItemRuns(entries, this::isItemToSort, entry -> priorities.getOrDefault(
			new EntryKey(entry.getWorldViewId(), entry.getIdentifier(), entry.getParam0(), entry.getParam1()), 0));
		for (int i = 0; i < entries.length; i++)
		{
			if (sorted[i] != entries[i])
			{
				menu.setMenuEntries(sorted);
				return;
			}
		}
	}

	private boolean isItemToSort(MenuEntry entry)
	{
		MenuAction type = entry.getType();
		return !entry.isDeprioritized()
			&& (type == MenuAction.GROUND_ITEM_FIRST_OPTION || type == MenuAction.GROUND_ITEM_SECOND_OPTION
			|| type == MenuAction.GROUND_ITEM_THIRD_OPTION || type == MenuAction.GROUND_ITEM_FOURTH_OPTION
			|| type == MenuAction.GROUND_ITEM_FIFTH_OPTION || type == MenuAction.EXAMINE_ITEM_GROUND
			|| type == MenuAction.WIDGET_TARGET_ON_GROUND_ITEM);
	}

	@Value
	private static class EntryKey
	{
		int worldViewId;
		int itemId;
		int sceneX;
		int sceneY;
	}

	private Display menuDisplay(MenuEntry entry)
	{
		MenuAction type = entry.getType();
		if (type != MenuAction.GROUND_ITEM_FIRST_OPTION && type != MenuAction.GROUND_ITEM_SECOND_OPTION
			&& type != MenuAction.GROUND_ITEM_THIRD_OPTION && type != MenuAction.GROUND_ITEM_FOURTH_OPTION
			&& type != MenuAction.GROUND_ITEM_FIFTH_OPTION)
		{
			return null;
		}
		for (TrackedStack<TileItem, Tile> stack : tracker.stacks())
		{
			Tile tile = stack.getLocation();
			Display display = stack.getDisplay();
			if ((display.isDeprioritised() || display.getMenuTextColour() != null)
				&& stack.getWorldViewId() == entry.getWorldViewId()
				&& stack.getValues().getId() == entry.getIdentifier()
				&& tile.getSceneLocation().getX() == entry.getParam0()
				&& tile.getSceneLocation().getY() == entry.getParam1())
			{
				return display;
			}
		}
		return null;
	}

	@Value
	private static class ColouredEntry
	{
		MenuEntry entry;
		String option;
		String target;
		Color colour;
	}

	private ItemValues values(TileItem item)
	{
		return values(item.getId(), item.getQuantity())
			.ownership(ownership(item.getOwnership()))
			.build();
	}

	private ItemValues inventoryValues(int id, int quantity, Place place)
	{
		return values(id, quantity).place(place).build();
	}

	private ItemValues.ItemValuesBuilder values(int id, int quantity)
	{
		ItemComposition composition = itemManager.getItemComposition(id);
		boolean noted = composition.getNote() != -1;
		int unnotedId = noted ? composition.getLinkedNoteId() : id;
		ItemComposition unnoted = noted ? itemManager.getItemComposition(unnotedId) : composition;
		return ItemValues.builder()
			.id(id)
			.name(unnoted.getName())
			.quantity(quantity)
			.unnotedId(unnotedId)
			.noted(noted)
			.gePrice((int) Math.min(Integer.MAX_VALUE, itemManager.getItemPrice(unnotedId)))
			.haPrice(unnoted.getHaPrice())
			.tradeable(unnoted.isGeTradeable())
			.charges(charges(unnotedId, unnoted.getName()))
			.unlimitedCharges(Charges.unlimited(unnotedId))
			.canHaveCharges(Charges.canHave(unnotedId, unnoted.getName(), config.trackBarrowsWear(), this::tracked))
			.canDegrade(Charges.canDegrade(unnotedId, config.trackBarrowsWear()));
	}

	private Integer charges(int id, String name)
	{
		Integer counted = config.trackBarrowsWear() ? wear.charges(id) : null;
		ChargedItem item = counted == null ? ChargedItem.of(id) : null;
		if (item != null && tracked(item))
		{
			counted = item.getVarbit() != -1 ? Integer.valueOf(client.getVarbitValue(item.getVarbit())) : wear.counted(id);
		}
		return counted != null ? counted : Charges.of(id, name);
	}

	private List<ItemValues> inventoryItems()
	{
		List<ItemValues> items = new ArrayList<>();
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null)
		{
			return items;
		}
		for (Item item : inventory.getItems())
		{
			if (item.getId() != -1 && item.getQuantity() > 0)
			{
				items.add(inventoryValues(item.getId(), item.getQuantity(), Place.INVENTORY));
			}
		}
		return items;
	}

	private static Ownership ownership(int ownership)
	{
		switch (ownership)
		{
			case TileItem.OWNERSHIP_SELF:
				return Ownership.SELF;
			case TileItem.OWNERSHIP_OTHER:
				return Ownership.OTHER;
			case TileItem.OWNERSHIP_GROUP:
				return Ownership.GROUP;
			default:
				return Ownership.NONE;
		}
	}
}
