# Filters

A filter tells the plugin how to show some ground items, inventory items,
and NPCs. The user builds
each filter as a node graph in the editor, or writes it as a JSON file in a
text editor. This folder tells what a filter is and how the plugin runs it.

## The pages

| Page | Read it when you need |
| --- | --- |
| [format.md](./format.md) | The JSON of a filter file and of `order.json`, the storage folder, and the load errors. |
| [nodes.md](./nodes.md) | Each node type, its ports and settings, and the rules for a missing value. It has its own index: the item values, the text nodes, the style nodes, and the item lookup nodes. |
| [menu.md](./menu.md) | The menu nodes: move down or up in the menu, mute menu text, and menu text colour, and how the plugin finds the hovered entry. |
| [state.md](./state.md) | Counters and variables, the four state scopes, and the saved state of each account. |

## One graph, one stack

A graph runs once for each stack on the ground. It also runs once for
each NPC in the scene, with the NPC as the subject of the run (see
[npcs.md](../npcs.md#the-subject-of-a-run)). The evaluator starts at
each style node and each menu node, and reads its inputs back through the
wires. A node that no style node uses does not run.

```
ItemSpawned ──▶ read the item values once ──▶ run the enabled filters ──▶ keep the result
Overlay     ──▶ draw the result that is kept
```

The plugin runs the filters again for a stack when:

- the quantity of the stack changes,
- a filter changes (the editor saves it, or the poll reads it),
- the user changes the order of the filters, or turns one on or off,
- a stack appears, because a counter or a variable can change,
- a state scope clears (a logout, or an open of a bank),
- one tick passes. Each tick runs the filters for every stack, not only
  for a stack that reads the time. A scene holds few stacks, so this is
  cheap.

The runs for an NPC have their own list (see
[npcs.md](../npcs.md#the-data-flow)).

## The order of filters

The plugin runs the enabled filters from the top of the sidebar to the
bottom, group by group (see [Groups](#groups)). Each filter has a `flow`:

- `pass`: the next filter runs.
- `stop`: if this filter matches, no more filters of its group run for
  that stack. The run goes on with the first filter of the next group. A
  filter that does not match never stops the run. A filter matches only
  through a style node of the subject of the run, so a stop for an item
  does not stop an NPC.

When two filters set the same property, the lower filter wins.
`loot-filters` uses the same rule, so its users know it.

```
Runes   pass   colour = purple
Clues   pass   colour = gold,  label = "clue"
Junk    stop   hide label
Last    pass   colour = red          never runs when Junk matches

a stack that matches all four ──▶ colour = gold, label = "clue", hide label
```

### The ownership setting

Before a filter runs on a ground item, the plugin setting "Ground items
owned by" can skip it. The default is Mine. A skipped filter does not run
on that stack, does not stop the run, and does not see the stack appear,
so its counters do not count it. A filter with an ownership node is never
skipped. The options and the rules are in
[ownership.md](../ground-items/ownership.md#the-ownership-setting).

## Groups

Each filter is in exactly one group. A group has a name and a collapsed
state only. The name is free text, such as "foo bar", and has no meaning
to the plugin. A group does not limit where its filters run.

```
foo bar   Clues    stop   matches ──▶ the run of foo bar ends here
          Runes    pass   does not run
Rares     Outline  pass   runs
          Herbs    stop   matches ──▶ the run of Rares ends here
Last      Labels   pass   runs
```

- The lower filter wins across all groups. So a style from "Last"
  overrides the same style from "foo bar".
- A collapsed group still runs. Collapse changes the sidebar only.
- `FilterEngine.appeared` gives the new stack to each enabled filter of
  each group, because a stop does not limit state (see
  [state.md](./state.md)).

In one graph, two style nodes can set the same property. The later node in
the file wins. The style nodes add up: one condition can feed many style
nodes, and each sets its property.

## What the overlay draws

The overlay draws only what a filter sets. A stack that no filter styles
shows nothing, so the core Ground Items plugin can still show it.

- A stack with a text style (text colour, background, border, label,
  icon, or despawn countdown) shows its label. With no label, it shows
  its name, and its quantity if that is more than 1. The text is white if
  no filter sets a colour.
- Two stacks on one tile go on two lines.
- In the label box, the order is the icon, the countdown at the start,
  the text, then the countdown at the end.
- `hide label` hides the text and the countdown, and `hide label and beam`
  also hides the loot beam. Neither hides the ground marker.
- A sound and a notification come once for each stack, at the first run
  that sets them. A later run that matches again does not repeat them.

A second overlay draws the inventory outline and the inventory label on
the items in the inventory, the equipment, and the bank (see
[inventory.md](../inventory.md)).

## The code

The filters are in the package `com.dextermb.highlighter.filter`. The tests
go through two seams: `FilterLoader.load(json)` gives a `LoadResult`, and
`FilterEngine.applyGroups(groups, itemValues)` gives a `Display`. A
`FilterGroup` is a name and a list of filters.
`FilterEngine.apply(filters, itemValues)` runs one list as one group, for
the editor preview and the tests. `applyGroups` and `apply` also take
`NpcValues`, for a run with an NPC as its subject.
`FilterEngine.appeared(filters, itemValues)` is the only call that changes
state (see [state.md](./state.md)). The engine holds an `OwnershipRule`,
and `FilterEngine.sees(filter, itemValues)` tells whether the rule skips a
filter for a stack. The engines of the inventory and of the NPCs use
`ANYONE`.
