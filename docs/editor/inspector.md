# The inspector

This page tells what the settings panel on the right of the editor window
shows for each selection, and what each control does. The code is in
`EditorView`. For the canvas and the palette, see [window.md](./window.md).

With no node selected, the right sidebar is hidden, with the preview, and
the canvas takes its room. A selection shows it again. The panel then
shows one of two states:

- **One node.** The card, the Inputs, Output and Settings sections, and
  "Delete node".
- **Two or more nodes.** The group card, the Nodes and Wires sections, and
  the buttons for the group.

The preview is below the panel in both states (see
[preview.md](./preview.md)).

```
┌ ▣ GE value          ⚠ No effect ┐   card: glyph, name, heading or badge
│ The Grand Exchange price of …    │   first sentence of the help
│ More about this node             │   the rest, behind a link
└──────────────────────────────────┘
⚠ Nothing uses the output of this node, so it has no effect. …
INPUTS
  None.
OUTPUT
  □ Number                Not wired
SETTINGS
  Item              [Nature rune      ]
  ☐ No value gives 0
[🗑 Delete node                 Delete]
```

## The card

- The card looks like the node on the canvas: the grey glyph, the name of
  the type, and its heading at the right in capitals.
- A node with no effect shows the badge "No effect" in place of the
  heading. Under the card, a warning names the cause and the fix. A node
  whose output feeds nothing says "Wire the output into another node." A
  style node with no wire into `when` says "Wire a Yes / no output into
  When."
- `NodeHelp` holds the help of each type. The card shows its first
  sentence. "More about this node" shows the rest, and "Less about this
  node" hides it. A type with "No value gives 0" adds the sentence "When
  No value gives 0 is ticked, the node gives 0 in place of no value."
- The palette details area shows the same first sentence, so one text
  serves both.

## Inputs and output

- Each input is a row: the shape of its type, filled when it has a wire,
  the name of the port, and a chip at the right. `NodeWires` reads the
  wires of the node from the graph.
- The chip of a wired input names the source node with its glyph. The
  chip of a free input says "Connect…".
- A click or Enter on the chip opens the Connect menu. The menu lists only
  the outputs that fit the input, from `Graph.sources`: an output of the
  same type, or each output for an `any` input, and never a wire that
  makes a cycle or the node itself. Two sources of one type also show
  their `id`.
- While an item of the menu is highlighted, the canvas shows the wire as a
  dashed line. Enter or a click connects it. Esc closes the menu and
  changes nothing.
- For a wired input, the menu starts with "Select" and the name of the
  source, and ends with "Disconnect".
- A node with no inputs says "None."
- The output row shows the shape of its type, the word for what it gives,
  and the type, for example "Match · Yes / no". With no wire, it says "Not
  wired", in amber when the node has no effect.
- Each target of the output is a chip with its glyph, its name and its
  port, for example "And · A". A click selects that node and scrolls the
  canvas to it.
- A style node has no output. Its Output section says "None. This node
  changes how the game shows a match."

## Settings

- Each setting is a row of a label and a control. The label column is
  96px wide, and a long label wraps.
- A tick box takes the whole row.
- The Sound, Item and NPC pickers show the label above a field of the
  whole width (see [sound-field.md](./sound-field.md),
  [item-field.md](./item-field.md), and [npc-field.md](./npc-field.md)).
- A colour setting shows the colour field: a swatch, the hex code, and a
  popover with a colour wheel (see [colour-field.md](./colour-field.md)).
- A setting with a number range shows a slider and its value, with "%" for
  an opacity and the volume, and "px" for a width.
  `NodeCatalog.range(type, key)` gives the range. Today these are the
  opacity of "Text background", the fill opacity of "Ground marker" and of
  the NPC tile, the width of "Border", of the NPC outline and of the NPC
  tile, the feather of the NPC outline, the priority of "Prioritise", and
  the volume of "Sound". A test loads each end of each range, and one
  past each end must give a load error. So the ranges in `NodeCatalog` and
  the parse in `Nodes` cannot disagree.
- A setting with a fixed list of values shows a dropdown, not a text
  field. `NodeCatalog.choices(type, key)` gives the list, and
  `NodeLabels.choice` gives the words, for example "Start of label" for
  `start`. If a file holds a value that is not in the list, the dropdown
  also shows that value, as it is in the file. A test loads each choice of
  each setting.
- Each other setting is a text field. It changes when the user presses
  Enter or leaves the field. A tick box, a dropdown and a slider change at
  once.
- A setting keeps the JSON type of its old value: `true` or `false` for a
  boolean, and a number when the text is a number.
- A new node gets the default settings of its type from `NodeCatalog`. So
  a new node never gives a load error. A node from the file that has no
  value for a setting shows the default value. So a Sound node saved
  before the volume setting shows its volume at 75%. The file gets the
  value only when the user changes it.

## A group

- The card says, for example, "3 nodes", with the tag "Selection", and
  "Drag one of them to move them all."
- The Nodes section lists each selected node, in file order, with its
  glyph, its name and its heading. A click selects that node only.
- The Wires section counts the wires inside the selection and the wires
  with other nodes. Duplicate copies only the wires inside the selection.
- The buttons are "Duplicate 3 nodes", "Disconnect all", and "Delete 3
  nodes". "Disconnect all" is off when the group has no wires.

## Keys and focus

- Each button shows its key as a key cap: "Delete" on the delete buttons,
  and "Ctrl D" or "⌘ D" on Duplicate.
- Each button, chip, link and switch paints a 2px orange ring when it has
  the focus (`Theme.focusRing`). On an orange button, the ring is dark.
- The panel is 320px wide, and the text and the controls are 280px wide.

## A template instance

A linked node, or a selection of one whole instance, shows the card of
its instance, and its settings show as locked text. A group of 2 or more
nodes has "Save as template…". See
[templates.md](../templates.md#the-inspector-of-an-instance).
