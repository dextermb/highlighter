# Charges for items that degrade in combat

**Status:** in progress. Phase 1 (Barrows) is built, tested in the game,
and merged. Ahead: phases 2 and 3, which wait for a tester.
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
  another plugin, and the wiki quotes none.
- **One switch for each family,** for example "Track moon armour" and
  "Track crystal equipment", each on by default.

## Phase 2: the `CHARGES_` varbits

The API has 47 varbits named `CHARGES_<item>_QUANTITY`, for example
`CHARGES_SERPENTINE_HELM_QUANTITY`. Not verified: whether each one is the
live count, or the amount that the bank option "Configure-Charges" loads.
Neither charge plugin reads them. A person with one of these items runs a
measurement build that logs each value at login and at each change.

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
