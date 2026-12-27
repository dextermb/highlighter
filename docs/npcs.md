# NPCs

A filter can style an NPC, as it styles a ground stack and an inventory
item. This page tells what the NPC nodes do, how a run for an NPC works,
and what the plugin reads from RuneLite. The NPC field of the editor is in
[editor/npc-field.md](./editor/npc-field.md).

## The nodes

| Node | `type` | Settings | Output |
| --- | --- | --- | --- |
| NPC name | `npc.name` | none | text |
| NPC id | `npc.id` | none | number |
| NPC level | `npc.level` | `noValueIsZero` | number |
| NPC size | `npc.size` | none | number |
| Follower | `npc.follower` | none | boolean |
| Dead | `npc.dead` | none | boolean |
| Slayer task | `npc.slayerTask` | none | boolean |
| Match NPC | `npc.match` | `npc`, a whole number (default 3106, `NpcID.MAN`) | boolean |
| NPC outline | `npc.outline` | `colour`, `width` 1 to 10, `feather` 0 to 4 | none |
| NPC tile | `npc.tile` | `shape`, `outlineColour`, `fillColour`, `fillOpacity` 0 to 100, `width` 1 to 10 | none |
| Hide NPC | `npc.hide` | none | none |

Each style node has the input `when` (boolean). The palette shows the
value nodes under "NPC", after "Item lookup", and the style nodes under
"NPC style", after "Inventory".

```json
{ "id": "boss", "type": "npc.match", "npc": 8061 }
{ "id": "ring", "type": "npc.tile", "shape": "trueTile", "outlineColour": "#FFFF00",
  "fillColour": "#FFFF00", "fillOpacity": 20, "width": 2 }
```

- `npc.name` gives the name with its colour tags removed
  (`Text.removeTags`). An NPC with no name, or with the name `null`,
  gives no value.
