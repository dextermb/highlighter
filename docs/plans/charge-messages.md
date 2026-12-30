# Charges from game messages: the next items

**Status:** in progress. Slice 1 (the Giantsoul amulet and the Chronicle)
is tested and merged. Slice 2 (8 experimental items) is built in the
worktree `experimental-charges`, and waits for feedback from testers.
Both slices are specified in `docs/charges/messages.md`, with decisions
184 to 196 in `docs/decisions/charges.md`.

## The loop for each experimental item

The user's rule (2026-12-30): implement, then feedback, then fix.

1. A tester with the item sends the `WearLog` lines (see
   `docs/charges/messages.md`, "Confirm an experimental item").
2. A wrong message or use gets a red unit test with the real text, then
   the fix.
3. When the counts agree with the game, the item gets `.tested()` in
   `ChargedItem`, and the docs table says "yes".

| Item | Feedback |
| --- | --- |
| Xeric's talisman | none yet |
| Pendant of Ates | none yet |
| Ring of shadows | none yet |
| Pharaoh's sceptre | none yet |
| Sailors' amulet | none yet |
| Cowbell amulet | none yet. Not verified: whether "Teleport" or "Ring" takes a charge. |
| Camulet | none yet. Not verified: whether its varbit is the live count. |
| Ring of the elements | none yet. Not verified: whether its varbit is the live count. |

## Open questions for the feedback

- Does the game send a dialog box also as `MESBOX` chat? If it does, the
  dialog reading of decision 194 can go.
- How many ticks pass from a teleport click to the jump? Decision 193
  waits 20.

## Later

Kharedst's memoirs and the Book of the Dead have charges, but their
transcripts have no count message.

The other names with `param_2257` in the cache lose charges by another
use. Each group needs its own use rule:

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
