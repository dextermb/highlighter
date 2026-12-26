# Why the name rule

This page tells what the two charge plugins do, and the three
measurements that chose the lists and the name rule of
[charges.md](../charges.md#the-two-lists-and-the-rule). The labels (API,
Source, Measured, Not verified) are defined in
[the docs index](../README.md#the-labels).

## What other plugins do

### Item Charges (core RuneLite)

- `ItemWithCharge` is a table of 647 entries: an item ID, a count, and an
  `ItemChargeType`. By type: 464 potion doses, 88 teleport jewellery, 30
  sacks, 25 fruit baskets, 11 fungicide sprays, 9 watering cans, 5
  abyssal bracelets, 5 waterskins, 4 bellows, 4 Guthix rests, and 2 imp
  boxes (Source).
- `ItemWithConfig` holds 14 items with one ID for every count. The plugin
  reads their count from chat messages, and keeps it in the RS profile
  config of the group `itemCharge` (Source).
- `ItemChargeOverlay` is a `WidgetItemOverlay`. It draws the count at
  `(x - 1, y + 15)` (Source).
- These classes are package-private. A hub plugin cannot read them
  without reflection, and reflection is forbidden.

### Charges Improved (hub, `tictac7x-charges`)

- At commit `6232822`, it has 341 item classes. Each one lists its item
  IDs. A fixed state has `fixedCharges(n)`, and a glory (inf) has
  `unlimitedCharges()`.
- A variable item reads its count from chat messages and animations, with
  named groups such as `Your trident has (?<charges>.+) charges`. The
  plugin keeps the count in its own config, and marks an estimate with
  `~`.

Both plugins keep a table. Neither reads the count from the name.

## The measurement

On 2026-12-25, the 647 entries of `ItemWithCharge`, from the bytecode of
`client` 1.13.10, were compared with the names of all 16,276 item IDs on
the OSRS Wiki.

| Result | Items |
| --- | --- |
| Table entries that the rule reads right | 623 of 647 |
| Table entries that the rule reads wrong | 0 |
| Table entries that the rule misses | 24 |
| Other item IDs that get a number | 319 (291 names) |
| … of these, charges or doses | 221 |
| … of these, a tier or a quality | 98 |

- The 24 misses: "Amulet of glory (t1)" to "(t6)", "Ring of wealth (i1)"
  to "(i5)", "Fungicide spray 0" to "10", "Watering can", and "Ogre
  bellows".
- The 98 that are not charges: the Shayzien armour, "Victor's cape (1)"
  to "(1000)", the cave bats and fish, "Sheep bones", "Memoriam crystal",
  and "Ricktor's diary". The split is an inference from the names (Not
  verified).
- A rule that also reads a letter does not help: 90 names end with a
  `(t1)` to `(t3)` tier, 45 with `(h1)` to `(h5)` heraldic armour, and 40
  with `(m1)` to `(m4)` mature ales.

Four rules on the same data:

| Rule | Table right | Table wrong | Other names with a number |
| --- | --- | --- | --- |
| `\((\d+)\)$` (used) | 623 | 0 | 291 |
| `(\d+)`, the first number | 637 | 8 | 1,068 |
| `(\d+)\)?$`, the last number | 645 | 0 | 827 |
| `\([a-z]*(\d+)\)$` | 634 | 0 | 460 |

`(\d+)` gives 207 for "Serum 207 (2)", 49 for "Team-49 cape", and 8 for
"Antique emblem (tier 8)".

### The second measurement, with Charges Improved

Charges Improved at commit `6232822` has 1,153 `TriggerItem` entries: 807
with `fixedCharges(n)`, 24 with `unlimitedCharges()`, and 322 with a count
from chat messages (Source). The two plugins together give 827 known
counts, and 627 of them are in both, all with the same count. The name
rule reads 626 right and none wrong.

### The third measurement, the wiki rules

The wiki rules were compared with the 827 known counts. These counts
were a check only. No list holds data from either plugin.

| Wiki rule | Known right | Wrong | Other items that get a number |
| --- | --- | --- | --- |
| The name rule | 626 | 0 | as above |
| Version "Uncharged" gives 0 | 47 | 0 | 38, all uncharged items |
| Version "(N)" or "(tN)" gives N | 11 | 0 | 40 |
| A version that is a number gives it | 39 | 0 | 328, nearly all wrong |
| Version "Broken", "Empty", "Full", "New", "Inactive", or "Inert" | 66 | 0 | 232, many wrong |

- The script uses only the first three rules. A number as a version gives
  1 to 72 for "Sliding piece". "Broken" gives 0 for a "Fire cape
  (broken)", which has no charges.
- The other known counts, without the 56 Barrows IDs, were checked one by
  one on their wiki pages before they went into `KnownCharges`. Four were
  left out, because the page shows no count: "Broken coffin" and
  "Chugging barrel (disassembled)" hold shades and potions, "Damaged soul
  bearer" is a quest item, and item 23904 is the Gauntlet teleport
  crystal.

A test in the game on 2026-12-25 found the same names as the wiki for a
sample of items. The full list is not verified. A name that differs can
only miss the rule, so the item gives no value.
