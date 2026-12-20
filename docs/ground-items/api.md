# Ground items: the RuneLite API

This page lists the parts of the RuneLite API that tell a plugin about items
on the ground. The source is `runelite-api` 1.13.10 (the local Gradle cache)
and the Javadoc at <https://static.runelite.net/runelite-api/apidocs/>. The
labels are defined in [the docs index](../README.md#the-labels).

## The data: `TileItem`

`net.runelite.api.TileItem` is one item stack on one tile. It extends
`Renderable`, so it also has `getModel()` and `getModelHeight()`. (API)

| Method | Returns | Notes |
| --- | --- | --- |
| `getId()` | the item ID | A noted item has its own ID. See [notes.md](./notes.md). |
| `getQuantity()` | the stack size | No Javadoc. |
| `getVisibleTime()` | a tick number | "the time, in server ticks, when the item becomes visible to other players". |
| `getDespawnTime()` | a tick number | "the time, in server ticks, when the item despawns". |
| `getOwnership()` | `0` to `3` | See [ownership.md](./ownership.md). |
| `isPrivate()` | `true` or `false` | "Test whether the item is private". See [ownership.md](./ownership.md#private-items-and-the-visible-time). |

The two times are absolute tick numbers. To get the remaining ticks,
subtract `client.getTickCount()`. The core Ground Items plugin does this.
(API, Source)

- The tick counter is 0 at each login, and it does not reset at a world
  hop (Measured, see [client-signals.md](../client-signals.md#the-tick-counter)).
- A stack with no timer, for example a world spawn, has a despawn time
  equal to its visible time, at or before the current tick (Measured).
- `TileItem` has no field for the player who dropped the stack. (API)

The ownership constants are `OWNERSHIP_NONE` (0), `OWNERSHIP_SELF` (1),
`OWNERSHIP_OTHER` (2), and `OWNERSHIP_GROUP` (3). (API) Their meaning is in
[ownership.md](./ownership.md).

## The events

All three events are in `net.runelite.api.events`. Each event gives the
`Tile` and the `TileItem`. (API)

| Event | When it fires | Extra fields |
| --- | --- | --- |
| `ItemSpawned` | An item stack appears on a tile. | none |
| `ItemDespawned` | An item stack goes away from a tile. | none |
| `ItemQuantityChanged` | The quantity of a stack changes. | `getOldQuantity()`, `getNewQuantity()` |

The Javadoc gives two rules for a scene load. These rules are the most
important part of this page:

1. "When the client loads a new scene, all item piles are implicitly reset
   and a new spawn event will be sent."
2. "When the client loads a new scene, all item piles are implicitly
   despawned, and despawn events will not be sent."

So a scene load gives a new `ItemSpawned` for each stack in the new scene,
but no `ItemDespawned` for the stacks of the old scene. A tracker must
remove the old stacks itself. The core plugin and `loot-filters` remove
them in `onWorldViewUnloaded`. (Source) `WorldViewUnloaded` fires for the
top-level world view at each scene load: 3 of 3 loads, and twice in each
world hop (Measured).

`ItemDespawned` does not say why the stack went. A take and a timeout give
the same event (Measured, see
[measurements.md](./measurements.md#despawn)).

Whether the `TileItem` object is the same instance in `ItemSpawned`,
`ItemQuantityChanged`, and `ItemDespawned` is not verified. `loot-filters`
finds the stack with `equals()`, so it trusts this. The despawn event of a
world spawn once gave other times than its spawn event after a scene load
(Measured), so the times are not a safe way to find the stack.

## The location: `Tile`, `WorldView`, and `Scene`

- `Tile.getGroundItems()` returns the list of `TileItem` on that tile. (API)
- `Tile.getItemLayer()` returns the `ItemLayer` of the tile. An `ItemLayer`
  is a `TileObject` with a bottom, a middle, and a top `Renderable`. The
  client draws only three models for each pile. (API)
- `Tile.getWorldLocation()` gives a `WorldPoint`. `Tile.getLocalLocation()`
  gives a `LocalPoint`, and `LocalPoint.getWorldView()` gives the ID of
  the world view that holds the tile. (API)

A `WorldView` holds one `Scene`. The client has one top-level world view
(`WorldView.TOPLEVEL`, value `0`). Each `WorldEntity` (for example, a boat)
has its own world view, and `WorldView.worldViews()` returns them. So a
ground item can be on a boat, not on the main map. (API) No stack on a
boat is measured yet.

Related events:

- `WorldViewLoaded` and `WorldViewUnloaded`: a world view starts or stops.
  (API)
- `PreMapLoad`: gives the `WorldView` and the `Scene` before a map load.
  (API)

Useful `Client` methods:

- `getTopLevelWorldView()` and `getWorldView(int id)`. (API)
- `findWorldViewFromWorldPoint(WorldPoint)`. (API)
- `getTickCount()`: the tick counter that the item times use. (API)

## Items that are on the ground before the plugin starts

The events give only changes. If the user turns the plugin on while items
are already on the ground, the plugin gets no event for those items.

The client has `net.runelite.client.util.GameEventManager`. Its public
method `simulateGameEvents(Object subscriber)` does these steps (Source):

1. If the game state is not `LOGGED_IN`, it does nothing.
2. It moves the work to the client thread with `clientThread.invoke()`.
3. It registers the subscriber on a private `EventBus`, so no other plugin
   gets the events.
4. It posts an `ItemSpawned` for each item on the tiles of the top-level
   world view. It then does the same for the world view of each
   `WorldEntity`, for example a boat.
5. It unregisters the subscriber.

The client does not call it by itself, so a plugin must inject it and call
it in `startUp()`. At a restart of the plugin, it sent each of the 8 items
near the player in one tick, with the same ownership and times as before
(Measured).

If the plugin starts at the login screen, step 1 does nothing. The plugin
then gets the stacks from the normal `ItemSpawned` events of the first
scene load.

## The rules that limit a scan

`AGENTS.md` says: "Don't scan the entire scene every tick or frame." So
`Tile.getGroundItems()` is for one read, for example at start. The events
are for all other changes.
