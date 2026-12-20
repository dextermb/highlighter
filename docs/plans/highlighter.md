# Plan: the Highlighter plugin

**Status:** in progress. The first slices are merged into `master`. The
next work starts in a new worktree. The main decisions are made (see
"Decisions"). The open questions are not answered. They do not block the
core parts that are below "Progress".

## Progress

The tests go through two seams, which the user agreed on 2026-12-20: filter
JSON goes into `FilterLoader.load(json)`, then
`FilterEngine.apply(filters, itemValues)` gives a `Display`. The tests use
JUnit 4, which the template already has.

Done, with a test for each item (package `com.dextermb.highlighter.filter`):

- The nodes `item.name`, `item.quantity`, `number`, `text.wildcard` (no
  case, no backtrack), `compare.greater`, `logic.and`, and
  `style.textColour`.
- A registry of factories in `Nodes`, with no reflection.
- An unknown node type gives a load error that names the node.
- A `stop` filter that matches ends the run. A filter that does not match
  never stops the run.
- The lower filter wins, and the later style node in one graph wins. These
  tests passed at once, and failed when the rule was broken on purpose.
- A graph with a cycle gives a load error that names a node in the cycle.
- Each node names its outputs. A wire from an output that its node does
  not have, or from a node that does not exist, gives a load error.
- Each input has a type. A wire whose output type does not fit the input,
  or a wire into an input or a node that does not exist, gives a load
  error. The types are in `Nodes`, next to the factories.
- `load` never throws for a bad file. Each of these gives a load error:
  a file that is not JSON, an empty file, a file that is not one object,
  a missing field, a field of the wrong kind (`nodes` that is not a list,
  an `id` that is not text), and a setting with a bad value (a colour that
  is not a colour, a number that is not a number). The error names the
  node or the wire, and the field. The factories read their settings
  through `Fields`. A file that is not JSON, is empty, or is not one object
  gives no filter.
- The style nodes text background, border, ground marker, label, and hide
  label, with the settings in "The style nodes". Each style node sets one
  property of `Display`. One condition can feed many style nodes, and each
  of them sets its property. That test passed at once, and failed when the
  rule was broken on purpose. An opacity outside 0 to 100, a width outside
  1 to 10, or an unknown `hide` value gives a load error.
- The rest of the node table, with the ports in "The node ports": the item
  nodes (ID, unnoted ID, noted, the two prices, the two stack values, and
  ownership), the number, text, and boolean constants, the six compare
  nodes, `or` and `not`, four text nodes, and six math nodes. The tests are
  in `NodeTableTest`. These nodes wait for a later step:
  - the colour constant has no colour input to feed, so it is not built.

- `text.regex`, with the setting `pattern`. The loader compiles the
  pattern, with no case. A pattern that does not compile is a load error.
  The matcher reads the text through `LimitedText`, which throws after
  100,000 `charAt` calls (open question 7). The node then gives `false`,
  and `Filter.getRuntimeErrors()` names the node. JDK 17 runs `(a+)+b`
  fast, so the test uses `^(a|a)+\1x`: a back-reference stops the
  optimisation of the JDK. There is no cache of results for each text,
  because the limit bounds each run, and such a cache has no size limit.

- State. `state.counter` (input `count`) adds 1 when a stack appears while
  `count` is true, from 0. `state.variable` (inputs `set`, `value`) keeps
  `value` when a stack appears while `set` is true, and gives no value
  before that. `FilterEngine.appeared(filters, item)` is the only event
  that changes state. Each node computes its change first, then the
  filter applies all the changes, so each node sees the state from before
  the event. `FilterEngine.apply` never changes state.
  - `stateScope` is required. A missing or unknown scope is a load error.
  - `FilterStates.attach(file, filter)` gives each file one `FilterState`,
    so a filter that loads again keeps its state. `clear(scope)` clears the
    states of one scope.
  - `accountChanged(key)` gives a copy of the persisted states of the old
    account to save (`SavedStates`), then clears them. `loaded(key, saved)`
    merges the saved states: counters add, and a variable that was set
    before the load wins. A load for an old account is ignored.
    `persisted()` gives the copy for a periodic save.
  - `StateCodec` writes `{"format": 1, "counters": {}, "variables": {}}`.
    A bad state file reads as an empty state.
  - SQLite was asked about and rejected: `sqlite-jdbc` loads native code
    through JNI, a driver does its own file I/O outside `Filepath`, and the
    state is a few numbers for each filter.

