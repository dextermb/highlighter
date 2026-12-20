# Ground items: measurements

This page holds what the measurement build logged in the game. The labels
are defined in [the docs index](../README.md#the-labels). How to run
the build is in [development.md](../development.md#the-measurement-build).

The results come from one session on 2026-12-20. The account was a group
ironman. A second ironman outside the group, and a member of the group,
dropped items next to it. Each result is from a small number of events, so
each one gives its count.

## The times of a stack

| Stack | `ownership` | `private` | Private ticks | Then public ticks | Total |
| --- | --- | --- | --- | --- | --- |
| Loot from a monster (2 items) | `self` | `false` | 100 | 100 | 200 (2 min) |
| A tradeable drop from the inventory | `self` | `false` | 100 | 200 | 300 (3 min) |
| An untradeable drop from the inventory | `self` | `true` | all | none | 300 (3 min) |
| A drop of a player outside the group | `other` | `false` | not seen | 200 | 200 seen |
| A drop of a group member | `group` | `false` | not seen | 200 | 200 seen |
| A world spawn (5 kinds of item) | `none` | `false` | none | no timer | none |
| Ashes with no owner | `none` | `false` | none | 49 | 49 |

- The private ticks are `visibleTime - tick` at the spawn, and the public
  ticks are `despawnTime - visibleTime`.
- A drop of another player appears with `visibleIn=0`. So a client gets
  `ItemSpawned` for that drop only when it becomes public.
- The despawn time depends on how the item came to the ground: loot has
  200 ticks, and a drop from the inventory has 300.

## World spawns

- **No timer.** `visibleTime` and `despawnTime` are equal, and are not in
  the future. A candle, a bucket, a guide book, garlic, and an iron mace
  showed this.
- **A respawn after a take.** The player took a bucket at tick 291, and it
  appeared again at tick 377: 86 ticks (1 of 1).
- **A refresh in one tick.** At tick 165, a bucket despawned and a new
  bucket appeared on the same tile in the same tick. A candle did the same
  at tick 425 (2 of 2). This is probably a refresh from the server,
  because a respawn after a take needs time. (Not verified)
- **A scene load changes the times.** The same bucket had both times at 40,
  then 39 after a scene load. A candle had 30, then 28. At a later scene
  load, four world spawns each went down by 1 tick. Its despawn event then
  gave 40 again. Why the value changes is not verified.

## Despawn

- **One tick early for owned stacks.** Ashes and shears with
  `despawnTime=585` despawned at tick 584. A dropped bucket with
  `despawnTime=741` despawned at tick 740 (3 of 3).
- **On time for ashes with no owner.** Ashes with `despawnTime=1742`
  despawned at tick 1742 (1 of 1). Why the two cases differ is not
  verified.
- **A take and a timeout give the same event.** The player took a cloak
  back with 244 ticks left, and `ItemDespawned` came with no other field
  to tell why. Only the tick tells: at `despawnTime`, or one tick before
  it, is a timeout. An earlier tick is a take. (Not verified for a take by
  another player.)

## A restart of the plugin

The plugin was turned off and on with 8 stacks near the player.
`simulateGameEvents` sent all 8 in one tick, with the same ownership,
visible time, and despawn time as at their first spawn (8 of 8).

## The cases

| Case | Result |
| --- | --- |
| Loot on a group ironman | Measured (see the table above). |
| Loot on a normal account | Not tested. |
| A tradeable drop | Measured. |
| An untradeable drop | Measured. |
| A drop of a player outside the group | Measured. |
| A drop of a group member | Measured. |
| A world spawn | Measured. |
| A respawn after a take | Measured, 1 of 1. |
| A restart of the plugin with stacks near | Measured. |
| A stack on a boat (`worldView` not 0) | Not tested. |
| A stack in the private ticks of a group member | Not tested. It needs the time of the drop from the other client. |

The cases for login, world hop, the account type, and the bank are in
[client-signals.md](../client-signals.md).