- `npc.level` gives no value for level 0, so "At most 10" does not match
  a banker. Tick "No value gives 0" to get 0 (see
  [filters/nodes.md](./filters/nodes.md#no-value-gives-0)).
- `npc.size` gives the tiles on one side, from the composition of the
  current form.
- `npc.follower` is `true` for a pet or a follower (`isFollower()`).
- `npc.dead` is `true` for an NPC that dies now (`isDead()`).
- `npc.slayerTask` is `true` for an NPC that the current slayer task
  covers (see [The slayer task](#the-slayer-task)).
- `npc.match` gives `true` when the id of the NPC is the chosen id. To match
  each form of a name, wire "NPC name" into "Wildcard match". To match
  two ids, use two "Match NPC" nodes and "Or".
- The defaults of a new style node are colour `#FFFF00`, width 2,
  feather 0, shape `tile`, and fill opacity 20.

## The subject of a run

Each run of a graph has a subject: an item or an NPC. One graph can hold
item chains and NPC chains.

- An item node gives no value in an NPC run. An NPC node gives no value
  in an item run.
- A style node acts only in a run of its subject. In an NPC run, the
  ground styles, the inventory styles, and the menu nodes do nothing, and
  they are not a match. In an item run, the NPC styles do nothing.
- So a `stop` filter stops its group only for the subject that it
  matched (see [filters/README.md](./filters/README.md#the-order-of-filters)).
  A "Yes / no" constant into "Text colour" with `stop` does not stop the
  NPC chains below it.

The loader checks the subject. It follows each style node back through
its wires. An NPC node that feeds an item style is a load error, and so
is an item node or a place node that feeds an NPC style:

```
Node 'name' gives an NPC value, but node 'colour' styles an item
Node 'ground' gives an item value, but node 'outline' styles an NPC
```

The constants, compare, logic, text, math, state, and item lookup nodes
have no subject, so they can feed both kinds of style.

## The tile shapes

| `shape` | The tiles | The place |
| --- | --- | --- |
| `tile` | size × size | `npc.getLocalLocation()`, which moves with the model |
| `trueTile` | size × size | `npc.getWorldLocation()`, moved to the centre of the area |
| `southWestTile` | 1 | the south-west tile of the `tile` area |
| `southWestTrueTile` | 1 | `npc.getWorldLocation()` |

`NpcTileArea.of` gives the centre and the size of each shape, from the two
local points. The move to the centre is `(size - 1) × 128 / 2` on each
axis. `Perspective.getCanvasTileAreaPoly` then gives the polygon. The fill
colour has the alpha of `fillOpacity`.

## Hide NPC

Hide NPC stops the game from drawing the model. The outline and the tile
of a hidden NPC still draw, so a filter can hide a large pet and keep its
tile.

The plugin adds a `Hooks.RenderableDrawListener` in `startUp()`, and
removes it in `shutDown()`. The listener runs for each renderable in each
frame. For an `NPC`, it returns `false` when the NPC is in the hidden set
of the tracker. So each call is one set lookup. It returns `false` for
both values of `drawingUI`.

## The slayer task

`npc.slayerTask` asks the core Slayer plugin of RuneLite. The plugin has
`@PluginDependency(SlayerPlugin.class)`, and gets `SlayerPluginService`
from the public module of the Slayer plugin. `NpcRead.values` sets the
flag when `getTargets()` holds the NPC.

- The core Slayer plugin must be on. With it off, the node gives `false`
  for each NPC.
- The Slayer plugin decides which NPCs the task covers, with its own list
  of task names and NPC names. This plugin copies no part of that list.
- The tick reads each NPC again, so a new task, a task that ends, and the
  order of `NpcSpawned` between the two plugins all settle within one
  tick.

The facts, from `client` 1.13.10:

- **Source:** the task comes from the server in varps, not from a chat
  message. `SlayerPlugin.updateTask()` reads `VarPlayerID.SLAYER_COUNT`
  (394) and `VarPlayerID.SLAYER_TARGET` (395), and the name of the
  creature from a game DB table. `onVarbitChanged` calls it again for
  each change of these varps and of some varbits. The plugin does not
  read the "Check" message of the Enchanted gem or the Slayer helmet.
- **Source:** a target is an NPC whose name matches the task, and that
  has an attack action.
- **Source:** `SlayerPlugin.getPublicModule()` binds `SlayerPluginService`,
  and `PluginManager.instantiate` gives the public module of each
  `@PluginDependency` to the plugin that names it.
- **Not verified:** the server sends varps 394 and 395 at login, so the
  task is known with no "Check".
- **Not verified:** `getTargets()` is empty when the user turns the core
  Slayer plugin off.
- **Not verified:** the plugin hub accepts `@PluginDependency` on a core
  plugin.

## The data flow

```
NpcSpawned        ──▶ NpcRead.values(npc, onTask) ──▶ npcs.spawned(npc, worldViewId, values)
NpcChanged        ──▶ NpcRead.values(npc, onTask) ──▶ npcs.changed(npc, values)
NpcDespawned      ──▶ npcs.despawned(npc)
WorldViewUnloaded ──▶ npcs.worldViewUnloaded(worldViewId)
GameTick          ──▶ npcs.tick(npcValues)        reads each NPC again, then runs the filters
GameStateChanged  ──▶ LOGIN_SCREEN or HOPPING: npcs.clear()
filters change    ──▶ npcs.groupsChanged(groups)

NpcTracker ──▶ engine.applyGroups(groups, npcValues)
           ──▶ keeps a Display for each styled NPC, and the set of hidden NPCs
NpcOverlay ──▶ for each styled NPC: the tile, then the outline
```

- `NpcTracker` runs on the client thread only, as `StackTracker` does. The
  key of an NPC is its `NPC` object.
- `NpcRead.values` reads the id, the name, the combat level, the size,
  the follower flag, and the dead flag. The plugin gives it the slayer
  task flag, `slayer.getTargets().contains(npc)`. It reads the composition of the
  current form (`getTransformedComposition()`), or the base composition
  when there is no current form.
- The tick reads the values of each NPC again. It catches `isDead()`,
  which changes with no event, a form that changes with a varbit, and a
  counter or a variable that changes.
- `styled()` holds only the NPCs with an outline or a tile. So the
  overlay does not go over the whole scene.
- `NpcOverlay` is on `OverlayLayer.ABOVE_SCENE`. It draws the outline
  with `ModelOutlineRenderer.drawOutline(npc, width, colour, feather)`.
- An NPC does not call `appeared`. So an NPC does not change a counter or
  a variable, and it plays no sound and sends no notification. An NPC run
  reads the state, as an inventory run does.
- The preview gets a copy of the values of the NPCs of the scene, made on
  the client thread (see [editor/preview.md](./editor/preview.md)).

## The RuneLite facts

From `runelite-api` and `client` 1.13.10:

- **API:** `NPC` has `getId()`, `getName()`, `getCombatLevel()`,
  `getComposition()`, and `getTransformedComposition()`. `Actor` has
  `getWorldView()`, `getLocalLocation()`, `getWorldLocation()`, and
  `isDead()`.
- **API:** `NPCComposition` has `getSize()`, `isFollower()`,
  `getName()`, and `getCombatLevel()`.
- **API:** `NpcChanged` gives the NPC and the old composition.
- **Source:** `GameEventManager.simulateGameEvents` posts `NpcSpawned` for
  each NPC of each world view. So the NPCs that are in the scene before
  the plugin starts appear too.
- **API:** `Hooks.RenderableDrawListener.draw(Renderable, boolean)` gives
  `false` to stop a draw.
- **API:** `ModelOutlineRenderer.drawOutline(Actor, int, Color, int)`.
- **API:** `NpcID` has 17,005 constants, from 0 to 17004.

These are not verified. Test them in the game before you depend on them:

- A hidden NPC has no menu entry, and the user cannot click it.
- `NpcChanged` comes when an NPC changes its form with a varbit, or only
  the tick run catches it.
- `npc.getId()` gives the id of the current form of a multi-form NPC.
- `NpcDespawned` comes for each NPC at a scene load, or the tracker
  needs `WorldViewUnloaded` as it does for items.
- An NPC on a boat is in the `WorldView` of the boat, and its tile draws
  in the correct place.
- The frame time with 50 outlined NPCs in one scene.
- The four tile shapes draw on the correct tiles for an NPC of size 1,
  2, and 5.
- `npc.dead` is `true` from the death animation until the despawn.

## What is not built

- The target of an NPC (`getInteracting`), its animation, its health, and
  its projectiles. Each can show a boss mechanic, an attack timer, or the
  player that an NPC attacks, which the hub rules in `AGENTS.md` forbid.
- Menu nodes for NPCs. The menu nodes act on ground item entries only.
- A name above the NPC, the hull, the clickbox, and a minimap dot.
- A list of ids in "Match NPC". It holds one id.

The reasons for these choices are in
[decisions/npcs.md](./decisions/npcs.md).
