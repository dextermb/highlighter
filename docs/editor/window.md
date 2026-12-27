# The editor window

This page tells how the editor window looks, how a node shows on the
canvas, and what the user can do with the graph. The code is in the
package `editor`.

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
- The palette on the left groups the node types under headings: Place,
  Item, Item lookup, Constant, Compare, Logic, Text, Math, State, Style
  and menu, and Inventory. Each type shows a name in words, for example
  "HA value" for `item.haPrice`. The search field keeps only the types
  whose name has the text. A type looks
  the same whether the graph uses it or not, because a graph can hold
  many nodes of one type.
- The canvas in the centre shows the graph on a grid of dots. The panel on
  the right shows the settings of the selected node, and the preview. The
  status line at the bottom counts the nodes, the wires, and the warnings,
  or gives the first load error.

## A node on the canvas

- The header has a dot in the colour of its heading, and the name of the
  type. The selected node has an orange outline.
- The canvas and the settings panel do not show the `id` of a node. The
  file still holds it, because each wire names its nodes by `id`, and
  Edit as JSON shows it (see [file-actions.md](./file-actions.md)).
- Each input has a row, with its port on the left edge. The output port
  is on the right edge of the first row, with a word for what it gives:
  "Text", "Number", "Match", "Result", or "A > B" for a compare.
- The settings show under the ports: a field for a pattern or a text, a
  swatch for a colour, and a tick box for a yes-or-no setting. To change a
  setting, use the settings panel.
- A filled port has a wire. A hollow port has none.
- And and Or show each wired port, and one free port below them, with a
  minimum of the two ports A and B. A wire into the free port adds a new
  free port, and the node gets one row taller. After a disconnect, a
  delete, or "Disconnect all", the wires below the gap move up one port,
  in the same order. So the ports have no gap (see
  [filters/nodes.md](../filters/nodes.md#and-and-or)).
- A node that has no effect has an amber border and the words "Not
  connected: no effect." That is a node whose output feeds nothing, or a
  style node with no wire into `when`. The status line counts these nodes
  as warnings.

## What the user can do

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
| Pan | Hold Space and drag with the left mouse button. |
| Change a setting | Type in its field, then press Enter or leave the field. A tick box and a dropdown change at once. |
| Choose a colour | Click the swatch of a colour setting. Then drag on the colour wheel, or move the brightness slider. |

- While the user drags a wire, each input that can take it has a ring.
  The wire is dashed. Over an input that fits, a card says "Release to
  connect" and names the two ports. The status line says how to finish or
  cancel.
- The selection box is orange. While the box shows, each node that will
  be selected has the orange outline. A box starts only on the empty
  canvas, so a press on a node or a port does the same as before.
- The - and + buttons zoom at the centre of the canvas, in steps of 10%.
  A scroll does not zoom. It moves the scroll bars, as in each Swing
  window.
- A pan with Space starts on a node or a port too, and moves no node.
  While Space is down, the pointer is a move cursor.
- The canvas has the room of one more view to the right of and below the
  nodes. So a small graph can pan too. A pan stops at the left and top
  edge, where a node position is 0.
- `PanZoom` holds the calculations of the zoom and the pan. The zoom and
  the view position are not saved in the file. A new graph from "Edit as
  JSON" keeps the zoom.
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
- A node from the file that has no value for a setting shows the default
  value of `NodeCatalog`. So a Sound node saved before the volume
  setting shows its volume at 75%. The file gets the value only when the
  user changes it.
- A setting with a fixed list of values shows a dropdown, not a text
  field. `NodeCatalog.choices(type, key)` gives the list, and
  `NodeLabels.choice` gives the words, for example "Start of label" for
  `start`. Today these settings are `hide` of "Hide label", and `show` and
  `position` of "Despawn countdown". If a file holds a value that is not
  in the list, the dropdown also shows that value, as it is in the file.
- A test loads each choice of each setting, so the list in `NodeCatalog`
  and the parse in `Nodes` cannot disagree.
- `soundId` of "Sound" shows the sound field, and `volume` shows a slider
  (see [sound-field.md](./sound-field.md)).
- A colour setting shows the colour field: a swatch, the hex code, and a
  popover with a colour wheel (see [colour-field.md](./colour-field.md)).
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
