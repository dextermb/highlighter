# Ground items: existing plugins

This page tells how other plugins keep track of ground items. The facts
come from the source code and the README files on 2026-12-20.

## The core Ground Items plugin

The RuneLite client includes this plugin. Most plugin-hub plugins extend it
or copy it. The source is
`runelite-client/src/main/java/net/runelite/client/plugins/grounditems/` in
<https://github.com/runelite/runelite>.

### How it stores items

```
Table<WorldPoint, Integer, GroundItem> collectedGroundItems
        row: the tile    column: the item ID
```

Each cell holds one `GroundItem`. This is a copy of the `TileItem` data,
with the name, the prices, and the config results added.

### How it reacts to events

| Event | What it does |
| --- | --- |
| `ItemSpawned` | If a cell exists for the tile and the ID, it adds the quantity to that cell. If not, it makes a new cell. |
| `ItemDespawned` | It subtracts the quantity. If the result is zero or less, it removes the cell. If not, it clears the spawn time. |
| `ItemQuantityChanged` | It adds the difference to the cell. |
| `WorldViewUnloaded` | It removes each cell whose `ItemLayer` is in that world view. |

### What this design costs

1. **Two stacks become one.** Two drops of the same item on the same tile
   share one cell. Each stack has its own despawn tick, but the cell keeps
   only the oldest.
2. **A partial pickup loses the timer.** When one of the two stacks goes
   away, the plugin cannot tell which. So it sets the spawn time to `null`,
   and the timer stops.
3. **Two clocks.** The plugin stores the despawn time in ticks, but it adds
   that time to `Instant.now()`. The overlay then counts down against the
   wall clock, not against `client.getTickCount()`.
4. **No memory outside the scene.** When the scene unloads, the plugin
   removes the items. It does not know about an item that is out of range.
5. **The overlay does work in each frame.** It reads each item, gets the
   `LocalPoint`, and checks the distance (`MAX_DISTANCE = 2500`). It keeps
   the config results in the `GroundItem`, so it does not compute them
   again.

### How it changes the menu

For hidden items, it calls `MenuEntry.setDeprioritized(true)`. It moves
entries down. It does not remove them. (Source) The menu changes of this
plugin, of `loot-filters`, and of other hub plugins are in
[menu.md](./menu.md).

## `loot-filters`

The source is <https://github.com/riktenx/loot-filters>. Users write rules
in a script language, and the plugin applies the rules to each stack.

### How it stores items

```
TileItemIndex
  Map<Tile, List<PluginTileItem>>   one entry for each stack
  Map<WorldPoint, Tile>             to find a tile from a point
```

Each `PluginTileItem` wraps one `TileItem`. Two drops on the same tile stay
two entries, so each stack keeps its own despawn tick.

### How it reacts to events

- `ItemSpawned` adds a wrapper. It then runs the filter once, and keeps the
  result in a `displayIndex`.
- `ItemDespawned` finds the wrapper with `equals()` and removes it.
- `ItemQuantityChanged` sets a quantity override, then runs the filter
  again.
- `WorldViewUnloaded` removes the entries of that world view from each
  index.

The filter runs once for each change, not once for each frame. So the
overlay only draws results.

The cost: `findItem(TileItem)` reads every stack in the scene to find one
match, so each despawn takes time in proportion to the number of stacks.

### How it changes the menu

