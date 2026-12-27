# The editor in one look

**Status:** built on the branch `editor-one-look`, in
`.worktrees/editor-one-look`. All six phases have unit tests, and
`./gradlew test` passes. Ahead: the user tests the editor in the client,
then the branch merges into master. Delete this plan in the merge.

The design canvas is <https://claude.ai/artifact/RR43fjsxZw9gopPKgjmCUe>.
What shipped is in `docs/editor/window.md`, `docs/editor/inspector.md`,
and decisions 166 to 182 in `docs/decisions/editor.md`.

## Changes from the plan

- The glyphs and the port shapes came before the inspector, because the
  inspector uses them. So phase 3 shares parts with phase 2.
- `NodeHelp` has `summary` and `more`, not `full`, because the card shows
  the first sentence and a link shows the rest.
- New seams that the plan did not name: `NodeWires.group` (the wire
  counts of a group), `NodeLabels.typeName`, `NodeLabels.found`,
  `PaletteFolds`, and `CategoryGlyph`.
- In the palette, Tab leaves the list, and the arrow keys move inside it.
  So the 82 rows are not 82 Tab stops.
- After the first test, the user asked to hide the right sidebar when no
  node is selected. The preview hides with it.

## The test in the client

Run `./gradlew run` in the worktree. Check each item.

1. **Focus and borders.** Tab through the toolbar, the palette and the
   inspector. Each stop shows an orange ring. Each field edge shows.
2. **The palette.** Tab to the first heading. Use Down to reach "Item
   name", and read the details area. Press Enter: the node shows at the
   centre of the view. Fold and open a group. Search "value", then
   "rune", and use "Clear search".
3. **The nodes.** Each category has its own grey glyph. Check an idle
   node (the badge and the border), a selected node, And with a free
   port, and the four port shapes.
4. **The inspector.** Select a wired node, an idle node, a style node,
   and three nodes. Connect an input from its chip with the keyboard
   only. Watch the dashed preview wire. Use "Select" and "Disconnect" in
   the menu. Open "More about this node". Move an opacity slider.
5. **The wires.** Select a node and follow its wires. Point at a wire and
   click the ×. Undo it with Ctrl+Z or Cmd+Z. Undo a "Disconnect all".
   Drag a wire and see the dim inputs and the card below the target.
6. **The canvas from the keyboard.** Tab to the canvas: the orange ring
   shows. Tab through each node, and past the last node to the next
   control. Shift+Tab back. A node out of view scrolls into view.

## Not verified

- The look at 50% and 200% zoom, and on a screen at 200% scale.
- Whether the vertical scroll bar of the inspector covers the right edge
  of the 280px controls.
- What a screen reader reads for the palette rows and the chips.
- The key cap "⌘ D" on macOS and "Ctrl D" on the other systems.
