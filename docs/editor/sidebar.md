# The sidebar panel

This page tells what the sidebar panel shows, and what each control does.
The code is in `HighlighterPanel`.

```
┌───────────────────────────────┐
│ Highlighter                   │
│ Filters run from top to       │
│ bottom. A stop ends its own   │
│ group only.                   │
│ [+ New group]  [Import]       │
├───────────────────────────────┤
│ ⠿ ▾ foo bar         2  [+][⋯] │  a group header
│   ⠿ ☑ Clues             [✎]   │
│       Stop                    │
│   ⠿ ☑ Runes             [✎]   │  orange: open in the editor
│       Pass · editing          │
│ ⠿ ▸ Rares           3  [+][⋯] │  collapsed: its rows are hidden
│ ⠿ ▾ Empty           0  [+][⋯] │
│   ┊ No filters. Drag a      ┊ │  the drop area of an empty group
│   ┊ filter here, or click +.┊ │
├───────────────────────────────┤
│ help: the lower filter wins,  │
│ a stop ends its group, drag   │
│ Watching the filters folder   │
└───────────────────────────────┘
```

## The controls

| Control | Action |
| --- | --- |
| + New group | Adds an empty, open group at the bottom, named "New group" (or "New group 2" when that is taken). Its name field opens at once, with the text selected. |
| Import | Opens `Filepath.Chooser`, then copies the chosen file into `filters/` with a free file name, at the bottom of the last group. |
| ⠿ on a header | Drag it up or down. An orange line shows the new place between groups. Release to move the group with its filters. |
| ▾ / ▸ | Collapses or expands the group. A collapsed group still runs. |
| The group name | A double-click opens the name field. |
| The number | The number of filters in the group. |
| + on a header | Asks for a name, then saves an empty filter at the bottom of that group. |
| ⋯, or a right-click on a header | Opens the group menu (below). |
| ⠿ on a row | Drag it to a place in any group. An orange line shows the place. Over a collapsed group or an empty group, an orange box shows that the filter goes to the bottom of that group. |
| ☑ | Turns the filter on or off. |
| ✎ | Opens the filter in the editor. |

Each change writes `order.json` at once (see
[format.md](../filters/format.md#orderjson)).

## The group menu

| Item | Action |
| --- | --- |
| Rename | Opens the name field. |
| New filter in this group | The same as `+` on the header. |
| Move group up, Move group down | A second way to move a group, for a user who does not drag. The first group has no "up", and the last group has no "down". |
| Delete group… | Asks first. With only one group, the menu has no move items and no delete. |

- **The name field.** Enter, or a click out of the field, keeps the name.
  Escape puts back the old name. A bad name shows the reason in red under
  the header, and the field stays open: "Type a name for the group.", "The
  name can have 40 characters at most.", or "A group with this name
  exists." The panel checks the name with `GroupNames.problem`, and
  `FilterLibrary.renameGroup` checks it again.
- **Delete group.** The dialog says "Delete the group 'Bank'? Its 4
  filters move to 'Inventory'. No filter is deleted." The buttons are
  "Delete group" and "Cancel". The filters go to the bottom of the group
  above, or to the top of the group below for the first group. No filter
  file is deleted.

## The rows

- Each row shows the name of the filter, or its file name if it has no
  name. The line under it gives the flow (`Pass` or `Stop`), `Off` for a
  filter that is off, or `Error`.
- A row with an error has a red border, and shows the first error under
  its name. The last good version of that filter still runs.
- A row whose filter is open in the editor has an orange border and the
  word `editing`. `HighlighterPlugin` tells the panel each time an editor
  window opens or closes.
- A drag of a row calls `PanelActions.moveFilter(file, group, index)`. A
  drag of a header calls `PanelActions.moveGroup(name, places)`.
- A help box under the groups tells the order rule, the stop rule, and the
  drag.
- `FileNames.free(name, taken)` makes the file name: lower case, each run
  of other characters as `-`, then `-2`, `-3` for a name that is taken.
- The panel is a `PluginPanel` with a `NavigationButton`. `shutDown()`
  removes it.
- The colours come from `ui.Theme`, which uses the RuneLite `ColorScheme`
  where one fits. The small icons come from `ui.Icons`, which draws them,
  so the plugin holds no image files for them.
