# NPC highlights

**Status:** built on the branch `npc-highlight`, and awaiting the test in
the game. All four phases are built, with unit tests. The behaviour is in
`docs/npcs.md` and `docs/editor/npc-field.md`, and the decisions are
132 to 160 in `docs/decisions/npcs.md`. The branch also holds the
"Slayer task" node. Delete this plan when the branch
merges.

The design is on the canvas "Highlighter node graph: ground, inventory,
and NPC" (https://claude.ai/artifact/Rm2y213ezLCXVgLWnWowrK).

## Still ahead

1. The user tests the feature in the game. The list of the facts that
   are not verified is in `docs/npcs.md#the-runelite-facts`,
   `docs/npcs.md#the-slayer-task`, and `docs/editor/npc-field.md#the-names`.
2. When a test shows a fact, change "Not verified" to "Measured" on that
   page, or fix the code.
3. Merge the branch into master, then remove the worktree.

## Resolved during the build

- The defaults of the style nodes are the proposal: colour `#FFFF00`,
  outline width 2, feather 0, tile width 2, and fill opacity 20.
- "NPC" comes after "Item lookup" in the palette, not after "Item",
  because an older test keeps the two item headings together.
- The engine does not skip a filter for the other subject (decision 136).
