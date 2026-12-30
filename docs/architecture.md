# Architecture

This page tells how the parts of the plugin connect, and which thread runs
each part. The filters themselves are in [filters/README.md](./filters/README.md).

## The packages

| Package | Holds | RuneLite or Swing types |
| --- | --- | --- |
| `filter` | The loader, the nodes, the engine, `Display`, the state | none |
| `tracker` | `StackTracker`, `TrackedStack`, `Despawn`, `Alerts`, `InventoryStyles`, `NpcTracker` | none |
| `library` | `FilterLibrary`, `FileStore`, `order.json`, `StateFiles`, `TemplateLibrary`, `TemplatePublish`, the sidebar rows | none |
| `template` | `Instances`, `TemplateLoader`, `TemplateUpdates`: the node templates on a JSON object (see [templates.md](./templates.md)) | none |
| `editor` | `Graph`, `Preview`, `GraphCheck`, `TabStrip`, `InstanceFrames`, the words for types and scopes, and the Swing window | Swing, and `ColorScheme` through `ui` |
| `ui` | `Theme` (the colours), `Icons`, `Switch`, `WrapLayout` for the sidebar and the editor | Swing and `ColorScheme` |
| `sound` | `SoundNames`: the name of each sound ID, and the search | none |
| `item` | `ItemNames`: the name of each item of the price table, and the search | none |
| `npc` | `NpcNames`: the gameval name, the name, and the level of each NPC, and the search | none |
| root | `HighlighterPlugin`, `HighlighterConfig`, the three overlays, `NpcRead`, `NpcTileArea`, `OutlineCache`, the beams, the panel and `PanelActions`, `FilepathStore`, `PluginItemLookup`, `Places`, `WearLog`, and the menu helpers `MenuHover`, `MenuOrder`, and `MenuText` | yes |

The packages `filter`, `tracker`, `library`, `template`, `sound`, `item`, and `npc`, and the
model classes of `editor`, have unit tests. Each takes its boundaries as
parameters: the tracker gets the key and the location as type parameters,
and the library gets a `FileStore`. The tests use `MemoryStore` for the
files.

In the root package, `OutlineCache`, `Places`, `MenuHover`, `MenuOrder`,
`MenuText`, `NpcRead`, and `NpcTileArea` have unit tests. `OutlineCache`
takes its loader as a parameter, and the others take plain values. The Swing classes and the
rest of the root package have no unit tests, and only a test in the game
can check them. `HighlighterPluginTest` is not a unit test. It starts the
development client (see [development.md](./development.md)).

## Threads

