# Ground items

These pages tell how a RuneLite plugin can know about the items on the
ground. The labels (API, Source, Measured, Not verified) are defined in
[the docs index](../README.md#the-labels).

## The pages

| Page | Read it when you need |
| --- | --- |
| [api.md](./api.md) | The classes, the events, world views, `simulateGameEvents`, and the rule against a scan of the scene. |
| [notes.md](./notes.md) | To know if a ground item is a bank note or the item itself, and which ID to use for a price. |
| [ownership.md](./ownership.md) | Who owns a stack, who can see it, and what a plugin can know about the player who dropped it. |
| [measurements.md](./measurements.md) | The measured times of loot, drops, and world spawns, the despawn tick, and the cases that are not tested. |
| [existing-plugins.md](./existing-plugins.md) | How the core plugin, `loot-filters`, Watchdog, `who-dropped-it`, and other hub plugins work. |
| [menu.md](./menu.md) | What a plugin can change in the menu of a ground item, what the hub accepts, and what other plugins do. |

Related pages outside this folder:

- [client-signals.md](../client-signals.md): login, world hop, the tick
  counter, the account, the account type, and the bank.
- [plugin-files.md](../plugin-files.md): where a plugin stores files, and
  how it finds a change.
- [development.md](../development.md): how to run the development client
  and the measurement build.

## The important facts

1. **The events give all changes.** `ItemSpawned`, `ItemDespawned`, and
   `ItemQuantityChanged` tell the plugin about each change to a stack. A
   plugin must not scan the scene each tick (see `AGENTS.md`).
2. **A scene load does not send despawn events.** The plugin must remove
   the old stacks itself, in `onWorldViewUnloaded`. That event fires for
   the top-level world view at each scene load (Measured).
3. **The plugin gets no events for items that are already there.** At
   start, call `GameEventManager.simulateGameEvents(this)` to get them. It
   sends each stack again, with the same times (Measured).
4. **Each stack has its own times.** `getDespawnTime()` and
   `getVisibleTime()` are absolute tick numbers. Compare them with
   `client.getTickCount()`, which is 0 at each login.
5. **The times are not a key.** After a scene load, the times of the same
   world spawn can be 1 or 2 ticks lower (Measured).
6. **The despawn event of an owned stack comes one tick early** (Measured,
   3 of 3). See [measurements.md](./measurements.md#despawn).
7. **Items can be on a boat.** Each `WorldEntity` has its own `WorldView`.
   So the key of a stack must include the world view, not only a
   `WorldPoint`.
8. **The client marks the owner.** `getOwnership()` tells mine, my
   group, another player, or no owner (Measured). It does not tell which
   player dropped the stack.
9. **A note has its own item ID.** `TileItem` has no note flag. Read
   `ItemComposition.getNote()`. A value other than `-1` means a note, and
   `getLinkedNoteId()` then gives the unnoted ID.
