# Item charges

Four nodes under the heading Item tell the charges of one item. None has
an input. This page tells what each node gives, and the rule that finds
the count.

## The pages

| Page | Read it when you need |
| --- | --- |
| [charges/barrows.md](./charges/barrows.md) | The charges of a Barrows piece: the Check, the count down in combat, the degrade, the save, and the measurement. |
| [charges/messages.md](./charges/messages.md) | The charges of an item from its game messages: the tested and the experimental items, the count down at each use, the save, the switches, and how to confirm an item. |
| [charges/measure.md](./charges/measure.md) | How a tester measures an item that degrades with the `DEBUG` logs of Highlighter, and what to send. |
| [charges/name-rule.md](./charges/name-rule.md) | Why the name rule has its shape: what the charge plugins do, and the three measurements. |
| [charges/lists.md](./charges/lists.md) | How to add a missing item to `KnownCharges`, how to make `WikiCharges` again, and the credit for the wiki data. |

## The nodes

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
Number to text does. Wire it into the Text input of a label.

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
  wiki value that is wrong. To add a missing item, see
  [charges/lists.md](./charges/lists.md#add-an-item-that-is-missing).
- **`WikiCharges`** holds 136 item IDs. The script reads the version name
  of each item on the wiki: "Uncharged" gives 0, and "(N)" or "(tN)"
  gives N. It writes only the IDs that the name rule misses (see
  [charges/lists.md](./charges/lists.md#make-the-wiki-list-again)).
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
  (see [filters/nodes/item.md](./filters/nodes/item.md#the-values)). So the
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
  (Source). A ground stack sends none. The plugin reads the messages of
  some of these items (see [charges/messages.md](./charges/messages.md)).
  Each other such item gives no value.
