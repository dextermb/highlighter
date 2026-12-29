# The editor window

This page tells how the editor window looks, how a node shows on the
canvas, and what the user can do with the graph. The code is in the
package `editor`. The settings panel on the right has its own page,
[inspector.md](./inspector.md).

The editor is a `JFrame`, one window for each file. A second ✎ on the same
file brings its window to the front. `shutDown()` disposes of each window.
The title is "Highlighter — Filter editor — " and the name of the filter.
A tab strip above the toolbar holds the filter tab, the Templates tab,
and one tab for each template that the user edits (see
[templates.md](../templates.md#the-tab-strip)). `GraphPage` holds the
graph and the save state of the filter tab and of each template tab.

```
┌ toolbar: Name [ ]  Flow [Pass|Stop]  State resets [ ▾]          Delete filter  Edit as JSON  [Save] ┐
├ palette ──┬ canvas ───────────────────────────────────────┬ inspector ─────────────┤
│ Search    │ ┌ ▣ Item name        ┐   ┌ T Wildcard match ┐ │ card: glyph, name, tag │
│ hint      │ │            Text ●──┼──▶● Text      Match ◆│ │ INPUTS, OUTPUT,        │
│ ▾ ITEM 17 │ └────────────────────┘   │ Pattern   *rune* │ │ SETTINGS, Delete node  │
│   rows  ● │                          └──────────────────┘ │ ├ preview ─────────────┤
│ details   │                                 [− 100% +]    │ switch, one row a stack│
├───────────┴───────────────────────────────────────────────┴────────────────────────┤
│ ● Graph is valid · 9 nodes   Right-click the canvas…   Saved   filters/runes.json  │
└────────────────────────────────────────────────────────────────────────────────────┘
```

- The toolbar has the name, the flow as two buttons, the state scope,
  "Delete filter", "Edit as JSON", and Save. "State resets" shows words:
  "At logout", "At the bank", "When RuneLite closes", and "Never (saved)"
  for `logout`, `bank`, `session`, and `persisted`.
- Each control in the toolbar is 32 px tall. The two flow buttons fill
  the switch and have the same width. Thus the switch keeps its size when
  the flow changes.
- The RuneLite font draws its letters 2 px above the baseline. Thus a
  text field in that font (`Theme.field`) has 1 px more space above the
  text than below it, and the "State resets" box has the FlatLaf style
  `padding: 3,6,1,6`. This puts the letters in the middle of the box. A
  monospace field keeps equal space, because its font has no such offset.
  `EditorToolbarTest` renders the toolbar and measures these gaps.
- The status line counts the nodes, the wires, and the warnings, or gives
  the first load error. At its right are the canvas hint, the save state,
  and the file name. The hint is "Right-click the canvas to add a node.
  Drag from a port to connect. Tab selects a node." While a wire drag runs, it says how to
  drop the wire. The save state says "Unsaved changes" in amber when the
  graph is not the same as the last saved text, "Saved" when it is, and
  "Saving…" while the executor writes the file.

## One look across the editor

The palette, the nodes, the wires, and the inspector keep to five rules.

1. Colour means a port type, the selection, a warning, or a danger. It has
   no other meaning.
2. Shape means the type of a port. A filled shape has a wire. A hollow
   shape has none.
3. Each category has one grey glyph, in `CategoryGlyph`. The palette, the
   node header, and the inspector use the same glyph.
4. Each drag has a click path and a key path.
5. A section heading is 11px bold capitals with 0.05em of letter spacing
   (`Theme.overline`). The border of each control is `Theme.FIELD_LINE`,
   `#6e6e6e`, which is 3.08:1 on the panel.

| Port type | Shape | Colour |
| --- | --- | --- |
| Text | circle | teal |
| Number | square | blue |
| Yes / no | diamond | light grey |
| Any | ring with a dot | dark grey |

`PortShape` holds the shapes, and `Glyphs` paints the shapes and the
glyphs for the canvas and for the Swing panels.

## The palette

- The palette on the left groups the node types under headings: Place,
  Item, Item lookup, NPC, Constant, Compare, Logic, Text, Math, State,
  Style and menu, Inventory, and NPC style. Each heading has its glyph and
  a count, and a click or Enter folds it. Each group is open in a new
  window. `PaletteFolds` holds the fold state, in memory only.
- Each type is a row with its name in words, for example "HA value" for
  `item.haPrice`, and the shape of its output at the right. A type looks
  the same whether the graph uses it or not, because a graph can hold
  many nodes of one type.
- Each row and each heading takes the focus. Up and Down move between
  them, and Home and End go to the first and the last. Down in the search
  field goes to the first row. Tab leaves the list, and Shift+Tab goes
  back to the search field.
- The details area at the bottom shows the focused type: its glyph, its
  name, its heading, what it gives, the first sentence of its help, and
  "Add to canvas".
- Enter on a row, "Add to canvas", or a double-click adds the node at the
  centre of the view, and selects it. A drag adds it where it drops.
- The search field keeps only the types whose name has the text. The line
  under the field counts them, for example "6 nodes have “value” in the
  name." A search opens each group that has a result.
- With no result, the palette says how to find items by name, and offers
  "Add Wildcard match" and "Clear search".

## A node on the canvas

- The header has the grey glyph of its category and the name of the type.
  A menu node has the glyph of "Style and menu". The selected node has an
  orange outline. The border of a node is `Theme.FIELD_LINE`.
- The canvas and the inspector do not show the `id` of a node. The file
  still holds it, because each wire names its nodes by `id`, and Edit as
  JSON shows it (see [file-actions.md](./file-actions.md)).
- Each input has a row, with its port on the left edge. The output port
  is on the right edge of the first row, with a word for what it gives:
  "Text", "Number", "Match", "Result", or "A > B" for a compare.
- The settings show under the ports: a field for a pattern or a text, a
  label and a value for the other settings, a swatch for a colour, and a
  tick box for a yes-or-no setting. To change a setting, use the
  inspector.
- And and Or show each wired port, and one free port below them, with a
  minimum of the two ports A and B. A wire into the free port adds a new
  free port, and the node gets one row taller. After a disconnect, a
  delete, or "Disconnect all", the wires below the gap move up one port,
  in the same order. So the ports have no gap (see
  [filters/nodes.md](../filters/nodes.md#and-and-or)).
- A node that has no effect has a `#b07a2a` border and the badge "No
  effect" with a warning icon in its header. That is a node whose output
  feeds nothing, or a style node with no wire into `when`. The status line
  counts these nodes as warnings. The node keeps its height, so no wire end
  moves when the node becomes idle. `NodeLayout` holds the size of a node.

## The wires

- A wire has the colour of its output, and is 2px wide.
- With one or more nodes selected, the wires of those nodes are 3px, and
  the other wires go to 35% opacity. `WireStyle` holds this rule.
- The wire under the pointer is 3px, and a round handle with a × shows at
  its middle. A click on the handle disconnects the wire. `WireHit` finds
  the wire under the pointer, within 6px of its curve.
- The inspector also connects and disconnects each input, with no drag
  (see [inspector.md](./inspector.md#inputs-and-output)).

## What the user can do

| To do this | Do this |
| --- | --- |
| Add a node | Select a palette row and press Enter, or double-click it, or drag it to the canvas, or right-click the canvas and choose a type. |
| Select a node with the keyboard | Tab to the canvas, then press Tab. Each Tab selects the next node in file order. Shift+Tab selects the one before. |
| Move a node | Drag it. |
| Select a group of nodes | Drag a box on the empty canvas. Each node that the box holds all of joins the group. |
| Add more nodes to a group | Hold Shift and drag a box. |
| Add one node to a group, or remove it | Hold Shift and click the node. |
| Move a group | Drag one node of the group. |
| Clear the selection | Click the empty canvas. |
| Connect two nodes | Press on an output port, drag, and release on an input port that lights up. Or use the chip of the input in the inspector. |
| Move or remove a wire | Drag it off its input. Release it on another input, or on the canvas to remove it. |
| Remove one wire | Point at the wire and click the × at its middle. Or choose "Disconnect" in the menu of its input in the inspector. |
| Cancel a drag of a wire | Press Esc. |
| Copy a node or a group | Right-click it and choose "Duplicate", or select it and press Ctrl+D or Cmd+D. |
| Remove the wires of a node or a group | Right-click it and choose "Disconnect all". |
| Delete a node or a group | Right-click it and choose "Delete node", or select it and press Delete or Backspace, or click "Delete node" in the inspector. |
| Undo a delete or a disconnect | Press Ctrl+Z, or Cmd+Z. |
| Cancel a selection box | Press Esc before you release the mouse button. The old selection stays. |
| Zoom | Click - or + at the bottom right of the canvas. The zoom goes from 50% to 200%. |
| Pan | Hold Space and drag with the left mouse button. |

- While the user drags a wire, each input that can take it has a ring,
  and each input that cannot take it goes to 30% opacity. The wire is
  dashed. Over an input that fits, a card below the input says "Release
  to connect" and names the two ports.
- The canvas turns off the default focus keys. Tab on the last node, or
  Shift+Tab on the first node, moves the focus out of the canvas, so the
  canvas is no keyboard trap. When the focus comes in with Tab, the canvas
  shows an orange ring, and the next Tab starts again from the first node.
  `NodeNavigation` picks the next node. The canvas scrolls the selected
  node into view.
- From a group, Tab selects the node after the last node of the group, and
  Shift+Tab the node before the first node.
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
- The right-click menu of a node in the group acts on all of the group,
  and says "Duplicate 3 nodes" and "Delete 3 nodes".
- `Selection` holds the rules of a click, a Shift-click and a box.
  `SelectionBox` finds the nodes in a box. The selection is not saved in
  the file.
- A new node gets the last part of its type as its `id`, for example
  `name` for `item.name`, then `name-2`, `name-3`. A copy gets the next
  free `id` of its type, and the same settings. A copy of a group also
  gets the wires between the nodes of the group, but not the wires from
  other nodes. The copies become the selection.
- The editor refuses a wire whose type does not fit the input, and a wire
  that makes a cycle. An input takes one wire, so a new wire replaces the
  old one. An output can feed many inputs.
- A delete takes the wires of the node. Undo puts back both. One undo puts
  back all of a group delete. One undo also puts back a disconnect, a
  "Disconnect all", and a wire that a drag took off its input.
