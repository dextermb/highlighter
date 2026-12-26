# Item charges

Four nodes under the heading Item tell the charges of one item. None has
an input.

| Node | `type` | Output | Amulet of glory | Ardougne cloak 1 | Amulet of glory(4) | Ahrim's robeskirt 75, before a Check | Bones |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Charges | `item.charges` | number | 0 | no value | 4 | no value | no value |
| Charges text | `item.chargesText` | text | "0" | "Infinity" | "4" | no value | no value |
| Can have charges | `item.canHaveCharges` | boolean | yes | yes | yes | yes | no |
| Can degrade | `item.canDegrade` | boolean | no | no | no | yes | no |

- **Can have charges** is yes when `Charges.of` gives a count, for an
  unlimited item, and for each form of a Barrows piece. So a label can
  show a word such as "Check" for a piece with no count yet.
- **Can degrade** is yes for each form of a Barrows piece, from repaired
  to broken (see [charges/barrows.md](./charges/barrows.md)).
- **The switch "Track Barrows wear" changes both.** When it is off, no
  Barrows piece can degrade, and only a repaired piece (1,000) and a
  broken piece (0) can have charges. So a label that shows the charges of
  an item that can degrade never shows its own default text.

Charges text shows a count with digit groups, for example "2,500", as
Number to text does. Wire it into the Text input of a label. The labels (API, Source,
Measured, Not verified) are defined in
[the docs index](./README.md#the-labels).

## The two lists and the rule

`Charges.of(id, name)` takes the unnoted item ID and the unnoted name. The
first source that knows the ID gives the count:

```
1. KnownCharges     kept by hand by the developers and the community
2. WikiCharges      made by scripts/wiki-charges.py, never edited
3. the name rule    \((\d+)\)$ on the name
```

- **`KnownCharges`** holds what the wiki data cannot give: the 24
  unlimited items, and 83 counts such as the Ectophial, the Crystal bow,
  and the fungicide spray. A row here wins over the wiki, so it can fix a
  wiki value that is wrong.
- **`WikiCharges`** holds 136 item IDs. The script reads the version name
  of each item on the wiki: "Uncharged" gives 0, and "(N)" or "(tN)"
  gives N. It writes only the IDs that the name rule misses.
- **The name rule** reads the number in parentheses at the end of the
  name, with or without a space in front.

`Charges.unlimited(id)` is true when `KnownCharges.UNLIMITED` holds the
ID. The wiki has no field for unlimited charges, so only `KnownCharges`
holds them. An unlimited item gives no value for Charges, so "Charges at
most 1" does not match it.

| Name | Charges |
| --- | --- |
| Amulet of glory(4) | 4, the name rule |
| Ring of wealth (5) | 5, the name rule |
| Games necklace(8), noted | 8, from the name of the unnoted item |
| Amulet of glory, Uncharged trident | 0, `WikiCharges` |
| Amulet of glory (t4), Black mask (3) (i) | 4 and 3, `WikiCharges` |
| Ectophial (items 4251 and 4252) | 1 and 0, `KnownCharges` |
| Crystal bow (New) | 2,500, `KnownCharges` |
| Bones, Ahrim's hood, Ahrim's hood 75, Ardougne cloak 2 | no value |
| Shayzien helm (5) | 5, a tier and not charges |

- A name with no such number gives no value, as `item.ticksToDespawn` does
  for a stack with no timer. A compare node with no value gives `false`,
  so "Charges at most 1" does not match Bones. A real 0 is not the same as
  no value. With "No value gives 0" ticked, Bones gives 0, but an
  unlimited item keeps no value (see
  [filters/nodes.md](./filters/nodes.md#no-value-gives-0)).
- The count is for one item, not the stack. 3 × "Prayer potion(4)" gives
  4. For the total, wire Charges and Quantity into `math.multiply`.
- The plugin reads the charges once, with the other values of an item
  (see [filters/nodes.md](./filters/nodes.md#the-item-values)). So the
  value is the same on the ground and in the inventory.
- A tier gives a wrong number only to a filter that does not also check
  the name.
- A Barrows piece gives 1,000 when repaired and 0 when broken. At 100,
  75, 50, or 25, it gives a count after the player clicks Check, and then
  counts down in combat (see [charges/barrows.md](./charges/barrows.md)).
  Other items that degrade wait for a tester (see
  [charges/measure.md](./charges/measure.md)).
- "Fish vial (1)" and "(2)" give 1 and 2 from the wiki list. The number
  is how full the vial is, but players cannot get the item.
- "Ardougne cloak 2" and "3", and "Desert amulet 2" and "3", give no
  value. Their count is a daily count of teleports, which only the chat
  messages give (Source, Charges Improved).

For a number that the rule does not read, a filter uses `text.regexGroup`
and `text.toNumber` on `item.name` (see
[filters/nodes/text.md](./filters/nodes/text.md#the-group-of-a-regex-group)).

## What a plugin can know

- **A fixed count is a fact of the item ID.** Each charge state of an item
  is its own item ID, for example abyssal bracelet (1) is item 11103
  (Source). So a plugin can know it for any item, on the ground or not.
- **A variable count is a fact of one player's item.** A trident, a
  blowpipe, or a binding necklace has one item ID for every count. The
  game gives the count only in chat messages, for the player's own item
  (Source). A ground stack sends none, so Charges gives no value for it.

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

## The credit

`WikiCharges` comes from the
[Old School RuneScape Wiki](https://oldschool.runescape.wiki), whose text
is under CC BY-NC-SA 3.0. `KnownCharges` was checked against the wiki
pages. Both lists hold item IDs and counts only, which are facts. Not
verified: the legal position of a list of facts.

## Add an item that is missing

If Charges gives no value, or a wrong value, for an item:

1. Find the gameval constant of the item, for example in
   `net.runelite.api.gameval.ItemID`.
2. Add one line to `filter/KnownCharges.java`. Use the wiki name, with
   the version in parentheses when the page has versions:

   ```java
   count(ItemID.ECTOPHIAL, 1, "Ectophial (Full)");
   unlimited(ItemID.ARDY_CAPE_EASY, "Ardougne cloak 1");
   ```

3. Give the source in the pull request: a wiki page that shows the
   count, or a screenshot from the game.
4. Run `./gradlew test`. The tests stop a second row for one item, an item
   that is both a count and unlimited, and a count below 0.

## Make the wiki list again

Run `python3 -I scripts/wiki-charges.py` from the plugin root, after
`./gradlew test` has put the `runelite-api` jar in the Gradle cache. The
script:

1. Reads the gameval `ItemID` constants with `javap -constants` from the
   newest `runelite-api` jar, by version number. A text sort puts 1.13.9
   after 1.13.10.
2. Gets `item_name`, `item_id`, and `version_anchor` of each item from
   the wiki API, `action=bucket` on `infobox_item`, in pages of 5,000.
3. Writes `filter/WikiCharges.java`, sorted by constant.
4. Checks each row of `KnownCharges`. It prints a row whose constant has a
   different wiki name, a row whose item is not on the wiki, and a row
   that the wiki now gives with the same count, so that a developer can
   remove it.

The script sends 4 requests to the wiki, with the client name
`highlighter-wiki-charges`, and no data about the user. It waits at least
1 second between two requests. If the wiki answers 429 or 503, it waits
for the time in `Retry-After`, at most 2 minutes, or else 2, 4, 8, and 16
seconds. It stops after 5 tries.
