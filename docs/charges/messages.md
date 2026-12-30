# Charges from game messages

`item.charges` gives the charges of an item that has one item ID for
every count, when a game message tells the count. The plugin keeps the
count, and takes 1 for each use that the game does not tell.

## The items

`ChargedItem` holds each item, its item IDs, its messages, and its use
rule. A tested item was confirmed in the game by a player. Each other
item is **experimental**: its messages come from the wiki transcript,
and no player has confirmed them yet.

| Item | `ItemID` | Tested | A use that takes 1 charge |
| --- | --- | --- | --- |
| Giantsoul amulet | `GIANTSOUL_AMULET_CHARGED` | yes | the animation `HUMAN_TELEPORT_GIANTSOUL_AMULET_01` of the local player |
| Chronicle | `CHRONICLE` | yes | none, because each teleport sends a message with the count |
| Xeric's talisman | `XERIC_TALISMAN` | no | a teleport click, then a jump |
| Pendant of Ates | `PENDANT_OF_ATES` | no | a teleport click, then a jump |
| Ring of shadows | `RING_OF_SHADOWS` | no | a teleport click, then a jump |
| Pharaoh's sceptre | `PHARAOHS_SCEPTRE_CHARGED`, `PHARAOHS_SCEPTRE_CHARGED_INITIAL` | no | a teleport click, then a jump |
| Sailors' amulet | `SAILORS_AMULET` | no | a teleport click, then a jump |
| Cowbell amulet | `COWBELL_AMULET` | no | a "Teleport" click, then a jump |
| Camulet | `CAMULET` | no | none: the count is the varbit `ENAKH_CAMULET_CHARGE` |
| Ring of the elements | `RING_OF_ELEMENTS_CHARGED` | no | none: the count is the varbit `RING_OF_THE_ELEMENTS_CHARGES` |

The uncharged Giantsoul amulet gives 0 from `WikiCharges`, as before.

The item list comes from the game cache: an item form with `param_2257`
has a row for "Configure-Charges", so the server keeps its charges (see
[the varbits](#the-charges_-varbits)). The teleport options of each item
also come from the cache.

## The messages

The message text comes from the `Transcript:` page of each item on the
wiki. `[n]` is the count, with or without digit groups, and the word
"one" gives 1. `ChargedItemTest` and `ChargeMessageTest` hold each
message of the experimental items. The tested messages are:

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
- **A message that two carried items match gives nothing.** The Sailors'
  amulet and the Cowbell amulet both say "The amulet has [n] charges".
- **A "full" message gives the most charges of the wiki:** 1,000 for
  Xeric's talisman, the Pendant of Ates, and the Ring of shadows.
- **The text of a dialog box counts too.** At the next game tick after
  `WidgetLoaded` of `OBJECTBOX`, `OBJECTBOX_DOUBLE`, or `MESSAGEBOX`, the
  plugin reads the `TEXT` component. `ChargeMessage.parse` changes each
  `<br>` to a space and removes the other tags. Most charge messages of
  the experimental items are dialog boxes.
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

MenuOptionClicked, "Rub" on "Xeric's talisman"
  ──▶ TeleportUse.clicked(XERIC_TALISMAN, tick)
GameTick, the local player more than 20 tiles from the last tick,
or on another plane, at most 20 ticks after the click
  ──▶ TeleportUse.moved gives XERIC_TALISMAN
  ──▶ WearState.used

ItemValues for the Camulet or the Ring of the elements
  ──▶ client.getVarbitValue(varbit)       the count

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

- **A click on a teleport option starts a pending use.** The options are
  "Rub", "Teleport", and each worn destination. The pending use ends at
  a jump, 20 ticks after the click, or at a new teleport click. So the
  dialog option "Nowhere" and a teleblock give no −1. A teleport by
  another means in those 20 ticks gives a wrong −1.

## The switches

The RuneLite settings have two switches (config group `highlighter`):

| Switch | Key | Default | What it turns on |
| --- | --- | --- | --- |
| Track charges from game messages | `trackMessageCharges` | on | the tested items |
| Track experimental charges | `trackExperimentalCharges` | off | also the experimental items |

An untested count can be wrong, so a normal player does not see it. A
tester turns the second switch on. When an item is not tracked, the
plugin ignores its messages and uses, the item gives no value, and "Can
have charges" gives no for it. The saved counts stay in the file.

## Confirm an experimental item

1. Turn on both switches, and run the development client (see
   [measure.md](./measure.md)).
2. Check the item, use it once, and check it again. Then charge it, and
   uncharge it if the item can.
3. Run `grep -E "WearLog|Item charges" ~/.runelite/logs/client.log`.

The log shows each `chat` line, each `dialog text`, each Check and
teleport click, and each `Item charges` change. When the counts agree
with the game, the developers mark the item as tested with `.tested()`
in `ChargedItem`. When they do not, the log shows the real message or
the real use.

## The measurement

The user tested both items in the development client on 2026-12-30:

- **The Check messages** matched the transcripts:
  `Your book has 3 charges left.` and
  `Your Giantsoul amulet has 40 charges left powering it.`
- **A Chronicle teleport** sent `<col=ef1020>Your book has 2 charges
  left.</col>`, in the tick of the teleport. The transcript gives
  `You have [n] charges left in your book.` The Check pattern reads both.
  In a second test, the last two teleports sent `You have one charge left
  in your book.` and `Your book has run out of charges.`, both in red. A
  teleport with no charges sent `Your book does not have any charges.
  Purchase some Teleport Cards from Diango.`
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
