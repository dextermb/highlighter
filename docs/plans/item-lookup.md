# Item lookup: the values of another item

**Status:** built on the branch `item-lookup`, and the unit tests pass.
Ahead: the test in the game. Delete this plan when the branch merges.

The nodes are specified in `docs/filters/nodes/item-lookup.md`, the field
in `docs/editor/item-field.md`, and the decisions are 111 to 121 in
`docs/decisions/items.md`.

## The test in the game

1. Make the profit filter of `docs/filters/nodes/item-lookup.md#an-example`.
   Drop an item whose HA value is more than its GE value and the price of
   a Nature rune. The label shows. Drop an item with a small HA value. The
   label does not show.
2. Choose an item that you cannot trade in a GE value lookup, and wire it
   into a label through Format text. The value is empty.
3. Check Tradeable on the stack and in a lookup, for a rune and for an
   item that you cannot trade.
4. Choose a noted ID in a lookup. The values are those of the unnoted
   item.
5. In the item field, search by a name, by an ID in the price table, and
   by an ID that is not in the price table. The last one shows its name
   after a short time.
6. Turn on the preview, and check that a lookup value changes the preview.
7. Open an old filter with "GE value less than N". A stack with no GE
   price no longer matches it.
