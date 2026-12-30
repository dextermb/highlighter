# Charges for items that degrade in combat

**Status:** in progress. Phase 1 (Barrows) is built, tested in the game,
and merged. Phase 2 ends without a build. Ahead: phase 3, which waits for
a tester.
Phase 1 is specified in `docs/charges/barrows.md`, and its decisions are
87 to 95 in `docs/decisions/charges.md`.

## What the test of phase 1 left open

The user tested phase 1 on 2026-12-25. The count changed only at a new
Check. The user chose to keep the count down as it is. A `DEBUG` line for
each lost point would show whether the count down runs.

## The next items

The user's answers on 2026-12-25:

- **Wait for a tester.** An item is added only when a person with it
  sends the logged Check message. The plugin takes no message text from
  another plugin. The wiki quotes the messages of some items in its
  `Transcript:` pages, Of the items of phase 3, only the Venator bow
  and the Eye of Ayak have a count message there (measurement 2 of
  `docs/plans/charge-messages.md`).
- **One switch for each family,** for example "Track moon armour" and
  "Track crystal equipment", each on by default.

## Phase 2: the `CHARGES_` varbits

Phase 2 ends. On 2026-12-30 a measurement showed that
`CHARGES_GIANTSOUL_AMULET_QUANTITY` is not the live count (see
`docs/charges/messages.md`, "The `CHARGES_` varbits").

## Phase 3: the other items that degrade in combat

- **Time in combat:** moon armour (3,000 charges, "New", "Used", and
  "Broken") and the Serpentine helm (11,000 scales). The rule of phase 1
  applies, with the Check message of each item.
- **Own attack:** Abyssal tentacle, Arclight, Scythe of Vitur, Sanguinesti
  staff, crystal weapons, Venator bow, Eye of Ayak, Tonalztics of Ralos,
  and the revenant weapons. Each loses 1 charge for each attack or hit.
- **Hit taken:** crystal armour, Ring of recoil, Ring of suffering, and
  Bracelet of ethereum.

Each needs a measurement of its Check message by a person who has the
item. The plugin takes no message text from another plugin.
