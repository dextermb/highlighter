# NPC highlights

**Status:** in progress. Phases 1, 2, and 3 are built. Decisions 1 and 2 are settled with the
user (2026-12-27). The user asked for the NPC search of decisions 15 to
19 on the same day. The other decisions are proposals. The open questions
are below. No code exists yet.

The design of the editor and of each node is on the canvas
"Highlighter node graph: ground, inventory, and NPC"
(https://claude.ai/artifact/Rm2y213ezLCXVgLWnWowrK).

## The goal

A filter can style an NPC, as it styles a ground stack and an inventory
item today. The user builds the condition with the nodes that exist, and
with four new value nodes: `npc.name`, `npc.id`, `npc.level`, and
`npc.is`. "Is NPC" (`npc.is`) holds one NPC id, which the user chooses
with a search field, as for a sound. Three new style nodes act on an NPC
that matches:

- **NPC outline** draws an outline around the model.
- **NPC tile** draws the tiles under the NPC.
- **Hide NPC** stops the game from drawing the model of the NPC.

Three more value nodes give the size, the follower flag, and the dead
flag: `npc.size`, `npc.follower`, and `npc.dead`.

## What other plugins do

**Better NPC Highlight** (hub, `riktenx/better-npc-highlight`, commit
`a6d940e`), read on 2026-12-27:

- Nine styles, each with a list of names and a list of IDs: tile, true
  tile, south-west tile, south-west true tile, hull, area, outline,
  clickbox, and a minimap dot. Names use `WildcardMatcher`.
- Settings for each style: colour, fill colour, width, anti-aliasing,
  and a "rave" colour cycle. A tile has the line types regular, dashed,
  and corners.
- Outline: `modelOutlineRenderer.drawOutline(npc, width, colour, feather)`.
- Tile: `Perspective.getCanvasTileAreaPoly(client, npc.getLocalLocation(), size)`.
  The size is `npc.getTransformedComposition().getSize()`.
- True tile: `LocalPoint.fromWorld(client, npc.getWorldLocation())`,
  moved by `size * 128 / 2 - 64` on each axis to the centre of the area.
- Hide: `hooks.registerRenderableDrawListener(listener)`. The listener
  returns `false` for an `NPC` whose ID or lower-case name is in the hide
  lists.
- Events: `NpcSpawned`, `NpcDespawned`, `NpcChanged` (removes and adds the
  NPC again), `GameTick`, `GameStateChanged` (clears at `LOGIN_SCREEN` and
  `HOPPING`), and `MenuEntryAdded` (menu name colours, and Tag-NPC).
- Other features: an option to ignore dead NPCs (`npc.isDead()`), respawn
  timers, the name above the NPC, the slayer task, and menu name colours.

The core **NPC Indicators** and **Entity Hider** plugins do the same
things with config lists. So the hub accepts an NPC outline, a tile, and a
hide by name.

## RuneLite facts

From `runelite-api` and `client` 1.13.10 (Source or API):

- `NPC`: `getId()`, `getName()`, `getCombatLevel()`, `getIndex()`,
  `getComposition()`, `getTransformedComposition()`.
- `NPCComposition`: `getSize()`, `isFollower()`, `getActions()`,
  `isInteractible()`, `getCombatLevel()`.
- `NpcChanged` gives the NPC and the old composition.
- `GameEventManager.simulateGameEvents` posts `NpcSpawned` for each NPC of
  each world view (Source). So the NPCs that are in the scene before the
  plugin starts appear too, as the ground items do.
- `Hooks.RenderableDrawListener.draw(Renderable, boolean drawingUI)` gives
  `false` to stop a draw. `Hooks.registerRenderableDrawListener` and
  `unregisterRenderableDrawListener` add and remove it.
- `ModelOutlineRenderer.drawOutline(Actor, int width, Color, int feather)`.

## Decisions

1. **One graph for items and NPCs** (settled). A filter can hold item
   chains and NPC chains, as ground and inventory share one graph today.
   Rejected: a subject for each filter. It gives a shorter palette, but
   one idea, such as "Vorkath and its drops", then needs two filters.
2. **The editor copies the real editor** (settled). The canvas uses the
   colours of `Theme` and `GraphCanvas`.
3. **Each run has a subject: an item or an NPC.** `Evaluation` holds
   `ItemValues` or `NpcValues`. An item node in an NPC run gives no
   value, and an NPC node in an item run gives no value.
4. **A style node acts only in a run of its subject.** In an NPC run, the
   ground and inventory style nodes and the menu nodes do nothing, and
   they are not a match. In an item run, the NPC style nodes do nothing.
   So a `stop` filter stops its group only for the subject that it
   matched. Without this rule, a "Yes / no" constant into "Text colour"
   would match each NPC and stop its group.
5. **The subject check is a load error.** The loader follows each style
   node back through its wires. An NPC value node that feeds an item style
   node gives an error, and so does an item or place node that feeds an
   NPC style node. The error names both nodes: `Node 'name' gives an NPC
   value, but node 'colour' styles an item.` The shared nodes (constants,
   compare, logic, text, math, state, and item lookup) can feed both.
   Rejected: a warning only. A wire that can never match is a mistake.
6. **The type ids.** The values are `npc.name`, `npc.id`, and
   `npc.level`, as the user asked, and `npc.size`, `npc.follower`,
   `npc.dead`, and `npc.is` (decisions 15 and 23). The styles are `npc.outline`,
   `npc.tile`, and `npc.hide`. The palette puts a node with no output
   under "NPC style". Rejected: `npcStyle.*`. It is long, and the
   inventory nodes already show that a style can share a prefix with its
   subject.
7. **`npc.name` removes the colour tags,** with `Text.removeTags`, as
   NPC Indicators and Better NPC Highlight do. An NPC with no name gives
   no value.
8. **`npc.level` gives no value for level 0,** and has the setting
   `noValueIsZero`. So "At most 10" does not match a banker. A user who
   wants 0 ticks the box.
9. **The style fields go on `Display`,** as the inventory fields do:
   `npcOutline` (`NpcOutline`: colour, width, feather), `npcTile`
   (`NpcTile`: shape, outline colour, fill colour, fill opacity, width),
   and `npcHidden`. The item overlays ignore them.
10. **No skip of a filter is needed.** A style node of the other subject
    returns before it reads an input, so the run does no work for it.
    Rejected: a set of subjects for each filter, which the engine reads to
    skip it. It adds state for no gain.
11. **The tracker keeps the result of each NPC,** as `StackTracker` does
    for a stack. The overlay only draws it. The filters run again for an
    NPC at `NpcSpawned`, at `NpcChanged`, at each change of the filters,
    and at each tick. The tick covers a counter or a variable that
    changes, and an NPC that changes its form with a varbit.
12. **The hide is a set lookup.** The draw listener runs for each
    renderable in each frame. It reads a set of the hidden NPCs that the
    tracker keeps, so each call is one lookup. The listener returns
    `false` for both values of `drawingUI`.
13. **An NPC does not call `appeared`** in this phase. So an NPC does not
    change a counter or a variable, and it plays no sound and sends no
    notification. An NPC run reads the state, as an inventory run does.
14. **No menu nodes for NPCs** in this phase. The menu nodes act on
    ground item entries only, as today.
15. **"Is NPC" holds one id.** `npc.is` has the setting `npc`, a whole
    number, and gives `true` when the id of the NPC is that number. It is
    an NPC value node for the subject check. The default is
    `NpcID.MAN` (3106). The file holds the number only:
    `{ "id": "boss", "type": "npc.is", "npc": 8061 }`. To match each form
    of a name, the user wires "NPC name" into "Wildcard match". Rejected:
    an "NPC" constant that gives a number for "Equals". It needs three
    nodes for one test.
16. **The NPC field copies the item field.** The setting `npc` shows a
    search field, not a number field. Text searches the names, then
    digits search the ids, 500 rows at most, in the order of
    `ItemNames.search`. Digits with no match get a row at the top, so the
    user can choose any id. ↑, ↓, Enter, and Esc work as in the sound
    field. It is a popover, as the sound field is, not a dialog.
17. **The NPCs near the player come first.** The list starts with a group
    "In the scene": each NPC that the tracker holds now, with one row for
    each id. Then the group "All NPCs". The game has 60 ids with a goblin
    name, so the scene is the fast way to choose the form in front of the
    player.
18. **The gameval names come from `npcs.tsv` in the plugin jar**
    (settled). The file holds one line for each constant of
    `net.runelite.api.gameval.NpcID`: the id, a tab, and the name of the
    constant, such as `VORKATH_SLEEPING`. `scripts/npc-names.sh` makes it
    with `javap`, as `scripts/sound-names.sh` makes `sounds.tsv`. `NpcID`
    has 17,005 constants, from 0 to 17004. `NpcNames` reads the file once,
    on the Swing thread. The plugin does not use reflection.
19. **The names and the levels come from the client** (settled).
    `client.getNpcDefinition(id)` gives the name and the combat level of
    each id in `npcs.tsv`, on the client thread. The plugin reads them the
    first time that an NPC field opens, in batches of 1,000 ids for each
    `clientThread.invoke()`, so no frame stops for long. It keeps them for
    the session. Until the names come, a row shows the gameval name only.
    An id whose name is `null` or empty is not in the list, but the user
    can still type it.
20. **RuneLite data only, and no list from another plugin** (settled).
    The user said on 2026-12-27: use the data that RuneLite gives, and do
    not copy the source code or the entity lists of another plugin.
    Rejected: the wiki API and MOID (`chisel.weirdgloop.org/moid/`). Both
    have the names, but RuneLite gives the same data with no web request.
    MOID also states no licence.
    A row of the field shows the name, the level, the gameval name, and
    the id. The gameval name tells two forms with one name apart.
21. **Hide NPC stops the model only** (settled). The outline and the tile
    of a hidden NPC still draw. So a filter can hide a large pet and keep
    its tile.
22. **One tile node with four shapes** (settled). `npc.tile` has the
    setting `shape`: `tile`, `trueTile`, `southWestTile`, or
    `southWestTrueTile`. The default is `tile`.

    | `shape` | The tiles | The place |
    | --- | --- | --- |
    | `tile` | size × size | `npc.getLocalLocation()`, which moves with the model |
    | `trueTile` | size × size | `npc.getWorldLocation()`, moved to the centre of the area |
    | `southWestTile` | 1 | the south-west tile of the `tile` area |
    | `southWestTrueTile` | 1 | `npc.getWorldLocation()` |

23. **Three more value nodes** (settled). `npc.size` (number, the tiles
    on one side, from `getTransformedComposition().getSize()`),
    `npc.follower` (boolean, from `isFollower()`), and `npc.dead`
    (boolean, from `npc.isDead()`). `isDead()` changes with no event, so
    the tick run of decision 11 catches it.
24. **"Is NPC" holds one id** for now (settled). A list can come later.
25. **Nodes that are not built,** because of the hub rules in
    `AGENTS.md`: the target of an NPC (`getInteracting`), its animation,
    its health, and its projectiles. Each can show a boss mechanic, an
    attack timer, or the player that an NPC attacks.

## Open questions

1. **More style nodes later?** Candidates: a name above the NPC, the
   hull, the clickbox, a minimap dot, a menu text colour for the NPC, and
   a sound or a notification at a spawn. Each needs its own check against
   the hub rules.
2. **The defaults of the style nodes.** The proposal copies the other
   style nodes: colour `#FFFF00`, outline width 2, feather 0, tile width
   2, and fill opacity 20.

## Resolved on 2026-12-27

- Hide NPC stops the model only (decision 21).
- One tile node, with the south-west shapes too (decision 22).
- `npc.size`, `npc.follower`, and `npc.dead` are in phase 1 (decision 23).
- "Is NPC" holds one id for now (decision 24).
- `npcs.tsv` holds the gameval names, from `NpcID`, and the client gives
  the names and the levels (decisions 18 to 20).

## Data flow

```
NpcSpawned   ──▶ NpcValues.of(id, name, level) ──▶ npcTracker.spawned(npc, values)
NpcChanged   ──▶ NpcValues.of(...)             ──▶ npcTracker.changed(npc, values)
NpcDespawned ──▶ npcTracker.despawned(npc)
WorldViewUnloaded ──▶ npcTracker.worldViewUnloaded(worldViewId)
GameTick     ──▶ npcTracker.tick()             runs the filters for each NPC again
filters change ──▶ npcTracker.groupsChanged(groups)

npcTracker   ──▶ engine.applyGroups(groups, npcValues) ──▶ keeps a Display for each NPC
             ──▶ keeps the set of styled NPCs, and the set of hidden NPCs

NpcOverlay   ──▶ for each styled NPC: draw the outline, then the tile
draw listener ──▶ hidden.contains(npc) ? false : true
```

- The tracker runs on the client thread only, as `StackTracker` does.
- The overlay goes over the styled NPCs only, not over the scene.
- The preview gets a copy of the `NpcValues` of the scene, made on the
  client thread, as it gets the stacks today.

## Workflows

1. The user adds "NPC name" and "Wildcard match" with `goblin*`, then
   wires them into "NPC outline".
2. The preview lists each NPC of the scene after the stacks and the
   inventory items, for example "Goblin, level 5 (NPC)", with the styles
   that the filter gives it.
3. If the user wires "NPC name" into "Text colour", the status line shows
   the load error of decision 5. Save still writes the file, as for each
   load error today.
4. After a save, the poll loads the filter, and each NPC in the scene
   shows the new style at once.

## The build

Each step goes test first (see the `tdd` rule). The seams are the public
calls below.

**Phase 1: the filter package (unit tests only).**

- `NpcValues` (package `filter`): `id`, `name`, `level`.
- `Nodes`: the six node types, their settings, and the range checks.
- `Evaluation` and `Filter`: the subject of the run, and decisions 3
  and 4.
- `FilterLoader.load(json)`: the subject check, and the setting errors.
- `FilterEngine.applyGroups(groups, NpcValues)` and
  `FilterEngine.apply(filters, NpcValues)` give a `Display`.
- Tests: `FilterLoaderTest`, `FilterEngineTest`, `NodeCatalogTest`,
  `NodeTableTest`, `NoValueIsZeroTest`.

**Phase 2: the tracker and the game (unit tests and a game test).**

- `NpcTracker<K>` (package `tracker`): `spawned`, `changed`, `despawned`,
  `worldViewUnloaded`, `tick`, `groupsChanged`, `display(key)`,
  `styled()`, and `isHidden(key)`. Tests use `String` keys.
- A pure helper in the root package that makes `NpcValues` from the plain
  values of an NPC: the tag removal, and level 0. It has unit tests.
- `HighlighterPlugin`: the four events, the draw listener in `startUp()`,
  and its removal in `shutDown()`.
- `NpcOverlay` (root package): `Layer.ABOVE_SCENE`, the outline with
  `ModelOutlineRenderer`, the tile with `Perspective.getCanvasTileAreaPoly`.

**Phase 3: the editor (unit tests).**

- `NodeLabels`: the names, and the headings "NPC" after "Item lookup"
  (so that the two item headings stay together) and "NPC style" after
  "Inventory". Test: `NodeLabelsTest`.
- `GraphCanvas`: the heading colours.
- `Preview`: the NPC lines. Test: `PreviewTest`.
- `NpcNames` (new package `npc`): the names, the scene group, and
  `search(text)`. It takes plain lists, so `NpcNamesTest` reaches it.
- `NpcField` (package `editor`): the popover, copied from `ItemField`.
- `EditorWindow.NpcSource`: the NPCs of the scene, and the names and
  levels in batches, from the client thread.
- `scripts/npc-names.sh` and `npcs.tsv` (decision 18).
  `NpcNamesTest` checks the file against some constants of `NpcID`, as
  `SoundNamesTest` does. `docs/development.md` tells how to make the file
  again for a new RuneLite version.

**Phase 4: the documents.** A new `docs/npcs.md`, the node table in
`docs/filters/nodes.md`, `docs/filters/README.md`,
`docs/architecture.md`, the next decisions in a new
`docs/decisions/npcs.md`, and the index in `docs/README.md`. Then this
plan holds only what is still ahead, or goes.

## Test in the game

These are Not verified. The user tests each one after phase 2:

- A hidden NPC has no menu entry, and the user cannot click it.
- `NpcChanged` comes when an NPC changes its form with a varbit, or only
  the tick run catches it.
- `npc.getId()` gives the id of the current form of a multi-form NPC.
- `NpcDespawned` comes for each NPC at a scene load, or the tracker needs
  `WorldViewUnloaded` as it does for items.
- An NPC on a boat is in the `WorldView` of the boat, and its tile draws
  in the correct place.
- The frame time with 50 outlined NPCs in one scene.
- `getNpcDefinition` must run on the client thread.
- The time to read 17,005 names with `getNpcDefinition`, and whether a
  batch of 1,000 stops a frame.
- The four tile shapes draw on the correct tiles for an NPC of size 1, 2,
  and 5.
- `npc.dead` is `true` from the death animation until the despawn.
