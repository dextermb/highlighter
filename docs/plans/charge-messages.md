# Charges from game messages: the next items

**Status:** in progress. Slice 1 (the Giantsoul amulet and the Chronicle)
is built, tested in the game, and merged. It is specified in
`docs/charges/messages.md`, with decisions 183 to 189 in
`docs/decisions/charges.md`. Ahead: slice 2, which waits for a tester
with a teleport item, and the later items. One question is open.

## The rule for the next items

The user's rule (2026-12-30): the charges are on the item, not in the
name, and each use takes one charge, as for Xeric's talisman.

The cache gives the items. An item form with `param_2257` has a row for
"Configure-Charges", so the server keeps its charges. The cache dump
`Joshua-F/osrs-dumps` has 100 such item forms, with 74 names, and each
form has a gameval `ItemID` constant. A second search found the items
with a "Check" option, a teleport option, and no count in the name, but
no `param_2257`: the Chronicle, the Pharaoh's sceptre, the Camulet, the
Ring of the elements, Kharedst's memoirs, and the Book of the Dead.

The wiki `Transcript:` pages quote the messages of 18 of the 142 items
in "Category:Items with charges" (measured 2026-12-30). `{{mes|…}}` is a
chat line. `{{tbox|…}}` is a dialog box.

## The teleport items

| Item | `ItemID` | Check message (chat) | Charge message | After a teleport |
| --- | --- | --- | --- | --- |
| Xeric's talisman | 13393 | yes | dialog | nothing |
| Pendant of Ates | 29893 | yes | dialog | nothing |
| Ring of shadows | 28327 | yes | dialog | nothing |
| Sailors' amulet | 32399 | yes | dialog | nothing |
| Pharaoh's sceptre | 26948, 26950 | yes | dialog | nothing |
| Cowbell amulet | 33104 | yes | dialog | "Your amulet has run out of charges." at 0 |
| Camulet | 6707 | no transcript | no transcript | a varbit, if it is live |
| Ring of the elements | 26818 | no, a dialog at Uncharge | dialog | a varbit, if it is live |
| Kharedst's memoirs, Book of the Dead | 21760, 25818 | no message in the transcript | | |

- Only the Giantsoul amulet has a teleport animation of its own in the
  cache (`seq.sym`).
- The Cowbell amulet has the options "Teleport" and "Ring". Not verified:
  which of them takes a charge.
- The Sailors' amulet and the Cowbell amulet both say "The amulet has
  [n] charges". `ChargeMessage.parse` takes the first carried item, so
  this needs a rule when both are carried.
- Two varbits are not in the `charges_toggle_quantity` varps, so they
  can be the live count (Not verified): `ENAKH_CAMULET_CHARGE`
  (`enakh_quest_expositbits`, bits 29 to 31) and
  `RING_OF_THE_ELEMENTS_CHARGES` (`gotr_rewards_perm`, bits 0 to 13).
- Not in the list: the Slayer ring (eternal) and the Explorer's rings,
  because their teleports are unlimited or daily.

## The other items with charges on the server

The other names with `param_2257` lose charges by another use. Each
group needs its own use rule, and most have no transcript:

- **Each attack:** the tridents, the Toxic staff of the dead, the
  blowpipes, the Sanguinesti staff, Tumeken's shadow, the Bow of
  Faerdhinen, the Blade of Saeldor, Arclight, the Venator bow, the Eye of
  Ayak, the Tonalztics of Ralos, the Warped sceptre, Bryophyta's staff,
  and the revenant weapons.
- **Each hit or time in combat:** the Serpentine, Tanzanite, and Magma
  helms, the crystal armour, the Ring of suffering, the Bracelet of
  ethereum, the Amulet of blood fury, and the Echo boots.
- **Each action out of combat:** the crystal tools, the Bonecrusher and
  its necklace, the Ash sanctifier, the Soul bearer, the Celestial ring
  and signet, the Circlet of water, the Horn of Plenty, the Alchemist's
  amulet, Dizana's quiver, the tomes, the Archivist's folio, and Zorya's
  tome.

## Decisions for slice 2

1. **A teleport with no animation of its own: a click, then a jump.** A
   click on a teleport option of the item starts a pending use. The
   options are "Rub", "Teleport", and each worn destination, from the
   cache. The use counts when the local player moves more than 20 tiles,
   or changes plane, before the pending use ends. It ends at a jump, or
   at a click on another menu entry that is not a dialog choice. So
   "Nowhere", a teleblock, and "already at that location" give no −1.
   Not verified: the number of ticks from the click to the jump.
2. **Each item is added only after a 2-minute game test** by a person
   with the item. The user has none of the items of the table.

## Open question

1. **The dialog messages.** Most charge messages of the teleport items
   are dialog boxes. The first game test of slice 2 shows whether
   `ChatMessage` gives them as `MESBOX`. If not, the plugin reads only the
   Check message for these items, and a charge makes the count wrong
   until the next Check. Is that acceptable?

## The build of slice 2

- **`TeleportUse`** (filter), pure: `clicked(ChargedItem, int tick)`,
  `otherClick()`, and `moved(WorldPoint from, WorldPoint to)`, which gives
  the item of a pending use or null.
- The patterns and the teleport options of each item go into
  `ChargedItem`.
- Unit test: `TeleportUse` gives the item for a jump after a click, and
  null for a jump with no click, for a short move, and after another
  click.
- The game test, for each item: Check, teleport once, Check, and charge
  it. Send the `WearLog` lines.

## Later

- The Camulet and the Ring of the elements, if a test shows that their
  varbit is the live count.
- The groups of "The other items with charges on the server", each with
  its own use rule and a tester.
