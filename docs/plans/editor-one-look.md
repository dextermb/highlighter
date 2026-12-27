# The editor in one look

**Status:** awaiting go-ahead. Decided: Option B for the settings panel,
and the same look for the palette, the nodes and the wires. The user
answered the seven open questions on 2026-12-27. Nothing is built.

The design canvas holds the two reviews and the boards for each part:
<https://claude.ai/artifact/RR43fjsxZw9gopPKgjmCUe>. The boards are
"Option B: Inspector with wires", "Option B: Palette", "Option B: Nodes"
and "Option B: Wires".

## Why

Two interface reviews on 2026-12-27 found six HIGH findings:

| # | Finding | Where |
| --- | --- | --- |
| H1 | No focus ring on the buttons and the switch | `ui/FilledButton.java:13`, `ui/FilledToggle.java:13`, `ui/Switch.java:17`, `editor/EditorView.java:681` |
| H2 | Control borders at 1.38:1 to 1.53:1, under the 3:1 of WCAG 1.4.11 | `ui/Theme.java:165`, `ui/Switch.java:27`, `editor/Palette.java:149`, `editor/GraphCanvas.java:656` |
| H3 | A keyboard user cannot add a node | `editor/Palette.java:112` |
| H4 | Select, connect and disconnect need the pointer. A screen reader finds nothing on the canvas | `editor/GraphCanvas.java:125`, `:416`, `:470` |
| H5 | Category dots use colours that mean something else: Compare is the warning amber, Place is the "good" green | `editor/GraphCanvas.java:70`, `:156` |
| H6 | Each port is a circle, so only its colour gives the type (MEDIUM in the review, fixed with H5) | `editor/GraphCanvas.java:703` |

## The rules

The boards follow five rules. Each phase below keeps to them.

1. Colour means a port type, the selection, a warning or a danger. It has
   no other meaning.
2. Shape means the type of a port. A filled shape has a wire. A hollow
   shape has none.
3. Each category has one grey glyph. The palette, the node header and the
   inspector use the same glyph.
4. Each drag has a click path and a key path.
5. Lists and sections look like the inspector: 11px headings with 0.05em
   tracking, and borders at 3:1.

## Decisions

These become decisions 166 and up in `docs/decisions/editor.md` when they
ship.

- **D1. Option B for the settings panel.** The user chose it on
  2026-12-27. Rejected: Option A, because it fixes the findings but does
  not show the wires of a node. Rejected: Option C, because its tabs put
  the preview behind a click, and its cost is the largest.
- **D2. A grey glyph replaces the coloured dot of each category.**
  Rejected: a new ramp of 13 category hues. Thirteen hues cannot each
  stay 15° away from the accent, the warning, the danger, the good green
  and the four type colours.
- **D3. One shape for each port type.** Circle for Text, square for
  Number, diamond for Yes / no, and a ring with a dot for Any. Rejected: a
  type word on each input row, because a 180px node has no room for it.
- **D4. The node keeps its size.** `WIDTH` stays 180, `ROW` stays 24, and
  the output stays on the first row. So no saved position moves and no
  wire end moves. The "Not connected" note row goes, and the header shows
  "No effect" with an icon. So an idle node is 20px shorter (`NOTE`).
- **D5. A new token `Theme.FIELD_LINE`, value `#6e6e6e`.** Each field,
  chip, check box, switch track and port menu uses it. Rejected: the reuse
  of `Theme.HANDLE`, which has the same value, because its name gives the
  role of a drag handle.
- **D6. The focus ring is 2px of `Theme.ACCENT`.** `FilledButton`,
  `FilledToggle` and `Switch` paint it when `hasFocus()`, so each control
  that uses them gets it once.
- **D7. The wires of the selection are 3px. The other wires go to 35%
  opacity** while a node is selected. With no selection, each wire is 2px
  and opaque, as today.
- **D8. A setting with a number range shows the volume slider.** That is
  `opacity`, `fillOpacity`, `width`, `feather` and `priority`, with `%` or
  `px` after the value. The range comes from a new
  `NodeCatalog.range(type, key)`. A test loads each end of each range, as
  the test of `NodeCatalog.choices` does today.
- **D9. One help text for the palette and the inspector.** The help moves
  out of `EditorView` into `NodeHelp`. The palette and the top of the
  inspector show `NodeHelp.summary`, which is the first sentence. "More
  about this node" shows the rest.
- **D10. No change to the filter file.** The fold state of the palette,
  the hover and the emphasis of the wires are in memory only.
