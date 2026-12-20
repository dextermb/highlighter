# Documentation

This folder is the specification of the Highlighter plugin and of the
RuneLite facts that it depends on. Each page tells what is true today.

## Find a page

| Page | Read it when you need |
| --- | --- |
| [ground-items/README.md](./ground-items/README.md) | Anything about items on the ground: the API, notes, ownership, measured times, and other plugins. It has its own index. |
| [client-signals.md](./client-signals.md) | Login, world hop, the tick counter, the account key, the account type, or the bank interfaces. |
| [plugin-files.md](./plugin-files.md) | Where the plugin stores files, and how it can find a change that a user makes. |
| [development.md](./development.md) | How to run the development client, the macOS JVM flag, the logs, or the measurement build. |

## Find a fact by subject

| Subject | Page |
| --- | --- |
| `TileItem`, `ItemSpawned`, `ItemDespawned`, `ItemQuantityChanged` | [ground-items/api.md](./ground-items/api.md) |
| `WorldView`, boats, scene loads | [ground-items/api.md](./ground-items/api.md) |
| `GameEventManager.simulateGameEvents` | [ground-items/api.md](./ground-items/api.md#items-that-are-on-the-ground-before-the-plugin-starts) |
| Noted items, `ItemComposition.getNote()` | [ground-items/notes.md](./ground-items/notes.md) |
| `getOwnership()`, `isPrivate()`, the visible time | [ground-items/ownership.md](./ground-items/ownership.md) |
| Who dropped a stack, group member names | [ground-items/ownership.md](./ground-items/ownership.md#who-dropped-a-stack) |
| Despawn times of loot, drops, and world spawns | [ground-items/measurements.md](./ground-items/measurements.md) |
| The core Ground Items plugin, `loot-filters`, Watchdog | [ground-items/existing-plugins.md](./ground-items/existing-plugins.md) |
| Menu entries: move down, never remove | [ground-items/existing-plugins.md](./ground-items/existing-plugins.md#how-it-changes-the-menu) |
| `GameStateChanged`, `getTickCount()` | [client-signals.md](./client-signals.md) |
| `RuneScapeProfileChanged`, `getRSProfileKey()` | [client-signals.md](./client-signals.md#the-account) |
| Varbit `IRONMAN`, `AccountType` | [client-signals.md](./client-signals.md#the-account-type) |
| `WidgetLoaded` for the bank, deposit box, shared bank | [client-signals.md](./client-signals.md#the-bank) |
| `getPluginDirectory()`, `Filepath`, `WatchService` | [plugin-files.md](./plugin-files.md) |
| `./gradlew run`, `client.log`, `GroundItemProbe` | [development.md](./development.md) |

## The labels

Each statement in these pages has one of these labels:

- **API**: the class signature or the Javadoc states it.
- **Source**: the RuneLite client source or bytecode shows it.
- **Measured**: a log from the game shows it (see
  [ground-items/measurements.md](./ground-items/measurements.md) and
  [client-signals.md](./client-signals.md)).
- **Not verified**: an inference. Test it in the game before you use it.

The facts come from `runelite-api` and `client` 1.13.10, from the RuneLite
source, and from a test in the game on 2026-12-20.

## Rules for these pages

- One page for each subject. A new page goes into the index of its folder
  in the same change.
- No page may pass 300 lines. Split a page near 250 lines into a folder
  with a `README.md` index, and repoint every link to it in the same
  change.
- When a change makes a statement wrong, fix the statement in that change.
