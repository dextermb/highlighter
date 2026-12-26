# The item field

This page tells how the user chooses the item of an item lookup node. The
code is in `ItemField` and `ItemNames`. The nodes are in
[filters/nodes/item-lookup.md](../filters/nodes/item-lookup.md).

The setting `item` of a GE value, HA value, or Tradeable node under "Item
lookup" shows a search field, not a number field.

```
Item
┌ ⌕ Nature rune                 561 ┐
├ Nature rune                   561 ┤   orange: the active row
├ …                                 ┤   the list scrolls, 8 rows in view
└ N items                            ┘
```

- At rest, the field shows the name and the ID of the item. A name that
  is too long ends with "…" (`TextFit.fit`), and the tooltip shows the
  full name.
- When the field gets focus, it selects its text and opens the list. The
  list holds each item of the price table in ID order. The chosen item is
  the active row, in the middle of the view.
- To type replaces the text, and the list then holds the matches only,
  500 at most. `ItemNames.search` gives them: for a text, the names that
  start with it, then the names that hold it. For digits, the exact ID,
  then the IDs that start with those digits. Each group is in ID order.
- Digits with no match get a row at the top, so the user can choose any
  ID.
- ↑ and ↓ move the active row. Enter chooses it. Esc closes the list and
  shows the chosen item again. To leave the field does the same.
- A click on a row chooses it. A choice saves the number in the graph.
- The field has no Play button and no folders. Otherwise it works as the
  sound field does (see [sound-field.md](./sound-field.md)).

## The names

- The list holds the items of the RuneLite price table only, from
  `ItemManager.search("")`. So it holds the items with a GE price.
- The plugin makes `ItemNames` the first time that an item field shows,
  on the Swing thread, and keeps it. If the price table is empty at that
  time, for example before RuneLite loads the prices, the next use tries
  again.
- An ID that the list does not hold gets its name from the client thread,
  through `EditorWindow.ItemSource.name`. The field shows "Unknown item"
  until the name comes, and also for an ID that the game does not have.
- Not verified: that `search("")` gives every item of the price table.
  The bytecode tests `name.contains(text)`, so an empty text matches each
  name.
