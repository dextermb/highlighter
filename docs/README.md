# Documentation

This folder is the specification of the Highlighter plugin and of the
RuneLite facts that it depends on. Each page tells what is true today.

The plugin highlights ground items, inventory items, and NPCs with
filters. Each filter is a node graph, kept as a JSON file, that the user
builds in an editor window.

## Find a page

| Page | Read it when you need |
| --- | --- |
| [filters/README.md](./filters/README.md) | How a filter runs, the file format, the nodes, and state. It has its own index. |
| [architecture.md](./architecture.md) | The packages, the threads, the events, and what the plugin does not do. |
| [inventory.md](./inventory.md) | The outline and the label on an item in the inventory, the equipment, or the bank, the place nodes, and the two caches. |
| [npcs.md](./npcs.md) | The NPC nodes, the subject of a run, the tile shapes, Hide NPC, and the NPC tracker. |
| [charges.md](./charges.md) | The charges of an item, the two lists and the name rule, and "Infinity". It has its own index: Barrows wear, charges from game messages, a measurement by a tester, why the name rule, and the charge lists. |
| [editor.md](./editor.md) | The sidebar panel, the editor window, the sound field, the colour field, save and close, and the preview. It has its own index. |
| [templates.md](./templates.md) | Node templates: the template files, `link`, insert, the locks, update, decouple, the tab strip, and the Templates tab. |
| [decisions.md](./decisions.md) | Why the design has its shape, and the options that were rejected. |
| [ground-items/README.md](./ground-items/README.md) | Anything about items on the ground: the API, notes, ownership, measured times, and other plugins. It has its own index. |
| [client-signals.md](./client-signals.md) | Login, world hop, the tick counter, the account key, the account type, or the bank interfaces. |
| [plugin-files.md](./plugin-files.md) | Where the plugin stores files, and how it can find a change that a user makes. |
| [development.md](./development.md) | How to run the tests, the GitHub workflow, the development client, the macOS JVM flag, the logs, or how to measure again. |

## Find a fact by subject

