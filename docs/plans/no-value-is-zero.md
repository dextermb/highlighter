# A node setting that gives 0 in place of no value

**Status:** built and green on the branch `no-value-is-zero`. Ahead: the
test in the game by the user. Delete this plan when the branch merges.

The rule is in `docs/filters/nodes.md` ("No value gives 0"), and the
decisions are 122 to 127 in `docs/decisions/items.md`.

## The test in the game

1. A label with Charges text on Bones, with "No value gives 0" ticked,
   shows "0".
2. The same label on Ardougne cloak 1 shows "Infinity".
3. "GE value less than 100", with the checkbox on GE value, matches an
   item with no GE price, and does not match it with the checkbox off.
4. An old filter opens with the checkbox off, and saves with no change
   until the user ticks it.
5. The preview shows the same values as the game.
