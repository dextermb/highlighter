# The sidebar panel

This page tells what the sidebar panel shows, and what each control does.
The code is in `HighlighterPanel`.

```
┌───────────────────────────────┐
│ Highlighter                   │
│ Filters run from top to bottom│
│ [+ New]  [Import]            │
├───────────────────────────────┤
│ ⠿ ☑ Clues                 [✎] │
│     Stop                      │
│ ⠿ ☑ Runes                 [✎] │  orange: open in the editor
│     Pass · editing            │
│ ⠿ ☐ Junk                  [✎] │
│     Off · stop                │
│ ⠿ ☑ Broken                [✎] │  red border
│     Error                     │
│     Node 'weight': unknown …  │
├───────────────────────────────┤
│ help: the lower filter wins,  │
│ drag the handle               │
│ Watching the filters folder   │
└───────────────────────────────┘
```

| Control | Action |
| --- | --- |
| + New | Asks for a name, then saves an empty filter with a free file name. |
| Import | Opens `Filepath.Chooser`, then copies the chosen file into `filters/` with a free file name. |
| ⠿ (handle) | Drag it up or down. An orange line shows the new place. Release to move the filter, and write `order.json`. |
| ☑ | Turns the filter on or off, and writes `order.json`. |
| ✎ | Opens the filter in the editor. |

- Each row shows the name of the filter, or its file name if it has no
  name. The line under it gives the flow (`Pass` or `Stop`), `Off` for a
  filter that is off, or `Error`.
- A row with an error has a red border, and shows the first error under
  its name. The last good version of that filter still runs.
- A row whose filter is open in the editor has an orange border and the
  word `editing`. `HighlighterPlugin` tells the panel each time an editor
  window opens or closes.
- A drag calls `PanelActions.move(file, places)`.
- With no filters, the panel says "No filters yet. Click New, or put a
  .json file in the filters folder."
- A help box under the rows tells the order rule and the drag.
- `FileNames.free(name, taken)` makes the file name: lower case, each run
  of other characters as `-`, then `-2`, `-3` for a name that is taken.
- The panel is a `PluginPanel` with a `NavigationButton`. `shutDown()`
  removes it.
- The colours come from `ui.Theme`, which uses the RuneLite `ColorScheme`
  where one fits. The small icons come from `ui.Icons`, which draws them,
  so the plugin holds no image files for them.
