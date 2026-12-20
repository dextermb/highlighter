# The menu nodes

The menu nodes change the right-click menu entries of a stack. Each node
has the input `when`: boolean, and no output. No menu node adds or removes
an entry. "Move up in menu" moves an entry up, but only among the item
entries.

| Node | `type` | Settings |
| --- | --- | --- |
| move down in menu | `menu.deprioritise` | none |
| move up in menu | `menu.prioritise` | `priority` from 1 to 100 |
| mute menu text | `menu.mute` | none: the colour is the grey `#808080` |
| menu text colour | `menu.textColour` | `colour` |

## Move down in menu

`menu.deprioritise` calls `MenuEntry.setDeprioritized(true)` on each ground
item entry of the stack, as the core plugin does (see
[menu.md](../ground-items/menu.md)).
The entries go below "Walk here", so a left click never takes the item. The
node does not remove an entry, and it does not add one, because the hub
rules forbid the removal of menu entries. The hub accepts a change of
order: the core plugin and `loot-filters` both move entries down, and
`loot-filters` also sorts the item entries (see
[menu.md](../ground-items/menu.md#what-the-precedents-allow)).

## Move up in menu

`menu.prioritise` gives each ground item entry of the stack a priority. A
stack with no priority has 0. A higher priority goes higher in the menu.

```
before:  Take Coins · Take Bones · Take Rune      (top of the menu last)
Rune has priority 0, Bones has priority 5
after:   Take Coins · Take Rune · Take Bones      Bones is now the top item
```

- **Only among the item entries.** The sort takes each contiguous run of
  ground item entries in the menu array, and sorts it on its own. An
  entry never moves across an entry of another type. So an item never
  goes above an NPC, an object, a player, or "Walk here". When the run is
  at the top of the menu, the top item is the left-click option.
- **The entry types** are the five "option" types, `EXAMINE_ITEM_GROUND`,
  and `WIDGET_TARGET_ON_GROUND_ITEM`. So the Examine and the Use entry of
  an item move with its Take entry.
- **The sort is stable.** Entries with the same priority keep the order of
  the client. With no prioritised stack, the menu does not change.
- **"Move down" wins.** A deprioritised entry is not in a run, so the sort
  does not move it.
- **Two stacks behind one entry.** An entry names the world view, the item
  ID, and the tile, not the stack. When two stacks of the same item on one
  tile have different priorities, their entries get the highest one.
- **Text colours stay.** The sort ends before the menu opens. The menu text
  code keeps a reference to each entry, not its position, so a moved entry
  keeps its colour.

The plugin sorts in `onPostMenuSort`, only when the menu is not open:

```
PostMenuSort ─▶ menu open? ─▶ stop
             ─▶ no ground item entry? ─▶ stop
             ─▶ key → the highest priority, from the stacks with a priority
             ─▶ MenuOrder.sortItemRuns ─▶ order changed? ─▶ setMenuEntries
```

- `MenuOrder.sortItemRuns` has no I/O, so the unit tests reach it.
- The event comes after the client sort and before the client reads a
  click (see [menu.md](../ground-items/menu.md#the-api)).
- **With `loot-filters`.** `loot-filters` also sorts the item entries, in
  `onClientTick`. If a user runs both plugins, one sort can replace the
  other. Which one wins is Not verified.

## The menu text

`menu.mute` and `menu.textColour` set one property, the colour of the menu
text. So when both apply to a stack, the lower filter wins, and in one graph
the later node wins, as for each other style (see
[README.md](./README.md#the-order-of-filters)). "Mute" is a fixed grey, so
that a user does not have to choose one.

The colour applies to the option and to the name of each ground item entry
of the stack, for example "Take" and "Coins". It applies only in the open
menu, and only to an entry that the mouse does not hover. So the hovered
entry shows the hover colour of the game, and the top-left text, which is
the entry under the mouse, keeps its usual colours.

```
"Take"               ──▶ "<col=808080>Take"
"<col=ff9040>Coins"  ──▶ "<col=808080>Coins"
```

- `MenuText.colour` removes each `<col=…>` and `</col>` tag, then puts one
  colour tag at the start. It has no I/O, so the unit tests reach it.
- The text has no closing tag, the same as the text of the game. The core
  Ground Items plugin finds the colour of a name by the last `>` of the
  text, so a closing tag makes it cut the name in the wrong place. (Source)
- The core plugin colours a name in `MenuEntryAdded`. Our colour comes
  later, so it replaces the colour of the core plugin. The hovered entry
  gets the text of the core plugin back.
- The nodes do not add, remove, or move an entry.

The plugin changes the text in three steps:

```
MenuOpened    ─▶ keep the original text and the colour of each coloured entry
BeforeRender  ─▶ menu closed? ─▶ forget the kept entries
              ─▶ find the hovered entry; the same as last frame? ─▶ stop
              ─▶ hovered entry: the original text; each other: the colour
```

- `MenuHover.index` finds the hovered entry as the core Interact Highlight
  plugin does: a header of 19 px, rows of 15 px, and the array from the
  bottom row to the top row. It gives -1 for the header, outside the rows,
  and beside the menu. It has no I/O, so the unit tests reach it. (Source:
  `InteractHighlightOverlay.hoveredMenuEntry`)
- `MenuOpened` has `@Subscribe(priority = -1)`, so it runs after a plugin
  that changes the menu at the default priority.
- That a `MenuEntry` object stays the same while the menu is open is Not
  verified. The in-game test of 2026-12-20 is the evidence.
- A menu that scrolls is not covered. The core plugin does not cover it
  either.
