# Charges from game messages

`item.charges` gives the charges of an item that has one item ID for
every count, when a game message tells the count. The plugin keeps the
count, and takes 1 for each use that the game does not tell.

## The items

`ChargedItem` holds each item, its item ID, its messages, and its use
animation:

| Item | `ItemID` | A use that takes 1 charge |
| --- | --- | --- |
| Giantsoul amulet | `GIANTSOUL_AMULET_CHARGED` | the animation `HUMAN_TELEPORT_GIANTSOUL_AMULET_01` of the local player |
| Chronicle | `CHRONICLE` | none, because each teleport sends a message with the count |

The uncharged Giantsoul amulet gives 0 from `WikiCharges`, as before.

## The messages

The message text comes from the wiki pages `Transcript:Giantsoul amulet`
and `Transcript:Chronicle`. `[n]` is the count, with or without digit
groups. In the patterns of the Chronicle, the word "one" gives 1.

| Item | Message | Charges |
| --- | --- | --- |
| Giantsoul amulet | `Your Giantsoul amulet has [n] charges left powering it.` | n |
| | `You add … to your Giantsoul amulet, giving it a total of [n] charges.` | n |
| | `You have no remaining charges in your Giantsoul amulet.` | 0 |
| Chronicle | `Your book has [n] charges left.` | n |
| | `You have [n] charges left in your book.` | n |
| | `You add … to your book. It now has [n] charges.` | n |
| | `Your book is fully charged! It has [n] charges already.` | n |
| | `Your book has run out of charges.` | 0 |
| | `Your book does not have any charges. …` | 0 |

- **A message counts only when the player carries the item,** in the
  inventory or the equipment. A Chronicle message says only "your
  book", so this keeps the message of another book out.
- The plugin reads the message types `GAMEMESSAGE`, `SPAM`, and `MESBOX`,
  with the tags removed. The count messages of both items came as
  `GAMEMESSAGE` (Measured).
- A match gives an exact count. No click is needed, because each message
  names its item.

## The data flow

```
ChatMessage
  ──▶ ChargeMessage.parse(text, carried)   GIANTSOUL_AMULET, 523
  ──▶ WearState.read                       count = 523

AnimationChanged, the local player, the use animation of a carried item
  ──▶ WearState.used                       count = 522, never below 0

ItemValues for an item ID of ChargedItem
  ──▶ WearState.counted(id)                522, or no value
  ──▶ else Charges.of(id, name)
```

- **One count for each item and account.** It is the same in the
  inventory, the equipment, the bank, and on the ground.
- **No value before the first message,** as for a Barrows piece before a
  Check. "Can have charges" gives yes, so a label rule can show a word
  such as "Check".
- The counts go into `wear/<account>.json`, with the Barrows points (see
  [barrows.md](./barrows.md#the-save)), under the key `charges`:

  ```json
  {"format":1,"points":{"DHAROK_BODY":17},"charges":{"GIANTSOUL_AMULET":523}}
  ```

  An older build reads only `points`. A damaged `charges` gives no
  counts, and keeps the points.

## The switch

The RuneLite settings have the switch "Track charges from game messages"
(config group `highlighter`, key `trackMessageCharges`). It is on by
default. When it is off, the plugin ignores the messages and the
animations, a tracked item gives no value, and "Can have charges" gives
no for it. The saved counts stay in the file.

## The measurement

The user tested both items in the development client on 2026-12-30:

- **The Check messages** matched the transcripts:
  `Your book has 3 charges left.` and
  `Your Giantsoul amulet has 40 charges left powering it.`
- **A Chronicle teleport** sent `<col=ef1020>Your book has 2 charges
  left.</col>`, in the tick of the teleport. The transcript gives
  `You have [n] charges left in your book.` The Check pattern reads both.
- **A Giantsoul teleport** sent the `SPAM` message `You rub the amulet...`.
  The animation came once, 20 ticks after the Check, and the count went
  from 40 to 39.
- **`CHARGES_GIANTSOUL_AMULET_QUANTITY` was 0** at login, while the
  amulet had 40 charges, and it did not change at the teleport. So it is
  not the live count.

## The `CHARGES_` varbits

The API has 47 varbits named `CHARGES_<item>_QUANTITY`. The plugin does
not read them:

- In the cache dump `Joshua-F/osrs-dumps`, each one is a part of a varp
  named `charges_toggle_quantity_1` to `_23` (Source).
- The bank adds "Configure-Charges" to an item with `param_2257`
  (`script/[proc,bankmain_itemops].cs2`, Source). The wiki page "Bank"
  says that this option sets the number of charges that the item refills
  to at a withdraw.
- The Giantsoul varbit was 0 with 40 charges (Measured). So each varbit
  is probably the refill target. The other 46 are Not verified.

## The limits

- A charge that the bank option "Configure-Charges" adds, at a withdraw,
  sends no count. The count is then wrong until the next message.
- Not verified: two copies of one item. The plugin keeps one count.