- The tracker, in package `tracker`, with no RuneLite types.
  `StackTracker<K, L>` keeps one `TrackedStack` for each key: the plugin
  passes the `TileItem` as the key, and the location for the overlay.
  `spawned` calls `FilterEngine.appeared` once, then runs the filters for
  every stack, because the state changed. `quantityChanged` runs them for
  that stack only. `filtersChanged` and `tick` run them for every stack.
  `despawned` and `worldViewUnloaded` remove stacks. The tracker counts
  time in ticks only (option B of open question 8).
  - `item.ticksToDespawn` gives the ticks left, or no value for a stack
    with no timer. `Despawn.tick(despawnTime, owned, tick)` gives one tick
    early for an owned stack, the despawn time for a stack with no owner,
    and `NO_TIMER` when the despawn time is not in the future.
  - Each tick runs the filters for every stack, not only for the stacks
    that read the time. A scene holds few stacks, so this is cheap.

- The filter library, in package `library`. `FileStore` is the boundary to
  the plugin data folder, with paths such as `filters/runes.json`. The
  tests use `MemoryStore`. `FilterLibrary` runs on the background executor
  only, so it has no locks.
  - `poll()` reads `order.json` when its stamp (time and size) changes,
    loads a new or changed filter file, keeps the last good version of a
    file that does not load, and removes the filter of a missing file. It
    returns `true` when something changed. An entry of `order.json` for a
    missing file goes away, and a file with no entry goes to the bottom,
    turned on. A bad `order.json` reads as an empty order.
  - `entries()` gives the rows for the sidebar: file, on or off, the last
    good filter, and the errors. `enabledFilters()` gives the filters to
    run, in order.
  - `setOrder`, `setEnabled`, and `save` write a file, then keep its
    stamp, so the next poll does not load the file again.
  - `FileNames.free(name, taken)` makes a safe file name, with `-2`, `-3`
    for a name that is taken.

- The plugin wiring, not yet tested in the game:
  - The last style nodes, with the settings of open question 10:
    `style.lootBeam` (`colour`), `style.icon` (no settings),
    `style.sound` (`soundId`, 0 to 65535), `style.notification`
    (`message`), and `menu.deprioritise` (no settings).
  - The tracker gives each sound and notification once for each stack,
    through `Alerts`, also when a later run matches again.
  - `StateFiles` saves the `persisted` state in
    `state/<account>/<filter file>`, with each unsafe character of the
    account key changed to `_`. The filters are in `filters/`, and
    `order.json` is next to that folder.
  - `FilepathStore` is the `FileStore` over `getPluginDirectory()`. A
    write goes to a `.part` file, then moves over the old file.
  - `HighlighterPlugin` sends each event to the tracker on the client
    thread. The library and the state files run on one background
    executor. The poll runs each second, and a save of `persisted` state
    each 60 seconds, at each account change, and at shutdown. `shutDown`
    calls `shutdown()`, not `shutdownNow()`, so that the last save ends.
  - The overlay draws only what a filter sets. A stack with a text style
    shows its label, or its name and its quantity. Two stacks on one tile
    go on two lines.
  - `Beams` makes one `RuneLiteObject` for each stack with a loot beam,
    with the model and animation of the core light beam (model 5809, with
    colour 6371 changed, and `AnimationID.ENAKH_LIGHT_STREAMING`). The core
    `Lootbeam` class is not public.
  - The menu node calls `setDeprioritized(true)` on each ground item entry
    of a stack with that style.

