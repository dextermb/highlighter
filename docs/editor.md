# The sidebar and the editor

This page tells what the user sees, and what each control does. The code
is in `HighlighterPanel` and the package `editor`.

## The sidebar panel

```
┌───────────────────────────────┐
│ Highlighter                   │
│ [+ New]  [Import]  [Folder]   │
├───────────────────────────────┤
│ ▲▼ ☑ Clues         stop  [✎]  │
│ ▲▼ ☑ Runes         pass  [✎]  │
│ ▲▼ ☐ Junk          stop  [✎]  │
│ ▲▼ ☑ Broken        error [✎]  │
└───────────────────────────────┘
```

| Control | Action |
| --- | --- |
| + New | Asks for a name, then saves an empty filter with a free file name. |
| Import | Opens `Filepath.Chooser`, then copies the chosen file into `filters/` with a free file name. |
| Folder | Opens `filters/` with `LinkBrowser.open`. |
| ▲ ▼ | Moves the filter one place up or down, and writes `order.json`. |
| ☑ | Turns the filter on or off, and writes `order.json`. |
| ✎ | Opens the filter in the editor. |

- Each row shows the name of the filter, or its file name if it has no
  name, and `pass`, `stop`, or `error`.
- A row with an error shows its title in red. Its tooltip gives the first
  error. The last good version of that filter still runs.
- `FileNames.free(name, taken)` makes the file name: lower case, each run
  of other characters as `-`, then `-2`, `-3` for a name that is taken.
- The panel is a `PluginPanel` with a `NavigationButton`. `shutDown()`
  removes it.

## The editor window

The editor is a `JFrame`, one window for each file. A second ✎ on the same
file brings its window to the front. `shutDown()` disposes of each window.

- The toolbar has the name, the flow, the state scope, "Edit as JSON", and
  Save.
- The palette on the left lists the node types.
- The canvas in the centre shows the graph.
- The panel on the right shows the settings of the selected node, and the
  preview.

| To do this | Do this |
| --- | --- |
| Add a node | Double-click a type in the palette, or right-click the canvas and choose a type. |
| Move a node | Drag it. |
| Connect two nodes | Press on an output port, drag, and release on an input port. |
| Move or remove a wire | Drag it off its input. Release it on another input, or on the canvas to remove it. |
| Cancel a drag of a wire | Press Esc. |
| Delete a node | Right-click it and choose "Delete node", or select it and press Delete, or click "Delete node" in the settings panel. |
| Undo a delete | Press Ctrl+Z, or Cmd+Z. |
| Change a setting | Type in its field, then press Enter or leave the field. |

- A new node gets the last part of its type as its `id`, for example
  `name` for `item.name`, then `name-2`, `name-3`.
- A new node gets the default settings of its type from `NodeCatalog`.
  So a new node never gives a load error.
- The port colours give the type: green for boolean, blue for number,
  orange for text, and grey for `any`, which takes each type.
- The editor refuses a wire whose type does not fit the input, and a wire
  that makes a cycle. An input takes one wire, so a new wire replaces the
  old one. An output can feed many inputs.
- A delete takes the wires of the node. Undo puts back both. Only a delete
  can be undone.
- A setting keeps the JSON type of its old value: `true` or `false` for a
  boolean, and a number when the text is a number.

### Edit as JSON

"Edit as JSON" shows the whole file in a text area. OK puts the text into
the editor, if it is a JSON object. A file that is not a JSON object opens
in this view, so the user can fix it.

### Save

Save sends the file to the background executor, which writes it and loads
it. The status line then says "Saved", or gives the load errors. The file
is saved also with errors, so no work is lost.

## The preview

"Preview the stacks on the ground" runs the open graph, with the changes
that are not saved, on each stack on the ground now.

```
toggle on, each change, each 2 s ──▶ clientThread.invoke(): StackTracker.currentValues()
                                  ──▶ the Swing thread: Preview.run(graph JSON, values)
```

- Each line gives one stack and the styles that the graph sets, for
  example `Nature rune x10: text colour #FF00FF, label 'rune!'`.
- A graph that does not load gives its errors in place of the lines.
- The preview shows the open graph only, not the other filters.
- The preview loads a new copy of the filter each time, so its state is
  empty: a counter reads 0, and a variable has no value. The preview never
  changes the real state.