It moves hidden items down, and it sorts the entries of the items by a
number that a rule sets. See [menu.md](./menu.md#loot-filters).

### How it runs a filter

- **The steps.** A `Lexer`, a `Preprocessor`, and a `Parser` turn the text
  into a list of `FilterRule` objects. The plugin does not make Java code.
  It runs the rules as data.
- **A rule.** Each `FilterRule` has a `Condition`, a `DisplayConfig`, and a
  terminal flag.
- **A condition.** A tree of `AndCondition`, `OrCondition`, and
  `NotCondition`, with leaf conditions at the ends. The leaves are: account
  type, area, ID, name, noted, ownership, quantity, value, stackable,
  tradeable, GE tradeable, a comparator, and a constant.
- **The evaluation.** `LootFilter.findMatch` reads the rules in order. Each
  rule that matches merges its display into the result. A terminal rule
  stops the search.
- **The settings.** Even the simple "highlight" and "hide" lists of the
  settings become a `FilterRule`, with an `OrCondition` of names and
  quantities. So one model runs both.
- **The storage.** Filters are files in `RUNELITE_DIR/loot-filters`. The
  rules in `AGENTS.md` now ask for `Filepath` instead.

## Watchdog

Watchdog is not about ground items. It is here because users build its
alerts as a node graph, in a window outside RuneLite. The source is
<https://github.com/adamk33n3r/runelite-watchdog>, at the commit that the
plugin hub names (`3360e0a`). Its licence is BSD 2-Clause.

- **The window.** `AdvancedAlertPanel` makes a `JFrame` ("Graph Editor"),
  at 1200 × 800, with `DISPOSE_ON_CLOSE`. A `JScrollPane` holds a
  `GraphPanel`. The plugin saves the graph when the window closes. The
  plugin disposes of the window when the user goes back from the alert
  panel.
- **The editor.** The user right-clicks the canvas to add a node, and drags
  from an output port to an input port to connect two nodes.
- **The nodes.** There are about 40 node types, in groups: constants
  (number, boolean, location, inventory), logic (gate, equality, location
  compare), math (add, clamp, round, and more), flow (branch, counter,
  delay, timer), and utility (display, note, to-string).
- **The model.** The package `com.adamk33n3r.nodegraph` has nine core
  classes. A `Graph` holds `Node` and `Connection` objects. A `VarOutput`
  pushes its value to each connected `VarInput` when the value changes. So
  the graph is a data flow, not a list of steps.
- **No reflection.** `NodeTypeRegistry.registerSubtype` takes a class and a
  `Supplier` that makes a new node. The registry does not use
  `Class.forName`.
- **The storage.** `GraphSerializer` writes JSON with Gson: a list of nodes
  (ID, type, x, y, fields) and a list of connections (from node and port, to
  node and port). The plugin compresses the JSON with GZIP, encodes it with
  Base64, and keeps it in one config key.
- **Unknown nodes.** When a saved node has a type that the registry does
  not know, the plugin keeps its JSON as it is, so a save does not lose it.

## `who-dropped-it`

The source is <https://github.com/h181422/WhoDroppedIt>, at the commit that
the plugin hub names (`1f13efa`). Its licence is BSD 2-Clause. It shows the
name of the player who dropped a pile, as a heading above the pile.

- **Own drops.** A client counts a drop only when three things agree: a
  "Drop" click, a decrease in the inventory, and a new stack with
  `OWNERSHIP_SELF`. Loot and failed clicks do not count.
- **Party drops.** Each client sends its own drops to the other members of
  its RuneLite Party, through `PartyService`. A report holds the item ID,
  the quantity, the world, the tile, and the remaining lifetime. Names
  come from the party. There is no other server.
- **Limits.** At most one batch every 1.2 seconds, with at most 16
  changes. A member shows a report only when a matching stack is on its
  own ground.
- **What it cannot know.** A player who does not run the plugin in the
  same party, loot, and which copy remains when a mixed pile goes down.
  Tracking resets at a scene load, a world change, a lost connection, and
  a logout. Only the main world view is supported.

The README says: "Party reports are supplied by participants, not
authoritative Jagex ownership data."

## Plugin-hub plugins

The list comes from the `plugins/` directory of
<https://github.com/runelite/plugin-hub>. Each description comes from the
`runelite-plugin.properties` of the plugin.

### Plugins that change how items look

| Plugin | Description |
| --- | --- |
| `ground-items-modifiable` | Tile fill and outline colours, new item names, and icons on the ground. |
| `supah-sick-loot-filter` | Priority rules by name, value, and quantity. Label styles, beams, timers, and sounds. |
| `loot-labels` | Labels that the user can change. |
| `ground-item-icons` | Item icons next to the Ground Items text. |
| `ground-loot-icons` | Item icons in the menu of a pile. |
| `ha-profit-ground-items` | Marks High Alchemy values that are equal to or more than the GE value. |
| `loot-beams-deluxe` | Loot beams with eight value levels. |
| `matching-lootbeams` | Beam colour that matches the item colour. |
| `ground-item-colour-groups` | A side panel for the colours of the Ground Items plugin. |

### Plugins that hide items

| Plugin | Description |
| --- | --- |
| `hide-ground-items` | Hides all item models, or only some. |
| `ground-item-entity-hider` | Hides item models by name. |
| `iron-loot-filter` | Hides loot that the account cannot pick up. |
| `ground-focus-items` | Works with the three models that the client draws for each pile. |

### Plugins that keep a list of items

| Plugin | Description |
| --- | --- |
| `arealoot` | A panel of nearby loot. It marks the location of the selected item. |
| `ground-loot-menu` | A list of nearby items. It marks the selected pile. |
| `ground-loot-radar` | A side radar with despawn timers, saved watch lists, and tile tracking. |
| `ground-item-organizer` | Puts the items in the menu of a pile into user groups. |

### Plugins that tell the user

| Plugin | Description |
| --- | --- |
| `ground-item-notification` | A sound when some items appear. |
| `ground-item-sounds` | Sounds that use the Ground Items settings. |
| `dropdespawnnotifier` | A notification before your drops despawn. |
| `who-dropped-it` | Shows who dropped an item, also for party members. |

## What all of them have in common

1. Each one starts from the same three events, and the same scene-load
   rule.
2. Each one knows only the items in the loaded scene.
3. Each one shows the result as text, a tile, a beam, an icon, or a panel.
   No source or description that we read keeps a history of items.
4. Most of them depend on the config of the core plugin. So they cannot
   change how the core plugin stores items.
