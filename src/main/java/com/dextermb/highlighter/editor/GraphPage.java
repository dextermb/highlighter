package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.Filter;
import com.dextermb.highlighter.filter.FilterEngine;
import com.dextermb.highlighter.filter.FilterLoader;
import com.dextermb.highlighter.library.NewFilter;
import com.dextermb.highlighter.library.SaveResult;
import com.dextermb.highlighter.sound.SoundNames;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.awt.Font;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

final class GraphPage
{
	interface Host
	{
		void changed(GraphPage page);

		void save(GraphPage page, String json, Consumer<SaveResult> done);

		void delete(GraphPage page);

		void play(int soundId, int volume);

		void saveAsTemplate(GraphPage page, Set<String> ids, String name, boolean linked);

		void editTemplate(String file);

		void openFilter(String file);
	}

	private static final int PREVIEW_MILLIS = 2000;

	private final Gson gson;
	private final String file;
	private final boolean template;
	private final Host host;
	private final EditorWindow.StackSource stacks;
	private final EditorWindow.NpcSource npcs;
	private final FilterLoader loader;
	private final Timer previewTimer = new Timer(PREVIEW_MILLIS, e -> refreshPreview());
	private final EditorView view;
	private Graph graph;
	private String savedJson;

	GraphPage(Gson gson, String file, boolean template, String json, Host host, EditorWindow.StackSource stacks,
		SoundNames sounds, EditorWindow.SoundFolderSource folders, EditorWindow.ItemSource items, EditorWindow.NpcSource npcs)
	{
		this.gson = gson;
		this.file = file;
		this.template = template;
		this.host = host;
		this.stacks = stacks;
		this.npcs = npcs;
		this.loader = new FilterLoader(gson);
		view = new EditorView(file, template, sounds, folders, items, npcs, new EditorView.Listener()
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
				GraphPage.this.editAsJson(graph.toJson(gson));
			}

			@Override
			public void save()
			{
				GraphPage.this.save();
			}

			@Override
			public void delete()
			{
				host.delete(GraphPage.this);
			}

			@Override
			public void play(int soundId, int volume)
			{
				host.play(soundId, volume);
			}

			@Override
			public void saveAsTemplate(Set<String> ids, String name, boolean linked)
			{
				host.saveAsTemplate(GraphPage.this, ids, name, linked);
			}

			@Override
			public void editTemplate(String templateFile)
			{
				host.editTemplate(templateFile);
			}

			@Override
			public void openFilter(String filterFile)
			{
				host.openFilter(filterFile);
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
		load(json);
	}

	EditorView view()
	{
		return view;
	}

	String file()
	{
		return file;
	}

	boolean template()
	{
		return template;
	}

	Graph graph()
	{
		return graph;
	}

	String name()
	{
		return graph.getName().isEmpty() ? file : graph.getName();
	}

	boolean clean()
	{
		return graph.toJson(gson).equals(savedJson);
	}

	void stop()
	{
		previewTimer.stop();
	}

	void reload(String json)
	{
		Graph parsed = Graph.parse(gson, json);
		if (parsed != null)
		{
			use(parsed);
			savedJson = graph.toJson(gson);
			refresh();
		}
	}

	void message(String text)
	{
		view.message(text);
	}

	void edited()
	{
		view.use(graph);
		refresh();
	}

	private void load(String json)
	{
		Graph parsed = Graph.parse(gson, json);
		if (parsed == null)
		{
			use(Graph.parse(gson, template ? blankTemplate() : NewFilter.json(gson, file)));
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

	private String blankTemplate()
	{
		JsonObject blank = new JsonObject();
		blank.addProperty("format", 1);
		blank.addProperty("name", file);
		blank.addProperty("version", 1);
		blank.add("nodes", new com.google.gson.JsonArray());
		blank.add("connections", new com.google.gson.JsonArray());
		return gson.toJson(blank);
	}

	private void use(Graph next)
	{
		graph = next;
		view.use(graph);
		refresh();
	}

	void refresh()
	{
		String json = graph.toJson(gson);
		List<String> errors = loader.load(template ? asFilter(json) : json).getErrors();
		view.status(GraphCheck.describe(graph, errors), !errors.isEmpty(), !GraphCheck.idle(graph).isEmpty());
		view.saved(json.equals(savedJson));
		host.changed(this);
		refreshPreview();
	}

	private String asFilter(String json)
	{
		JsonObject copy = gson.fromJson(json, JsonObject.class);
		copy.addProperty("flow", "pass");
		copy.addProperty("stateScope", "logout");
		return gson.toJson(copy);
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

	private void editAsJson(String json)
	{
		JTextArea area = new JTextArea(json, 30, 80);
		area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		int answer = JOptionPane.showConfirmDialog(view, new JScrollPane(area), "Edit as JSON", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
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
		view.message("The JSON is in the editor. Click " + (template ? "Save template" : "Save") + " to write the file.");
	}

	void save()
	{
		String json = graph.toJson(gson);
		view.saving();
		host.save(this, json, result ->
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
