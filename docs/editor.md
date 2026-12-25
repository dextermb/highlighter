# The sidebar and the editor

This page tells what the user sees, and what each control does. The code
is in `HighlighterPanel` and the package `editor`.

## The sidebar panel

```
┌───────────────────────────────┐
│ Highlighter                   │
│ Filters run from top to bottom│
│ [+ New]  [Import]            │
├───────────────────────────────┤
│ ⠿ ☑ Clues                 [✎] │
│     Stop                      │
│ ⠿ ☑ Runes                 [✎] │  orange: open in the editor
│     Pass · editing            │
│ ⠿ ☐ Junk                  [✎] │
│     Off · stop                │
│ ⠿ ☑ Broken                [✎] │  red border
│     Error                     │
│     Node 'weight': unknown …  │
├───────────────────────────────┤
│ help: the lower filter wins,  │
│ drag the handle               │
│ Watching the filters folder   │
└───────────────────────────────┘
```

| Control | Action |
| --- | --- |
| + New | Asks for a name, then saves an empty filter with a free file name. |
| Import | Opens `Filepath.Chooser`, then copies the chosen file into `filters/` with a free file name. |
| ⠿ (handle) | Drag it up or down. An orange line shows the new place. Release to move the filter, and write `order.json`. |
| ☑ | Turns the filter on or off, and writes `order.json`. |
| ✎ | Opens the filter in the editor. |

- Each row shows the name of the filter, or its file name if it has no
  name. The line under it gives the flow (`Pass` or `Stop`), `Off` for a
  filter that is off, or `Error`.
- A row with an error has a red border, and shows the first error under
  its name. The last good version of that filter still runs.
- A row whose filter is open in the editor has an orange border and the
  word `editing`. `HighlighterPlugin` tells the panel each time an editor
  window opens or closes.
- A drag calls `PanelActions.move(file, places)`.
- With no filters, the panel says "No filters yet. Click New, or put a
  .json file in the filters folder."
- A help box under the rows tells the order rule and the drag.
- `FileNames.free(name, taken)` makes the file name: lower case, each run
  of other characters as `-`, then `-2`, `-3` for a name that is taken.
- The panel is a `PluginPanel` with a `NavigationButton`. `shutDown()`
  removes it.
- The colours come from `ui.Theme`, which uses the RuneLite `ColorScheme`
  where one fits. The small icons come from `ui.Icons`, which draws them,
  so the plugin holds no image files for them.

## The editor window

The editor is a `JFrame`, one window for each file. A second ✎ on the same
file brings its window to the front. `shutDown()` disposes of each window.
The title is "Highlighter — Filter editor — " and the name of the filter.

```
┌ toolbar: Name [ ]  Flow [Pass|Stop]  State resets [ ▾]          Delete filter  Edit as JSON  [Save] ┐
├ palette ──┬ canvas ───────────────────────────────────────┬ settings ──────────────┤
│ Search    │ hint                                          │ node name   TEXT NODE  │
│ ITEM      │   ┌ ● Item name   name ┐   ┌ ● Wildcard  match┐ │ fields, help, warning  │
│ chips     │   │            Text ●──┼──▶● Text      Match ●│ │ [Delete node]          │
│ TEXT …    │   └────────────────────┘   │ *rune*           │ ├ preview ───────────────┤
│           │                            └──────────────────┘ │ switch, one row a stack│
│           │                                   [− 100% +]    │                        │
├───────────┴───────────────────────────────────────────────┴────────────────────────┤
│ ● Graph is valid · 9 nodes · 7 connections · 1 warning    Saved   filters/runes.json │
└────────────────────────────────────────────────────────────────────────────────────┘
```

- The toolbar has the name, the flow as two buttons, the state scope,
  "Delete filter", "Edit as JSON", and Save. "State resets" shows words:
  "At logout", "At the bank", "When RuneLite closes", and "Never (saved)"
  for `logout`, `bank`, `session`, and `persisted`.
- The save state is at the right of the status line, before the file
  name. It says "Unsaved changes" in amber when the graph is not the same
  as the last saved text, "Saved" when it is, and "Saving…" while the
  executor writes the file.
- The palette on the left groups the node types under headings: Item,
  Constant, Compare, Logic, Text, Math, State, and Style and menu. Each type
  shows a name in words, for example "HA value" for `item.haPrice`. The
  search field keeps only the types whose name has the text. A type looks
  the same whether the graph uses it or not, because a graph can hold
  many nodes of one type.
- The canvas in the centre shows the graph on a grid of dots. The panel on
  the right shows the settings of the selected node, and the preview. The
  status line at the bottom counts the nodes, the wires, and the warnings,
  or gives the first load error.

### A node on the canvas

