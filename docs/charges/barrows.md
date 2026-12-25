# Barrows wear

`item.charges` gives the charges of a Barrows piece. The name of a piece
shows only its quarter, for example "Ahrim's robeskirt 75". So the plugin
reads the "Check" message, and then counts down while the player fights.

## The pieces

`BarrowsPiece` holds 28 pieces: the 24 pieces of the six brothers, and
the four Echo Ahrim's pieces. Each piece has six item IDs, from the
gameval constants:

| State | Example constant | Charges |
| --- | --- | --- |
| Repaired, no number | `BARROWS_AHRIM_LEGS` | 1,000, from `KnownCharges` |
| 100, 75, 50, 25 | `BARROWS_AHRIM_LEGS_75` | from the stored points, or no value |
| 0, broken | `BARROWS_AHRIM_LEGS_BROKEN` | 0, from `KnownCharges` |

The item names come from the wiki. Amulet of the damned, bolt racks, and
Barrows gloves do not degrade, so they are not pieces.

## The count

A piece has 1,000 points in 4 quarters of 250 (Source, OSRS Wiki). The
plugin stores **the points left in the quarter** of each piece, 0 to 250:

```
charges = (tier / 25 − 1) × 250 + points

"Ahrim's robeskirt 75", 100 points  ──▶  2 × 250 + 100 = 600
```

The game keeps the progress once for each piece, not for each copy
(Source, OSRS Wiki). So one value covers every copy of the piece, in the
inventory, the equipment, and the bank. The tier of each copy comes from
its own item ID.

A piece with no stored points gives no value, and Charges text shows
nothing, as for any item with no known count.

## How the points change

```
the player clicks Check on "Dharok's platebody 100"
  ──▶ MenuOptionClicked: keep the target, with no tags
  ──▶ ChatMessage, GAMEMESSAGE, in the same tick or the next:
      "Dharok's body: 7% remaining until the next degradation."
  ──▶ BarrowsCheck.parse(target, message)   DHAROK_BODY, 17 points
  ──▶ WearState.checked

each GameTick
  ──▶ CombatClock: in combat while an own hitsplat came in the last 16 ticks
  ──▶ WearState.tick: for each worn piece at 100, 75, 50, or 25
        the start of combat      −1 point
        each 90 ticks in combat  −1 point

ItemContainerChanged, the equipment
  ──▶ Wear.degraded: one slot changes to the next tier of the same piece
  ──▶ WearState.degraded: 250 points
```

- **The click names the piece.** A Check on a worn piece gives item ID
  -1, but the target holds the item name. The message names the piece by
  slot, such as "Dharok's body", so it cannot tell an Echo piece from
  Ahrim's. `BarrowsCheck` reads only the percentage from the message.
- **A percentage is rounded down** to points: 7% gives 17 points.
- **An own hitsplat** is `Hitsplat.isMine()` on an actor that is not the
  local player. `isMine()` is also true for a hit on the player, so the
  plugin tests the actor too.
- **A degrade is exact.** The new quarter starts full, so the count is
  exact with no Check.
- A piece that is repaired, or in the inventory, does not count down.

## The switch

The RuneLite settings of the plugin have one switch, "Track Barrows wear"
(config group `highlighter`, key `trackBarrowsWear`). It is on by default.
When it is off, the plugin ignores the Check, the hitsplats, and the
degrades, and a piece at 100 to 25 gives no value. A repaired piece still
gives 1,000 and a broken piece 0, because these are facts of the item ID.
The saved points stay in the file.

## The save

`WearFiles` writes `wear/<account>.json` in the plugin data directory,
through `FileStore`:

```json
{"format":1,"points":{"DHAROK_BODY":17}}
```

The file is in its own folder, because `StateFiles` reads each file in
`state/<account>/` as the state of a filter. The plugin loads the file at
each change of account, and saves it with the filter state when a value
changed. The tick counters stay in memory. A damaged file gives no points.

## The measurement

The measurement build logged the Check click, the chat, the hitsplats, and
the worn slots. The user wore Barrows pieces in two runs on 2026-12-25.

- **The message.** A `GAMEMESSAGE` in the tick of the click:
  `<slot name>: <N>% remaining until the next degradation.` The slot names
  were "Karil's skirt", "Dharok's body", "Ahrim's skirt", "Guthan's skirt",
  and "Verac's skirt".
- **A degrade.** The message
  `<col=ef1020>Dharok's body has degraded slightly.</col>`, and in the same
  tick the worn slot changes from `_100` to `_75`. A Check after it gives
  100%.
- **Each piece has its own progress.** Dharok's body at 7% and Verac's
  skirt at 8% degraded 282 ticks apart.
- **The rate.** 1% hides 2.5 points, so each piece gave a range. Only one
  rule fitted both ranges:

| Rule | Dharok, 17.5 to 20 points | Verac, 20 to 22.5 points |
| --- | --- | --- |
| Wall time, 1 for each 90 ticks | 15.7 | 18.8 |
| Any hitsplat, 16 ticks, + 1 at each start | 20.3 | 24.4 |
| **Own hitsplat, 16 ticks, + 1 at each start** | **17.6** | **22.5** |
| Own hitsplat, 8 ticks, + 1 at each start | 20.7 | 29.3 |

The 1 point at each start of combat is the rule of the wiki. The 8-tick
window is the rule of Charges Improved.

## The limits

- In the test in the game on 2026-12-25, the user saw the count change
  only at a new Check. Not verified: whether the count down runs, or
  whether 1 point for each 54 seconds was too small to see.
- The count down is an estimate between two exact points. It is correct to
  2.5 points after a Check, and exact after a degrade.
- Not verified: whether being attacked alone wears a piece. The runs had
  the player attacking for most of the time.
- Not verified: the Check message of an Echo piece and of a repaired
  piece, and two copies of one piece at two tiers. The user had none.

## Other items that degrade

Moon armour and the Serpentine helm also lose charges for time in combat,
and other items lose charges for each attack or hit. The plugin does not
count them, because no developer could measure their Check messages. To
help, send the exact text of the Check message of such an item, with the
item name, to the developers.
