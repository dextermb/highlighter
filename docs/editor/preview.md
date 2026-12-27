# The preview

This page tells how the preview runs the open graph on the stacks on the
ground, the items of the inventory, and the NPCs of the scene.

The switch next to "Preview" runs the open graph, with the changes
that are not saved, on each stack and each NPC now. The switch is in the
right sidebar, so it shows only while a node is selected (see
[inspector.md](./inspector.md)).

```
toggle on, each change, each 2 s ──▶ clientThread.invoke(): StackTracker.currentValues(),
                                       and ItemLookup.snapshot of the lookup IDs of the graph
                                  ──▶ clientThread.invoke(): NpcTracker.currentValues()
                                  ──▶ the Swing thread: Preview.lines(graph JSON, values, npcs)
```

- The item lookup nodes read a copy of their values, made on the client
  thread at the same time as the values of the stacks (see
  [filters/nodes/item-lookup.md](../filters/nodes/item-lookup.md#when-the-values-are-read)).

- Each row gives one stack, for example `Nature rune x10`, and under it
  the styles that the graph sets, for example
  `text colour #FF00FF, label 'rune!'`. A swatch shows the text colour.
- Each NPC gets one row after the items, for example
  `Goblin, level 5 (NPC)`, with its NPC styles, for example
  `NPC outline #FF6A3D 3px, NPC tile #00FF00 true tile, hide NPC`. An NPC
  with level 0 shows its name only.
- A graph that does not load gives its errors in place of the lines.
- The preview shows the open graph only, not the other filters.
- The preview loads a new copy of the filter each time, so its state is
  empty: a counter reads 0, and a variable has no value. The preview never
  changes the real state.
