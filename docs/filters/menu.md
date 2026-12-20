# The menu nodes

The menu nodes change the right-click menu entries of a stack. Each node
has the input `when`: boolean, and no output. No menu node adds, removes,
or moves an entry to the top.

| Node | `type` | Settings |
| --- | --- | --- |
| menu priority | `menu.deprioritise` | none |
| mute menu text | `menu.mute` | none: the colour is the grey `#808080` |
| menu text colour | `menu.textColour` | `colour` |

## Menu priority

`menu.deprioritise` calls `MenuEntry.setDeprioritized(true)` on each ground
item entry of the stack, as the core plugin does (see
[existing-plugins.md](../ground-items/existing-plugins.md#how-it-changes-the-menu)).
The entries go below "Walk here", so a left click never takes the item. The
node does not remove an entry, and it does not add one, because the hub
rules forbid the removal of menu entries. That a change of order is
acceptable is not verified with the hub reviewers.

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
