package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.Filter;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.filter.ItemLookup;
import com.dextermb.highlighter.filter.ItemValues;
import com.dextermb.highlighter.filter.NpcValues;
import com.dextermb.highlighter.item.ItemNames;
import com.dextermb.highlighter.library.SaveResult;
import com.dextermb.highlighter.npc.NpcNames;
import com.dextermb.highlighter.sound.SoundFolders;
import com.dextermb.highlighter.sound.SoundNames;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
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
		void current(Set<Integer> lookupIds, BiConsumer<List<ItemValues>, ItemLookup> done);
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

	private static final int PREVIEW_MILLIS = 2000;

	private final Gson gson;
	private final String file;
	private final Saver saver;
	private final Deleter deleter;
	private final StackSource stacks;
	private final NpcSource npcs;
	private final FilterLoader loader;
	private final Timer previewTimer = new Timer(PREVIEW_MILLIS, e -> refreshPreview());
	private final EditorView view;
	private Graph graph;
	private String savedJson;

	public EditorWindow(Gson gson, String file, String json, Saver saver, Deleter deleter, StackSource stacks,
		SoundNames sounds, SoundFolderSource folders, ItemSource items, NpcSource npcs, SoundPlayer play, Runnable closed)
	{
		super("Highlighter");
		this.gson = gson;
		this.file = file;
		this.saver = saver;
		this.deleter = deleter;
		this.stacks = stacks;
		this.npcs = npcs;
		this.loader = new FilterLoader(gson);
		setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter()
		{
			@Override
			public void windowClosing(WindowEvent e)
			{
				applyFocusedField();
				if (EditorClose.closes(clean(), EditorWindow.this::confirmLoss))
				{
					dispose();
				}
			}

			@Override
			public void windowClosed(WindowEvent e)
			{
				previewTimer.stop();
				closed.run();
			}
		});
		view = new EditorView(file, sounds, folders, items, npcs, new EditorView.Listener()
		{
			@Override
			public void changed()
			{
				refresh();
			}

			@Override
			public void setting(String id, String key, JsonElement old, String text)
			{
				graph.setSetting(id, key, value(old, text));
				refresh();
			}

			@Override
			public void editAsJson()
			{
				EditorWindow.this.editAsJson(graph.toJson(gson));
			}

			@Override
			public void save()
			{
				EditorWindow.this.save();
			}

			@Override
			public void deleteFilter()
			{
				EditorWindow.this.deleteFilter();
			}

			@Override
			public void play(int soundId, int volume)
			{
				play.play(soundId, volume);
			}

			@Override
			public void preview(boolean on)
			{
				if (on)
				{
					previewTimer.start();
					refreshPreview();
				}
				else
				{
					previewTimer.stop();
				}
			}
		});
		Container content = getContentPane();
		content.setLayout(new BorderLayout());
		content.add(view, BorderLayout.CENTER);
		setSize(1440, 900);
		setLocationByPlatform(true);

		Graph parsed = Graph.parse(gson, json);
		if (parsed == null)
		{
			use(Graph.parse(gson, com.dextermb.highlighter.library.NewFilter.json(gson, file)));
			savedJson = graph.toJson(gson);
			refresh();
			view.message("This file is not a JSON object. Fix it in \"Edit as JSON\".");
			editAsJson(json);
		}
		else
		{
			use(parsed);
			savedJson = graph.toJson(gson);
			refresh();
		}
	}

	private void use(Graph next)
	{
		graph = next;
		view.use(graph);
		refresh();
	}

	private void refresh()
	{
		String json = graph.toJson(gson);
		setTitle("Highlighter \u2014 Filter editor \u2014 " + (graph.getName().isEmpty() ? file : graph.getName()));
		List<String> errors = loader.load(json).getErrors();
		view.status(GraphCheck.describe(graph, errors), !errors.isEmpty(), !GraphCheck.idle(graph).isEmpty());
		view.saved(json.equals(savedJson));
		refreshPreview();
	}

	private void refreshPreview()
	{
		if (!view.previewOn())
		{
			return;
		}
		String json = graph.toJson(gson);
		Filter filter = loader.load(json).getFilter();
		Set<Integer> lookupIds = filter == null ? Collections.emptySet() : filter.lookupIds();
		stacks.current(lookupIds, (values, lookup) -> npcs.scene(scene ->
		{
			if (view.previewOn())
			{
				view.preview(values.size(), Preview.lines(loader, new FilterEngine(lookup), json, values, scene));
			}
		}));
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

	private boolean clean()
	{
		return graph.toJson(gson).equals(savedJson);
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
		int answer = JOptionPane.showOptionDialog(this, "This filter has unsaved changes. If you close the editor now, you lose them.",
			"Unsaved changes", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
		return answer == 0;
	}

	private void deleteFilter()
	{
		String name = graph.getName().isEmpty() ? file : graph.getName();
		int answer = JOptionPane.showConfirmDialog(this, "Delete the filter '" + name + "'? You cannot undo this.",
			"Delete filter", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (answer != JOptionPane.YES_OPTION)
		{
			return;
		}
		deleter.delete(file);
		dispose();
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
			view.message("That text is not a JSON object, so the editor did not change.");
			return;
		}
		use(edited);
		view.message("The JSON is in the editor. Click Save to write the file.");
	}

	private void save()
	{
		String json = graph.toJson(gson);
		view.saving();
		saver.save(file, json, result ->
		{
			savedJson = result.savedJson(savedJson, json);
			refresh();
			String message = result.message();
			if (message != null)
			{
				view.message(message);
			}
		});
	}
}