- The sidebar panel, not yet tested in the game. `HighlighterPanel` shows
  one row for each `LibraryRow`: ▲ and ▼ to move the filter (in place of a
  drag), a check box to turn it on or off, the name of the filter (or the
  file name), `pass`, `stop`, or `error`, and ✎. The tooltip of a row
  with an error gives the first error. The buttons are "+ New" (asks for a
  name, then saves `NewFilter.json` under `FileNames.free`), "Import"
  (`Filepath.Chooser`, then a save under a free name), and "Folder"
  (`LinkBrowser.open` on `filters/`). Until the editor exists, ✎ opens the
  file with `LinkBrowser.open`.
  - Each action runs on the background executor. Then `publish()` sends
    the rows to the panel on the Swing thread, and the filters to the
    tracker on the client thread.
  - A filter now keeps its `name`. A file with no name shows its file
    name.
  - The panel does not show a runtime error, such as a regular expression
    that stopped. Only the load errors are on the rows.

- The graph editor, not yet tested by hand.
  - `NodeCatalog` gives each type, its output type, its inputs in order,
    and default settings. A test loads every type with its defaults, so a
    new node never gives a load error.
  - `Graph` (package `editor`) is the model, over the JSON of one file.
    It keeps fields that it does not know. A new node gets the last part
    of its type as its `id`, then `-2`, `-3`. A wire of the wrong type, or
    a wire that makes a cycle, is refused, and a new wire into an input
    replaces the old one. A delete takes the wires of the node, and `undo`
    puts them back. Only a delete can be undone. A node with no `x` and
    `y` gets a place in a grid of four columns.
  - `EditorWindow` and `GraphCanvas` are the Swing parts. The palette adds
    a node at a double-click, in place of a drag. A right-click on the
    canvas gives the types, by group. A right-click on a node, Delete, or
    the button in the settings panel deletes it, and Ctrl+Z (or Cmd+Z)
    undoes that. A drag from an output to an input connects, and a drag
    from a connected input moves that wire. Each setting is a text field.
    Its value keeps the JSON type of the old value. "Edit as JSON" shows
    the whole file, and a file that is not JSON opens there. Save writes
    the file on the background executor, and the status line shows the
    load errors.
  - ✎ in the sidebar opens the editor, one window for each file.
    `shutDown` disposes of each window.

- The preview, not yet tested by hand. "Preview the stacks on the ground"
  in the editor runs the open graph, as it is now and not as saved, on
  `StackTracker.currentValues()`. The client thread takes that snapshot,
  and the Swing thread runs `Preview.run`. The text gives one line for
  each stack, with the styles that the graph sets, or the load errors of
  the graph. It updates at each change on the canvas and each 2 seconds.
  The preview loads a new copy of the filter each time, so its state is
  empty: a counter or a variable reads 0 or no value there.

- The release tasks. `GroundItemProbe`, the greeting, and
  `HighlighterConfig` are gone. The plugin has no config, so it has no
  config group. `LICENSE` is BSD 2-Clause. `runelite-plugin.properties`
  and `README.md` describe the plugin.

Next: the plan moves into `docs/`. Then the plan moves into `docs/`.

The engine reads a wire by the node ID only. This is correct while each
node has one output, `out`. No node has two outputs.

The facts that this plan uses are in [ground-items/README.md](../ground-items/README.md),
[client-signals.md](../client-signals.md), and
[plugin-files.md](../plugin-files.md).

## The goal