- The header has a dot in the colour of its heading, the name of the
  type, and the `id` of the node on the right. The `id` is orange when the
  node is selected, and the selected node has an orange outline.
- Each input has a row, with its port on the left edge. The output port
  is on the right edge of the first row, with a word for what it gives:
  "Text", "Number", "Match", "Result", or "A > B" for a compare.
- The settings show under the ports: a field for a pattern or a text, a
  swatch for a colour, and a tick box for a yes-or-no setting. To change a
  setting, use the settings panel.
- A filled port has a wire. A hollow port has none.
- A node that has no effect has an amber border and the words "Not
  connected: no effect." That is a node whose output feeds nothing, or a
  style node with no wire into `when`. The status line counts these nodes
  as warnings.

### What the user can do

| To do this | Do this |
| --- | --- |
| Add a node | Drag a type from the palette to the canvas, or double-click a type, or right-click the canvas and choose a type. |
| Move a node | Drag it. |
| Select a group of nodes | Drag a box on the empty canvas. Each node that the box holds all of joins the group. |
| Add more nodes to a group | Hold Shift and drag a box. |
| Add one node to a group, or remove it | Hold Shift and click the node. |
| Move a group | Drag one node of the group. |
| Clear the selection | Click the empty canvas. |
| Connect two nodes | Press on an output port, drag, and release on an input port that lights up. |
| Move or remove a wire | Drag it off its input. Release it on another input, or on the canvas to remove it. |
| Cancel a drag of a wire | Press Esc. |
| Copy a node or a group | Right-click it and choose "Duplicate", or select it and press Ctrl+D or Cmd+D. |
| Remove the wires of a node or a group | Right-click it and choose "Disconnect all". |
| Delete a node or a group | Right-click it and choose "Delete node", or select it and press Delete or Backspace, or click "Delete node" in the settings panel. |
| Undo a delete | Press Ctrl+Z, or Cmd+Z. |
| Cancel a selection box | Press Esc before you release the mouse button. The old selection stays. |
| Zoom | Click - or + at the bottom right of the canvas. The zoom goes from 50% to 200%. |
| Change a setting | Type in its field, then press Enter or leave the field. A tick box and a dropdown change at once. |

- While the user drags a wire, each input that can take it has a ring.
  The wire is dashed. Over an input that fits, a card says "Release to
  connect" and names the two ports. The status line says how to finish or
  cancel.
- The selection box is orange. While the box shows, each node that will
  be selected has the orange outline. A box starts only on the empty
  canvas, so a press on a node or a port does the same as before.
- A click on one node of a group, with no drag, selects that node only.
- A group keeps its shape at the left and top edge of the canvas. The
  node nearest the edge stops at 0, and the other nodes stop with it.
- With two or more nodes selected, the settings panel says, for example,
  "3 nodes selected. Drag one of them to move them all." and shows no
  fields. The right-click menu of a node in the group acts on all of the
  group, and says "Duplicate 3 nodes" and "Delete 3 nodes".
- `Selection` holds the rules of a click, a Shift-click and a box.
  `SelectionBox` finds the nodes in a box. The selection is not saved in
  the file.
- A new node gets the last part of its type as its `id`, for example
  `name` for `item.name`, then `name-2`, `name-3`. A copy gets the next
  free `id` of its type, and the same settings. A copy of a group also
  gets the wires between the nodes of the group, but not the wires from
  other nodes. The copies become the selection.
- A new node gets the default settings of its type from `NodeCatalog`.
  So a new node never gives a load error.
- A setting with a fixed list of values shows a dropdown, not a text
  field. `NodeCatalog.choices(type, key)` gives the list, and
  `NodeLabels.choice` gives the words, for example "Start of label" for
  `start`. Today these settings are `hide` of "Hide label", and `show` and
  `position` of "Despawn countdown". If a file holds a value that is not
  in the list, the dropdown also shows that value, as it is in the file.
- A test loads each choice of each setting, so the list in `NodeCatalog`
  and the parse in `Nodes` cannot disagree.