- **D11. Tab and Shift+Tab move the selection through the nodes, in file
  order.** The user chose this on 2026-12-27. Rejected: arrow keys to the
  nearest node in a direction, because "nearest" changes when a node
  moves, and the user cannot predict it.
  - With no selection, Tab selects the first node.
  - From a group, Tab selects the node after the last node of the group,
    in file order. Shift+Tab selects the node before the first one.
  - Tab on the last node, or Shift+Tab on the first node, moves the focus
    out of the canvas. So the canvas is no keyboard trap (WCAG 2.1.2).
  - The canvas turns off the default focus keys
    (`setFocusTraversalKeysEnabled(false)`) and calls `transferFocus` or
    `transferFocusBackward` at the two ends.
- **D12. No accessible tree for the canvas.** The user chose this on
  2026-12-27. The selected node shows the orange outline, and the canvas
  scrolls so that the node is in view (`scrollRectToVisible`). The
  inspector shows the name, the wires and the settings of that node.
  Rejected: an accessible child for each node, because it is the largest
  change. This leaves part of H4 open: a screen reader still finds nothing
  on the canvas itself. It reads the node in the inspector.
- **D13. One undo puts back a disconnect.** The user agreed on
  2026-12-27. This covers the × handle, "Disconnect" in the port menu and
  "Disconnect all". A delete still undoes as it does today.
- **D14. The menu nodes take the glyph of "Style and menu".** The user
  agreed on 2026-12-27. Today they have the green dot of Place.
- **D15. The palette stays 220px wide.** The user agreed on 2026-12-27.
  The longest row name, "Can have charges", fits.
- **D16. Every palette group is open in a new window.** A search opens
  each group that has a result. The user agreed on 2026-12-27.
- **D17. The canvas hint moves to the status line.** No node can then
  cover it. The user agreed on 2026-12-27.

## Resolved questions

1. **Arrow keys or Tab on the canvas?** Tab and Shift+Tab, in file order
   (D11).
2. **An accessible tree for the canvas?** No. The selected node is
   highlighted, and the inspector carries the rest (D12).
3. **Undo for a disconnect?** Yes (D13).
4. **The glyph of the menu nodes?** The glyph of "Style and menu" (D14).
5. **The width of the palette?** It stays 220px (D15).
6. **The fold state of the palette groups?** All open, and a search
   opens each group with a result (D16).
7. **The canvas hint?** It moves to the status line (D17).

## Data flows

Nothing new is stored. Each new view reads the graph and derives its
values.

```
Graph ──▶ NodeWires.of(graph, id) ──▶ EditorView: Inputs and Output sections
Graph ──▶ Graph.sources(toNode, toPort) ──▶ the Connect menu
         └─ the outputs whose type fits and that make no cycle
the Connect menu ──▶ Graph.connect ──▶ listener.changed()
                                      ├─▶ GraphCanvas repaint
                                      └─▶ EditorView.showSettings
Selection.ids() + hovered wire ──▶ WireStyle.of(wire, ids, hover) ──▶ width, opacity
mouse point ──▶ WireHit.at(wires, point) ──▶ hovered wire, or none
node ids in file order + selection + Tab or Shift+Tab
         ──▶ NodeNavigation.next(ids, selection, forward)
         ──▶ a node id ──▶ Selection.replace ──▶ scrollRectToVisible
         └─▶ none ──▶ transferFocus or transferFocusBackward
NodeLabels.palette(types, search) ──▶ Palette rows
NodeHelp.summary(type) ──▶ the palette details and the inspector header
```

Order that matters: a disconnect from the × handle or the menu goes
through `Graph.disconnect`. That closes the gaps of And and Or, so
`NodeWires` must read the graph after the call, not before.

## Workflows

**Add a node with the keyboard.** Tab to the palette. Arrow keys move
between the rows. The details area shows the focused type. Enter adds the
node at the centre of the view and selects it.

**Connect with no drag.** Select the node. In the inspector, Tab to the
input and press Enter. The menu lists only the outputs that fit. The
canvas shows a dashed wire for the highlighted output. Enter connects.
Esc closes the menu and changes nothing.

**Disconnect one wire.** Move the pointer over the wire. It becomes 3px,
and a × shows at its middle. Click the ×. Or, in the inspector, open the
menu of the wired input and choose "Disconnect".

**Select a node with the keyboard.** Tab to the canvas. The next Tab
selects the first node in file order. It gets the orange outline, the
canvas scrolls to it, and the inspector shows it. Each Tab selects the
next node. Tab on the last node moves the focus on to the next control.

**Act on a group.** With two or more nodes selected, the inspector lists
the nodes and the wire counts. "Duplicate 3 nodes", "Disconnect all" and
"Delete 3 nodes" are buttons. A click on a row selects that node only.

**States to agree on:**

- The palette search with no match names the search text. It offers "Add
  Wildcard match" and "Clear search".
- An idle node shows "No effect" in its header, and its border is
  `#b07a2a`. The inspector shows the warning under its header, and the
  hollow output says "Not wired".