Users do not type item names with wildcards (for example `*rune*`) into the
plugin settings. They build their own filters as a node graph, in a window
outside the RuneLite window. Each filter is also a JSON file that users can
edit in a text editor. Watchdog shows that a hub plugin can open such a
window (see
[existing-plugins.md](../ground-items/existing-plugins.md#watchdog)).

The design canvas shows the editor, the sidebar, and the workflows below:
<https://claude.ai/artifact/BKP2frsBZ2jq77mN6PLG3h>. It has these
artboards: the editor window, the sidebar panel, "delete a node", "connect
two nodes", "combine styles and ownership", and "many nodes of one type".

## Decisions

The user gave decisions 1 to 20 on 2026-12-20.

1. **A node graph, not stacked blocks.** A node graph can keep state, and
   Watchdog shows that it is possible in a hub plugin. Its core model is
   nine classes, so it is not difficult to write.
2. **A text form of each graph.** Each graph has a JSON form that users can
   import, or edit in a text editor.
3. **The nodes.** Item name, quantity, Grand Exchange value, High Alchemy
   value, text operations such as wildcards, and the operators equals,
   greater than, and less than. Outputs give many styles, and a priority in
   the right-click menu.
4. **Storage.** Filters are JSON files in the plugin data directory, one
   file for each filter: `~/.runelite/plugin-data/highlighter/`. The user
   first said `~/.runelite/plugins/highlighter/`, but RuneLite gives
   plugins `plugin-data` (see [plugin-files.md](../plugin-files.md)).
5. **The file watcher polls.** The plugin reads the times of the filter
   files each second with `Filepath`. Rejected: `WatchService`, because it
   needs `Filepath.Unchecked`.
6. **Pass or stop.** Each filter is `pass` (the next filter runs) or `stop`
   (no more filters run for that stack).
7. **The lower filter wins.** When two filters set the same property, the
   filter lower in the list sets the value. `loot-filters` does the same,
   so its users know the rule. Rejected: "the higher filter wins".
8. **The scope of state.** Each filter sets its own scope: `logout`, `bank`,
   `session` (until the client stops), or `persisted`.
9. **Persisted state is for each account.** Two accounts on one client do
   not share state.
10. **A world hop does not clear `logout` state.** Only a return to the
    login screen does. A hop does not go through `LOGIN_SCREEN`, so this
    needs no extra code (see
    [client-signals.md](../client-signals.md#login-and-world-hop)).
11. **`bank` means the bank, a deposit box, or the shared bank.** An open
    of any of the three clears the state.
12. **Order and on/off in the sidebar.** The user sets the order of the
    filters in the RuneLite sidebar, and turns each filter on or off there.
    The plugin keeps both in `order.json`, next to the filters. Rejected:
    the RuneLite config, because it moves with the RuneLite profile and the
    filter files do not, so the two could disagree.
13. **Wildcards and regular expressions.** The text nodes include a
    regular expression match, with a limit on its work (see "Regular
    expressions").
14. **No import from the core Ground Items plugin.** The plugin does not
    make a first filter from the lists of the core plugin.
15. **A preview that the user can turn on and off.** The editor shows the
    result of the open graph for each stack on the ground now.
16. **Our own node graph.** We write the graph model, the evaluator, and
    the editor. Rejected: a copy of the Watchdog package. Watchdog pushes
    values on change, but this design pulls values for one stack, so our
    package can be smaller.
17. **Persisted state waits for the account.** At the login screen, no
    account is known. The plugin loads and saves `persisted` state only
    after `RuneScapeProfileChanged` gives the account.
18. **Many nodes of one type.** A graph can hold any number of nodes of
    one type, for example two "item name" nodes. Each node has its own
    `id`.
19. **Ownership has three options.** Mine, My group, and Anyone's. The user
    can set one or more. A filter for one named player is not possible,
    because a stack does not say who dropped it (see
    [ownership.md](../ground-items/ownership.md#who-dropped-a-stack)).
20. **Hide from the menu means move down.** The hub rules forbid the
    removal of menu entries, so the menu node moves them below "Walk here".

These follow from the decisions above:

21. **One record for each stack.** A block filter reads each stack on its
    own. So the tracker keeps one record for each `TileItem`, not one for
    each tile and item ID, as the core plugin does.
22. **The result once, at each change.** A filter runs when a stack
    changes, not in the overlay. The overlay only draws. `loot-filters`
    does this.

## Open questions

1. **Does the preview also show in the game?** Decision 15 gives a list in
   the editor. The plugin could also draw the styles of the open graph on
   the stacks in the game, while the preview is on.
2. **Does a separate `JFrame` work on each platform that RuneLite
   supports,** also with the client in full screen? Watchdog suggests yes.
3. **Does "Anyone's" need two parts?** "No owner" and "Another player's"
   are different values. A user may want the drops of other players, but
   not world spawns.
4. **Does the Ownership node need a "Can I take it" option?** The core
   "Takeable" mode needs the account type, which is `0` for a short time
   after a login or a hop (see
   [client-signals.md](../client-signals.md#the-account-type)).
5. **Who-dropped-it names through the RuneLite Party?** `who-dropped-it`
   shows how (see
   [ownership.md](../ground-items/ownership.md#who-dropped-a-stack)). It
   only works when each player runs the plugin in one party.
6. **How does a bank counter treat the shared bank?** One open of the
   shared bank gives two events, and the first has the group of the normal
   bank (see [client-signals.md](../client-signals.md#the-bank)).
7. **The regex work limit.** The fixed number of `charAt` calls is not
   chosen.
8. **The tracker beyond the filters.** These options are not decisions:
   - B. Count all times in ticks, not with the wall clock. The core plugin
     mixes the two.
   - C. Keep the records of your own drops after the scene unloads, to show
     them out of range, for example on the world map. A saved tick is valid
     until the next login.
   - D. Keep a history of each stack: when it appeared, changed, and went.
9. **How does the plugin match a stack after a scene load?** A stack has no
   ID, and its times can change by 1 or 2 ticks at a scene load (see
   [measurements.md](../ground-items/measurements.md#world-spawns)). So a
   match must use the location, the item, and the quantity. Option C needs
   this.
10. **Resolved: the settings of the loot beam, icon, sound, notification,
    and menu nodes.** Chosen with no answer from the user: the beam has a
    colour only, the icon shows the item image next to the label, a sound
    has an ID, a notification has a message, and the menu node has no
    settings. See "Progress".

## Data flows

### One graph, one stack

```
ItemSpawned ──▶ read the item values once ──▶ run the enabled filters ──▶ keep the result
Overlay     ──▶ draw the result that is kept
```

A graph runs once for each stack. The evaluator starts at each style and
menu node, and reads its inputs back through the connections. A node that
no output uses does not run.

The plugin runs the filters again for a stack when:

- the quantity of the stack changes,
- a filter changes (the editor saves it, or the file watcher reads it),
- the user changes the order of the filters, or turns one on or off,
- one tick passes, but only for a stack whose result depends on the time.

### The order of filters

The plugin runs the enabled filters from the top of the sidebar list to the
bottom. A `stop` filter that matches ends the run. A filter that does not
match never stops the run. The lower filter wins (decision 7):

```
Runes   pass   colour = purple
Clues   pass   colour = gold,  label = "clue"
Junk    stop   hidden = true
Last    pass   colour = red          never runs when Junk matches

a stack that matches all four ──▶ colour = gold, label = "clue", hidden = true
```

In one graph, two style nodes can also set the same property. The later
node in the file wins. The editor shows a number on each style node, which
is its place in that order, and a warning when two style nodes set the
same property.

### State

| `stateScope` | The state is cleared when | Signal |
| --- | --- | --- |
| `logout` | the player goes back to the login screen | `GameStateChanged` to `LOGIN_SCREEN` |
| `bank` | the player opens the bank, a deposit box, or the shared bank | `WidgetLoaded` with group 12, 192, or 724 |
| `session` | the RuneLite client stops | none: the state is only in memory |
| `persisted` | never | the plugin saves it for each account |

- Each counter or variable node has its own state, by the `id` of the node.
  A change to the `id` clears that state.
- A state node changes only on an event, for example "a stack appears". A
  normal run reads the state, but does not change it, because the plugin
  runs a graph again at changes of filters and at ticks.
- `CONNECTION_LOST` is not a logout. If the client then goes to the login
  screen, the state clears.

Saved state, for each account:

```
login screen          account unknown   persisted state: not loaded
RuneScapeProfileChanged(new key)  ──▶  load state/<new key>/*.json
                                        (on the background executor)
RuneScapeProfileChanged(other key) ──▶ save the old account, load the new one
```

- Until the state loads, a `persisted` filter reads an empty state.
- A state change that comes before the load is kept in memory. After the
  load, the plugin applies it to the loaded state, so no drop is lost.
- If `getNewProfile()` is `null`, the plugin saves the state of the old
  account and does not load another.
- The plugin writes on a background executor, not more than one time in a
  short period, and again at `shutDown()`.

### The preview

```
toggle on    ──▶ clientThread.invoke(): copy the item values of each stack
                  from the tracker into a plain list
             ──▶ the Swing thread gets the list
each edit    ──▶ the Swing thread runs the evaluator on the list again
a stack changes ──▶ the client thread sends a new copy, at most once each tick
toggle off   ──▶ the tracker stops sending copies
```

The editor never reads client data. The preview shows the result of the
open graph only, before the other filters run, and with changes that are
not saved. State nodes read a copy of the state, and the preview never
changes the real state.

### The file watcher

```
every 1 s, on a ScheduledExecutorService:
  check order.json the same way as a filter file
  list filters/*.json with Filepath.walk(1)
  for each file: compare getLastModifiedTime() and the size with the last check
  a new file      ──▶ load it, add it at the bottom of the order
  a changed file  ──▶ load it again
  a missing file  ──▶ remove the filter
```

- If a file does not parse, the plugin keeps the last good version and
  shows the error. It loads the file again at the next change.
- When the plugin itself saves a file, it keeps the time of that write, and
  ignores the change at the next check.

### Threads

| Work | Thread |
| --- | --- |
| Read and write filter files and state files | A background executor |
| Parse and check a filter | The same executor |
| Give the finished filter to the tracker | `clientThread.invoke()` |
| Run filters, and read item values | The client thread |
| The editor window and the sidebar | The Swing event dispatch thread |

## Workflows

### The sidebar panel

```
┌───────────────────────────────┐
│ Highlighter                   │
│ [+ New]  [Import]  [Folder]   │
├───────────────────────────────┤
│ ≡ ☑ Clues          stop  [✎]  │
│ ≡ ☑ Runes          pass  [✎]  │
│ ≡ ☐ Junk           stop  [✎]  │
│ ≡ ⚠ Broken         error [✎]  │
└───────────────────────────────┘
  ≡ drag to change the order    ☑ on / off    [✎] open the graph editor
```

- A filter that does not load shows the error on its row. The other
  filters still run.
- A file in `filters/` with no entry in `order.json` goes to the bottom of
  the list, turned on. An entry for a missing file goes away.
- The panel uses a `PluginPanel` and a `NavigationButton`, through
  `ClientToolbar.addNavigation`. `shutDown()` calls `removeNavigation`.

### The graph editor window

The editor opens in its own `JFrame`. The toolbar has the name, the flow
(Pass or Stop), the state scope, "Edit as JSON", and Save. A palette on the
left lists the node types. A panel on the right shows the settings of the
selected node and the preview.

- **Add a node.** Drag a type from the palette, or right-click the canvas.
  The editor gives the node a free `id`: the type name, then `-2`, `-3`,
  and so on.
- **Connect two nodes.** Press on an output port, drag, and release on an
  input port. Ports of the same type light up during the drag. An output
  can feed many inputs. An input takes one wire, so a new wire replaces the
  old one. Drag a wire off an input to disconnect it. Esc cancels.
- **Delete a node.** Right-click the node and choose "Delete node", or
  select it and click "Delete node" in the settings panel, or press Delete.
  The wires of the node go with it. Ctrl+Z puts it back.
- **Save.** The editor sends the graph to the background executor, which
  writes the file. `shutDown()` disposes of each open editor window.

## The build

### The storage tree

```
~/.runelite/plugin-data/highlighter/
  order.json            the order of the filters, and which are on
  filters/
    runes.json          one file for each filter
  state/
    <rsProfileKey>/     one directory for each account
      runes.json        the saved state of a filter, if its scope is "persisted"
```

The state has its own directory, so a write of state does not make the file
watcher load the filter again, and a text edit of a filter cannot lose
state. The plugin needs `internalName = "highlighter"` in
`@PluginDescriptor`.

```json
{
  "format": 1,
  "filters": [
    { "file": "clues.json", "enabled": true },
    { "file": "runes.json", "enabled": true },
    { "file": "junk.json",  "enabled": false }
  ]
}
```

### The filter file

A graph is not a tree, so the JSON holds a list of nodes and a list of
connections. This is a first idea, not an agreed format.

```json
{
  "format": 1,
  "name": "Runes",
  "flow": "pass",
  "stateScope": "logout",
  "nodes": [
    { "id": "name",  "type": "item.name" },
    { "id": "match", "type": "text.wildcard", "pattern": "*rune*" },
    { "id": "qty",   "type": "item.quantity" },
    { "id": "min",   "type": "number", "value": 100 },
    { "id": "big",   "type": "compare.greater" },
    { "id": "both",  "type": "logic.and" },
    { "id": "style", "type": "style.textColour", "colour": "#FF00FF" }
  ],
  "connections": [
    { "from": "name.out",  "to": "match.text" },
    { "from": "qty.out",   "to": "big.left" },
    { "from": "min.out",   "to": "big.right" },
    { "from": "match.out", "to": "both.a" },
    { "from": "big.out",   "to": "both.b" },
    { "from": "both.out",  "to": "style.when" }
  ],
  "layout": { "name": [40, 60], "match": [220, 60] }
}
```

- `format` is the version of the file. A later version of the plugin reads
  old files and writes the new format.
- `id` is unique in the file. `type` can repeat (decision 18).
- A file with no `layout` is valid, and the editor places the nodes.
- An unknown `type` does not stop the load. The plugin keeps the JSON of
  that node, as Watchdog does, and shows an error on it.

### The nodes

Each node has typed inputs and outputs: number, text, boolean, colour.

| Group | Nodes |
| --- | --- |
| Item | name, item ID, unnoted ID, noted, quantity, GE price, High Alchemy price, stack GE value, stack High Alchemy value, ownership match, ticks to despawn |
| Constant | number, text, boolean, colour |
| Compare | equals, not equals, greater than, greater or equal, less than, less or equal |
| Logic | and, or, not |
| Text | wildcard match, regex match, contains, starts with, ends with, equals with no case |
| Math | add, subtract, multiply, divide, minimum, maximum |
| State | counter, variable |
| Style | text colour, text background, border, ground marker, label, hide label, loot beam, icon, sound, notification |
| Menu | menu priority |

The prices need the unnoted ID (see
[notes.md](../ground-items/notes.md)).

### The node ports

| Nodes | `type` | Inputs | Output |
| --- | --- | --- | --- |
| item values | `item.name`, `item.quantity`, `item.id`, `item.unnotedId`, `item.gePrice`, `item.haPrice`, `item.stackGeValue`, `item.stackHaValue` | none | text or number |
| item flags | `item.noted`, `item.ownership` | none | boolean |
| constants | `number`, `text`, `boolean`, each with the setting `value` | none | its type |
| compare | `compare.equals`, `.notEquals`, `.greater`, `.greaterOrEqual`, `.less`, `.lessOrEqual` | `left`, `right`: number | boolean |
| logic | `logic.and`, `logic.or` | `a`, `b`: boolean | boolean |
| logic | `logic.not` | `in`: boolean | boolean |
| text | `text.contains`, `text.startsWith`, `text.endsWith` | `text`, `part`: text | boolean |
| text | `text.equals` | `left`, `right`: text | boolean |
| text | `text.wildcard`, with the setting `pattern` | `text`: text | boolean |
| math | `math.add`, `.subtract`, `.multiply`, `.divide`, `.minimum`, `.maximum` | `left`, `right`: number | number |
| style | `style.*` | `when`: boolean | none |

Each output port is `out`. The rules for a missing value:

- A boolean input with no wire reads `false`. So `logic.not` with no wire
  gives `true`.
- A compare or a text node with a missing value gives `false`.
- A math node with a missing value gives no value. `math.divide` by 0 also
  gives no value, and it drops the remainder of a whole-number divide.
- The text nodes ignore case, as the wildcard node does.
- A stack value is a `long`, so a large stack does not overflow.

The ownership match node:

```json
{ "id": "owner", "type": "item.ownership", "mine": true, "group": true, "anyone": false }
```

| Option | Matches `getOwnership()` |
| --- | --- |
| `mine` | `OWNERSHIP_SELF` |
| `group` | `OWNERSHIP_GROUP` |
| `anyone` | every value |

The style nodes:

| Node | `type` | Settings |
| --- | --- | --- |
| text colour | `style.textColour` | `colour` |
| text background | `style.textBackground` | `colour`, `opacity` |
| border | `style.border` | `colour`, `width` from 1 to 10 |
| ground marker | `style.groundMarker` | `fillColour`, `fillOpacity`, `outlineColour` |
| label | `style.label` | `text` |
| hide label | `style.hideLabel` | `hide`: `"label"`, or `"labelAndBeam"` for the label and the beam |

A colour is text such as `"#FF00FF"`. An opacity is a percent from 0 to
100, because a user who edits the file can read a percent easily.

The style nodes add up: one condition can feed many style nodes.

### Rules for the loader

1. **No cycles.** The loader rejects a graph with a cycle, and the editor
   shows where. So each run has a fixed number of steps.
2. **Type checks at load.** The loader rejects, for example, a connection
   from a text output to a number input. The evaluator then needs no type
   checks while it runs.
3. **Data, not code.** The loader makes node objects from a registry of
   `Supplier` factories. It does not make code, load classes, or use
   reflection (see `AGENTS.md`).
4. **A bad file does not stop the others.** The plugin skips that filter,
   shows the error in the sidebar, and runs the other filters.

### Regular expressions

A regular expression can take a very long time on some input. For example,
`(a+)+b` on a long text of `a` characters needs a number of steps that
doubles with each `a`. A filter runs on the client thread, so one bad
pattern can stop the client.

1. **Compile once.** The loader compiles each pattern when it loads the
   filter. A pattern that does not compile is a load error.
2. **Keep the result.** The node keeps the result for each input text. A
   scene has few different names, so the pattern runs once for each name.
3. **Count the work.** The matcher reads its input through a
   `CharSequence` wrapper that counts each `charAt` call. After a fixed
   number of calls, the wrapper throws. The node returns `false`, and the
   sidebar shows the error.

The wildcard node needs no limit. `*` and `?` become a simple match that
does not go back.

### Menu priority

The menu node changes the order of ground item entries only, with
`MenuEntry.setDeprioritized` as the core plugin does (see
[existing-plugins.md](../ground-items/existing-plugins.md#how-it-changes-the-menu)).
It does not remove an entry, and it does not add one. "Bottom of the list"
puts the entries below "Walk here", so a left click never takes the item.
That a change of order is acceptable is not verified with the hub
reviewers.

### The tracker

The plugin turns each event into plain values, and passes the current
tick, to a class with no RuneLite types:

```
ItemSpawned         ──▶ tracker.spawned(key, itemId, noted, unnotedId, quantity, despawnTick, ownership, tick)
ItemQuantityChanged ──▶ tracker.quantityChanged(key, oldQuantity, newQuantity, tick)
ItemDespawned       ──▶ tracker.despawned(key, tick)
WorldViewUnloaded   ──▶ tracker.worldViewUnloaded(worldViewId, tick)

key = (worldViewId, plane, x, y, stack identity)
```

The names are a first idea, not an agreed interface. An index by world
view, tile, and item ID keeps the search for a stack short. A timer counts
to `despawnTime - 1` for an owned stack (see
[measurements.md](../ground-items/measurements.md#despawn)).

### Parts that tests can reach

Each part has no Swing types and no RuneLite types:

- **The JSON codec.** Read and write a graph. Keep an unknown node. Read an
  old format.
- **The loader.** Reject a cycle, a bad connection, and a missing input.
- **The evaluator.** Give it graphs and the values of one stack, and read
  the result. Check `pass`, `stop`, and two filters that set one property.
- **The state.** Feed events, then read the counters. Clear the state for
  each scope. Feed a change before the account is known, then load the
  state, and check that the change is still there.
- **The regex limit.** Give `(a+)+b` a long input, and check that the node
  returns `false` with an error, in a short time.
- **The tracker.** Feed events and a tick, and read the records.

The editor, the sidebar, and the overlay come after these parts work.

### Before a release

- Remove `GroundItemProbe` and its registration in `HighlighterPlugin`.
- Remove the greeting config and the chat message of the template.
- Add a licence file (BSD 2-Clause, see `AGENTS.md`).
