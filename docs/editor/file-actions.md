# Edit as JSON, save, close, and delete

This page tells what the editor does with the filter file: the JSON view,
a save, a close of the window, and a delete of the filter.

## Edit as JSON

"Edit as JSON" shows the whole file in a text area. OK puts the text into
the editor, if it is a JSON object. A file that is not a JSON object opens
in this view, so the user can fix it.

## Save

Save sends the file to the background executor, which writes it and loads
it with `FilterLibrary.trySave`. That gives a `SaveResult` to the Swing
thread:

| Result | Save state | Status line |
| --- | --- | --- |
| The file is written and loads | "Saved" | The graph summary |
| The file is written, but does not load | "Saved" | "Saved, but the filter does not load:" and the load errors |
| The write fails with an `IOException` | "Unsaved changes" | "Not saved. The file cannot be written:" and the reason |

The file is saved also with load errors, so no work is lost. After a
failed write, the editor keeps the last saved text. So the changes stay
unsaved, and the close warning still protects them.

## Close

The close button of the window checks the save state first:

- If the graph has no unsaved changes, the window closes.
- If the filter tab or a template tab has unsaved changes, a warning
  asks "This window has unsaved changes. If you close the editor now, you
  lose them." The buttons are
  "Close without saving" and "Keep editing". "Keep editing" is the
  default. Esc, or the close button of the warning, also keeps the window
  open.

Before the check, the editor applies the text field that has the focus.
So a setting that the user typed, but did not apply with Enter, counts as
an unsaved change.

`EditorClose.closes(clean, ask)` makes the decision, and
`EditorCloseTest` tests it. "Delete filter" and `shutDown()` dispose of
the window without the warning.

## Delete filter

"Delete filter" asks "Delete the filter 'Runes'? You cannot undo this."
Yes closes the window and deletes the filter for good:

```
client thread: FilterStates.forget(file)     the state leaves memory
executor:      FilterLibrary.delete(file)    filters/<file>, its entry in order.json
               StateFiles.delete(file)       state/<each account>/<file>
               publish()                     the sidebar row and the filter go away
```

The state leaves memory first, so the periodic save cannot write the
state file again. The executor runs one task at a time, so a save that
started earlier ends before the delete.