- While a wire drag runs, the inputs that do not fit go to 30% opacity.
  The "Release to connect" card goes below the target, not to its left.

## The build

Each phase is one effort in its own worktree, merged green. A phase starts
only after the one before it merges, because each one changes
`EditorView` or `GraphCanvas`.

### Phase 1: tokens and focus (H1, H2)

- `Theme.FIELD_LINE` and its use in `Theme.field`, `Switch` (the off
  track), the check boxes and the palette chips.
- A focus ring in `FilledButton`, `FilledToggle` and `Switch`.
- The delete button of `EditorView` uses `FilledButton`.
- A token for the literal `0xc98a8a`.

No unit test: this phase is paint only. The user checks it in the client.

### Phase 2: the inspector (D1, D8, D9)

- `NodeHelp`: `summary(type)` and `full(type)`, moved from
  `EditorView.help` and `typeHelp`.
- `NodeWires.of(Graph, String id)`: each input with its port, type and
  source, and each target of the output.
- `NodeCatalog.range(type, key)` and the slider for each range.
- `EditorView`: the header card, the status first, the Inputs, Output and
  Settings sections, the key caps, and the list and buttons for a group.
- `Graph.sources(toNode, toPort)` and the Connect menu of each input.

Seams for the tests: `NodeHelpTest`, `NodeWiresTest`,
`NodeCatalogTest` (each range loads at both ends), and `GraphTest` for
`sources` (no type that does not fit, no cycle, no node itself).

### Phase 3: the nodes (D2, D3, D4)

- `Icons.category(heading, colour)`: 13 stroke glyphs.
- `PortShape.of(type)`: the shape for each type, and its outline for a
  ring.
- `GraphCanvas.drawNode`: the glyph, the shapes, the "No effect" badge,
  and the label and value grid of the settings.
- `headingColour` and `HEADINGS` go.

Seams: `PortShapeTest` (each type has its own shape, and "any" falls back
to the ring with a dot). The node layout moves into `NodeLayout`, so a test
can check that an idle node has the height of the same node with a wire.

### Phase 4: the wires (D7, D13, D17)

- `WireStyle.of(wire, selection, hover)`: width and opacity.
- `WireHit.at(wires, point, tolerance)`: the wire under the pointer.
- The × handle, the dim inputs in a drag, and the card below the target.
- Undo for a disconnect and for "Disconnect all".
- The canvas hint moves to the status line.

Seams: `WireStyleTest`, `WireHitTest`, and `GraphTest` for an undo of a
disconnect.

### Phase 5: the palette (H3, D15, D16)

- Each row is a button. Enter adds the type at the centre of the view.
- The groups fold, with the glyph and a count. All are open in a new
  window. Each row shows the shape of its output.
- The details area, the visible hint, and the empty state.

Seams: `NodeLabels.palette` keeps its test. A new test checks that a search
opens each group that has a result.

### Phase 6: the canvas from the keyboard (H4, D11, D12)

- `NodeNavigation.next(ids, selection, forward)`: the next node id, or
  none at an end.
- Tab and Shift+Tab on `GraphCanvas`, with `transferFocus` and
  `transferFocusBackward` at the ends.
- `scrollRectToVisible` on the bounds of the selected node.

Seams: `NodeNavigationTest`: the first node with no selection, the next
and the previous node, none after the last node and before the first
node, and the node after a group.

## The documents when each phase ships

- `docs/editor/window.md` is 154 lines, and phases 2 to 6 add to it. Split
  it before it passes 250 lines: `window.md` keeps the toolbar, the canvas,
  the nodes and the wires, and a new `docs/editor/inspector.md` takes the
  settings panel. Both go into the index in `docs/editor.md`.
- Replace the dot in "A node on the canvas" with the glyph, and add the
  port shapes. Update the table "What the user can do" with the key paths
  and the × handle.
- Add the decisions to `docs/decisions/editor.md` (177 lines today).
- Delete this plan when phase 6 merges.

## How to verify

- `./gradlew test` in the worktree, then again after the merge.
- The user runs `./gradlew run` after each phase, because these are
  interface changes. What to check:
  - Phase 1: Tab through the toolbar and the panel. Each stop shows the
    orange ring. Each field edge shows.
  - Phase 2: select a wired node, an idle node, a style node, and three
    nodes. Connect an input from its menu with the keyboard only.
  - Phase 3: an idle node, a selected node, And with a free port, and each
    port type.
  - Phase 4: hover and disconnect a wire. Select a node and follow its
    wires. Undo a disconnect and a "Disconnect all". Find the hint in the
    status line.
  - Phase 5: add a node with the keyboard only. Search "value" and "rune".
  - Phase 6: Tab through each node, and past the last node to the next
    control. Shift+Tab back. A node out of view scrolls into view.