- `soundId` of "Sound" shows the sound field (see
  [The sound field](#the-sound-field)).
- The port colours give the type: teal for text, blue for number, light
  grey for boolean, and dark grey for `any`, which takes each type. A wire
  has the colour of its output.
- The editor refuses a wire whose type does not fit the input, and a wire
  that makes a cycle. An input takes one wire, so a new wire replaces the
  old one. An output can feed many inputs.
- A delete takes the wires of the node. Undo puts back both. One undo puts
  back all of a group delete. Only a delete can be undone.
- A setting keeps the JSON type of its old value: `true` or `false` for a
  boolean, and a number when the text is a number.

### The sound field

The setting `soundId` of a Sound node shows a search field and a Play
button, not a number field.

```
Sound
┌ ⌕ Coins jingle 1            2114 ┐ [▶]
├ Coin single 1               2112 ▶ ┤   the list scrolls, 8 rows in view
├ Coins jingle 1              2114 ▶ ┤   orange: the active row
├ Coins                       2115 ▶ ┤
└ 13,562 sounds                      ┘
```

- At rest, the field shows the name of the sound and its ID. An ID with
  no name shows "No name".
- When the field gets focus, it selects its text and opens the list. The
  list holds each sound in ID order (`SoundNames.all`). The chosen sound
  is the active row, in the middle of the view, so the sounds near it in
  ID order show above and below it. An ID with no name gets a "No name"
  row at the top, and that row is active.
- To type replaces the text, and the list then holds the matches only,
  500 at most. `SoundNames.search` gives them: for a text, the names that
  start with it, then the names that hold it. For digits, the exact ID,
  then the IDs that start with those digits. Each group is in ID order.
  The first match is active. To delete all the text shows the full list
  again.
- A number from 0 to 65535 with no name gets a "No name" row at the top,
  because a new game sound has a number before the file has its name.
- ↑ and ↓ move the active row. Enter chooses it. Esc closes the list and
  shows the chosen sound again. To leave the field does the same. With the
  list closed, ↓, ↑, or a click in the field opens it again.
- A click on a row chooses it. A click on the ▶ at the right end of a row
  plays that sound, and the list stays open.
- Play plays the chosen sound. The button is orange for 1.4 seconds.
  `HighlighterPlugin` plays it on the client thread with
  `client.playSoundEffect(id, SoundEffectVolume.MEDIUM_HIGH)`, so the
  sound plays also when the game sounds are muted (see
  [decisions.md](./decisions.md#the-sound-field)).
- A choice saves the number in the graph, as a typed number did before.
- The names come from `sounds.tsv` in the plugin jar (see
  [development.md](./development.md#the-sound-names)).

### Edit as JSON

"Edit as JSON" shows the whole file in a text area. OK puts the text into
the editor, if it is a JSON object. A file that is not a JSON object opens
in this view, so the user can fix it.

### Save

Save sends the file to the background executor, which writes it and loads
it with `FilterLibrary.trySave`. That gives a `SaveResult` to the Swing
thread:

| Result | Save state | Status line |
| --- | --- | --- |
| The file is written and loads | "Saved" | The graph summary |
| The file is written, but does not load | "Saved" | "Saved, but the filter does not load:" and the load errors |
| The write fails with an `IOException` | "Unsaved changes" | "Not saved. The file cannot be written:" and the reason |

The file is saved also with load errors, so no work is lost. After a
failed write, the editor keeps the last saved text. So the changes stay
unsaved, and the close warning still protects them.

### Close

The close button of the window checks the save state first:

- If the graph has no unsaved changes, the window closes.
- If it has unsaved changes, a warning asks "This filter has unsaved
  changes. If you close the editor now, you lose them." The buttons are
  "Close without saving" and "Keep editing". "Keep editing" is the
  default. Esc, or the close button of the warning, also keeps the window
  open.

Before the check, the editor applies the text field that has the focus.
So a setting that the user typed, but did not apply with Enter, counts as
an unsaved change.

`EditorClose.closes(clean, ask)` makes the decision, and
`EditorCloseTest` tests it. "Delete filter" and `shutDown()` dispose of
the window without the warning.

### Delete filter

"Delete filter" asks "Delete the filter 'Runes'? You cannot undo this."
Yes closes the window and deletes the filter for good:

```
client thread: FilterStates.forget(file)     the state leaves memory
executor:      FilterLibrary.delete(file)    filters/<file>, its entry in order.json
               StateFiles.delete(file)       state/<each account>/<file>
               publish()                     the sidebar row and the filter go away
```

The state leaves memory first, so the periodic save cannot write the
state file again. The executor runs one task at a time, so a save that
started earlier ends before the delete.

## The preview

The switch next to "Preview" runs the open graph, with the changes
that are not saved, on each stack on the ground now.

```
toggle on, each change, each 2 s ──▶ clientThread.invoke(): StackTracker.currentValues()
                                  ──▶ the Swing thread: Preview.lines(graph JSON, values)
```

- Each row gives one stack, for example `Nature rune x10`, and under it
  the styles that the graph sets, for example
  `text colour #FF00FF, label 'rune!'`. A swatch shows the text colour.
- A graph that does not load gives its errors in place of the lines.
- The preview shows the open graph only, not the other filters.
- The preview loads a new copy of the filter each time, so its state is
  empty: a counter reads 0, and a variable has no value. The preview never
  changes the real state.