| Subject | Page |
| --- | --- |
| The JSON of a filter, `order.json`, the storage folder, load errors | [filters/format.md](./filters/format.md) |
| Node types, ports, settings, the regex limit | [filters/nodes.md](./filters/nodes.md) |
| `item.gePrice`, `item.ticksToDespawn`, `item.ownership`, `item.ownershipText`, the values of a noted stack | [filters/nodes/item.md](./filters/nodes/item.md) |
| A regex group, text to number, number to text | [filters/nodes/text.md](./filters/nodes/text.md#the-group-of-a-regex-group) |
| `lookup.gePrice`, `lookup.haPrice`, `lookup.tradeable`, `item.tradeable`, `ItemLookup`, the price of another item | [filters/nodes/item-lookup.md](./filters/nodes/item-lookup.md) |
| `ItemManager.getItemPrice`, the price table, no GE price | [filters/nodes/item-lookup.md](./filters/nodes/item-lookup.md#the-facts) |
| The item field, `ItemNames` | [editor/item-field.md](./editor/item-field.md) |
| `item.charges`, `item.chargesText`, `item.canHaveCharges`, `item.canDegrade`, `Charges.of` | [charges.md](./charges.md) |
| Item Charges, Charges Improved, the measurement of the name rule | [charges/name-rule.md](./charges/name-rule.md) |
| Add a missing item, `KnownCharges`, `WikiCharges`, `scripts/wiki-charges.py`, the wiki credit | [charges/lists.md](./charges/lists.md) |
| `BarrowsPiece`, `BarrowsCheck`, `WearState`, `CombatClock`, Barrows wear | [charges/barrows.md](./charges/barrows.md) |
| `ChargedItem`, `ChargeMessage`, `TeleportUse`, the Giantsoul amulet, the Chronicle, Xeric's talisman, `trackMessageCharges`, `trackExperimentalCharges` | [charges/messages.md](./charges/messages.md) |
| `WearLog`, a measurement of moon armour, crystal, or another item that degrades | [charges/measure.md](./charges/measure.md) |
| "No value gives 0", `noValueIsZero`, a node that gives 0 in place of no value | [filters/nodes.md](./filters/nodes.md#no-value-gives-0) |
| And and Or with any number of wires, `LetterPorts`, the free port, a gap in the ports | [filters/nodes.md](./filters/nodes.md#and-and-or) |
| Counters, variables, `stateScope`, saved state | [filters/state.md](./filters/state.md) |
| Move down or up in the menu, mute menu text, menu text colour, the hovered entry | [filters/menu.md](./filters/menu.md) |
| `pass`, `stop`, the order of filters, what the overlay draws | [filters/README.md](./filters/README.md) |
| `inventory.outline`, `inventory.label`, `WidgetItemOverlay`, bank placeholders | [inventory.md](./inventory.md) |
| `item.onGround`, `item.inBank`, `item.inInventory`, `item.equipped`, `Places`, `Place` | [inventory.md](./inventory.md#the-place-of-an-item) |
| Filter groups, a stop in a group | [filters/README.md](./filters/README.md#groups) |
| The group header, the group menu, rename, delete a group | [editor/sidebar.md](./editor/sidebar.md) |
| `StackTracker`, `FilterLibrary`, threads, `shutDown()` | [architecture.md](./architecture.md) |
| `TileItem`, `ItemSpawned`, `ItemDespawned`, `ItemQuantityChanged` | [ground-items/api.md](./ground-items/api.md) |
| `WorldView`, boats, scene loads | [ground-items/api.md](./ground-items/api.md) |
| `GameEventManager.simulateGameEvents` | [ground-items/api.md](./ground-items/api.md#items-that-are-on-the-ground-before-the-plugin-starts) |
| Noted items, `ItemComposition.getNote()` | [ground-items/notes.md](./ground-items/notes.md) |
| `getOwnership()`, `isPrivate()`, the visible time | [ground-items/ownership.md](./ground-items/ownership.md) |
| "Ground items owned by", `groundItemOwnership`, `OwnershipRule` | [ground-items/ownership.md](./ground-items/ownership.md#the-ownership-setting) |
| Who dropped a stack, group member names | [ground-items/ownership.md](./ground-items/ownership.md#who-dropped-a-stack) |
| Despawn times of loot, drops, and world spawns | [ground-items/measurements.md](./ground-items/measurements.md) |
| The core Ground Items plugin, `loot-filters`, Watchdog | [ground-items/existing-plugins.md](./ground-items/existing-plugins.md) |
| Menu entries: move down, sort, never remove | [ground-items/menu.md](./ground-items/menu.md) |
| `setDeprioritized`, `PostMenuSort`, the order of the menu array | [ground-items/menu.md](./ground-items/menu.md#the-api) |
| `GameStateChanged`, `getTickCount()` | [client-signals.md](./client-signals.md) |
| `RuneScapeProfileChanged`, `getRSProfileKey()` | [client-signals.md](./client-signals.md#the-account) |
| Varbit `IRONMAN`, `AccountType` | [client-signals.md](./client-signals.md#the-account-type) |
| `WidgetLoaded` for the bank, deposit box, shared bank | [client-signals.md](./client-signals.md#the-bank) |
| `getPluginDirectory()`, `Filepath`, `WatchService` | [plugin-files.md](./plugin-files.md) |
| The colour field, the colour wheel, `ColourField`, `ColourWheel` | [editor/colour-field.md](./editor/colour-field.md) |
| The sound field, `SoundNames`, Play in the editor | [editor/sound-field.md](./editor/sound-field.md) |
| The sound folders, `SoundFolders`, `SoundTree`, `DBTableID.Synth` | [editor/sound-folders.md](./editor/sound-folders.md) |
| Save, a failed write, the unsaved-changes warning, Delete filter | [editor/file-actions.md](./editor/file-actions.md) |
| `templates/`, `link`, `Instances`, `TemplateLibrary`, `TemplatePublish`, `TabStrip`, `InstanceFrames`, Ctrl+Page Down | [templates.md](./templates.md) |
| `sounds.tsv`, `scripts/sound-names.sh` | [development.md](./development.md#the-sound-names) |
| `npc.name`, `npc.id`, `npc.level`, `npc.match`, `npc.outline`, `npc.tile`, `npc.hide`, `NpcValues` | [npcs.md](./npcs.md#the-nodes) |
| A load error "gives an NPC value", the subject of a run, a stop for an NPC | [npcs.md](./npcs.md#the-subject-of-a-run) |
| `NpcTracker`, `NpcOverlay`, `NpcRead`, `RenderableDrawListener`, `NpcSpawned`, `NpcChanged` | [npcs.md](./npcs.md#the-data-flow) |
| `npc.slayerTask`, `SlayerPluginService`, `@PluginDependency`, varps `SLAYER_COUNT` and `SLAYER_TARGET` | [npcs.md](./npcs.md#the-slayer-task) |
| The NPC field, `NpcNames`, `NpcRows`, `getNpcDefinition` | [editor/npc-field.md](./editor/npc-field.md) |
| `npcs.tsv`, `scripts/npc-names.sh` | [development.md](./development.md#the-npc-names) |
| `./gradlew test`, the GitHub workflow, `./gradlew run`, `client.log`, a new measurement | [development.md](./development.md) |

## The labels

Each statement about RuneLite or the game has one of these labels:

- **API**: the class signature or the Javadoc states it.
- **Source**: the RuneLite client source or bytecode shows it.
- **Measured**: a log from the game shows it (see
  [ground-items/measurements.md](./ground-items/measurements.md) and
  [client-signals.md](./client-signals.md)).
- **Not verified**: an inference. Test it in the game before you use it.

A statement about the plugin itself has no label. The code and the tests
are its source.

The facts come from `runelite-api` and `client` 1.13.10, from the RuneLite
source, and from a test in the game on 2026-12-20.

## Rules for these pages

- One page for each subject. A new page goes into the index of its folder
  in the same change.
- No page may pass 300 lines. Split a page near 250 lines into a folder
  of the same name. The page keeps its path and becomes the index of the
  folder, so each link to it stays correct.
- When a change makes a statement wrong, fix the statement in that change.