| Work | Thread |
| --- | --- |
| Read and write filter files, template files, `order.json`, and state files | one background executor |
| Load and check a filter | the same executor |
| Give the filters to the tracker, and run them | the client thread, through `clientThread.invoke()` |
| Each event, and each tick | the client thread |
| The sidebar, the editor, and the preview | the Swing event dispatch thread |
| Play in the editor | the client thread, through `clientThread.invoke()` |
| An item lookup value (`PluginItemLookup`) | the client thread. The preview gets a copy, `ItemLookup.snapshot`, made on the client thread |
| The names of the item field, `ItemNames` | the Swing thread, from `ItemManager.search`. The name of a typed ID comes from the client thread |
| The names of the NPC field, `NpcNames` | the Swing thread, from `npcs.tsv`. The client names come from the client thread, 1,000 for each frame (see [editor/npc-field.md](./editor/npc-field.md#the-names)) |
| The hide of an NPC, the NPC overlay | the client thread, from the sets that `NpcTracker` keeps |

- `FilterLibrary`, `TemplateLibrary`, and `TemplatePublish` run on the
  executor only, so they have no locks. Each sidebar action and each
  template action goes to the executor too.
- `StackTracker`, `NpcTracker`, and `FilterStates` run on the client
  thread only.
- A filter delete goes to the client thread first, to remove the state
  from memory, then to the executor, to delete the files (see
  [editor/file-actions.md](./editor/file-actions.md#delete-filter)).
- After each change of the library, `publish()` sends a `GroupRow` for
  each group to the panel on the Swing thread, and the enabled filters of
  each group (`FilterLibrary.enabledGroups()`) to the tracker on the
  client thread, through `StackTracker.groupsChanged`,
  `NpcTracker.groupsChanged`, and `InventoryStyles.setGroups`.
- The first editor window reads `sounds.tsv` from the plugin jar, on the
  Swing thread. The plugin keeps the names after that. The file is in the
  jar, not on the disk, so the read does not go through `Filepath`.
- `shutDown()` cancels the poll and the periodic save, sends a last save to
  the executor, then calls `shutdown()`. It does not call `shutdownNow()`,
  so that the last save ends. It does not wait.

## The events

The plugin turns each event into plain values for the tracker. The key of
a stack is its `TileItem`, and its location is its `Tile`.

```
ItemSpawned          ──▶ tracker.spawned(item, worldViewId, tile, values, despawnTick, tick)
ItemQuantityChanged  ──▶ tracker.quantityChanged(item, newQuantity)
ItemDespawned        ──▶ tracker.despawned(item)
WorldViewUnloaded    ──▶ tracker.worldViewUnloaded(worldViewId)
GameTick             ──▶ tracker.tick(tickCount), npcs.tick(NpcRead::values), inventoryStyles.clear()
GameStateChanged     ──▶ LOGIN_SCREEN: clear logout state, run the filters again
                         LOGIN_SCREEN or HOPPING: npcs.clear()
NpcSpawned, NpcChanged, NpcDespawned ──▶ npcs (see npcs.md)
WidgetLoaded         ──▶ a bank group: clear bank state, run the filters again
RuneScapeProfileChanged ──▶ save the old account, load the new one
ConfigChanged        ──▶ groundItemOwnership: tracker.setOwnershipRule(rule), Beams.update
MenuEntryAdded       ──▶ a ground item entry of a stack with "move down": move it down
PostMenuSort         ──▶ menu closed: sort each run of item entries by the priority of its stack
MenuOpened           ──▶ keep each ground item entry of a stack with a menu text colour
BeforeRender         ──▶ menu open: colour each kept entry that the mouse does not hover
```

- `startUp()` calls `GameEventManager.simulateGameEvents`, so the stacks
  that are on the ground before the plugin starts appear too (see
  [api.md](./ground-items/api.md#items-that-are-on-the-ground-before-the-plugin-starts)).
- `WorldViewUnloaded` removes the stacks of that world view, because a
  scene load does not send `ItemDespawned` (see
  [api.md](./ground-items/api.md)).
- The tracker keeps one record for each `TileItem`, not one for each tile
  and item ID as the core plugin does, because a filter reads each stack
  on its own.
- The tracker counts time in ticks only. `Despawn.tick` gives the tick of
  the despawn, or `NO_TIMER` when the despawn time is not in the future.
- Each `TrackedStack` keeps `firstTick`, the tick when the tracker first
  saw it. `StackTracker.ticksLeft(stack)` gives the ticks before the
  despawn, or `null` with no timer. The despawn countdown uses both (see
  [filters/nodes/style.md](./filters/nodes/style.md#the-despawn-countdown)).
- After each event, `Beams.update` makes or removes the loot beams.
- The NPC events, the draw listener that hides an NPC, and
  `NpcOverlay` are in [npcs.md](./npcs.md#the-data-flow).

## The result once, at each change

A filter runs when a stack changes, not in the overlay. The tracker keeps
the `Display` of each stack, and the overlay only draws it. `loot-filters`
works the same way. The inventory overlay asks `InventoryStyles`, which
runs the filters once for each item ID and quantity in a tick (see
[inventory.md](./inventory.md#the-two-caches)).

The tracker gives each sound and notification through `Alerts`, once for
each stack. The plugin plays the sound with
`client.playSoundEffect(id, volume)`, and sends the notification through
`Notifier`.

## The files

`FilepathStore` is the `FileStore` over `getPluginDirectory()`. All file
I/O goes through `Filepath`, as `AGENTS.md` asks. The folder and the file
formats are in [filters/format.md](./filters/format.md).

## What the plugin does not do

These were considered and are not built:

- The preview shows only in the editor, not on the stacks in the game.
- `anyone` in `item.ownership` also matches a world spawn. "Another
  player's drop only" needs `item.ownershipText` and `text.equals`. There
  is no "can I take it" option.
- The plugin does not name the player who dropped a stack.
- The tracker forgets a stack when its scene unloads. It keeps no history,
  and it does not show stacks out of range.
- The sidebar shows the load errors of a filter, but not its runtime
  errors, such as a regular expression that stopped.
- Not verified: that the editor window works on each platform that
  RuneLite supports, and with the client in full screen.
