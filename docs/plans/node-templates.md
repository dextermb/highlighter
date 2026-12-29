# Node templates

**Status:** built on the branch `node-templates`, and waiting for the
manual test. No merge into master until the user confirms it in the
development client. The specification is in `docs/templates.md`.

## The manual test

The user runs `./gradlew run` and checks each workflow:

- **Create:** select 2 or more nodes → right-click → "Save as
  template…", or the button in the inspector → the popover: the name,
  the counts, the link box → "Save template".
- **Insert:** the Templates tab → select a card → "Insert into <filter>"
  or Enter → the filter tab, the nodes at the centre, selected. "Insert
  as plain nodes" gives nodes with no `link`.
- **Use:** the dashed frame and its tab. A click on the tab selects all
  of the instance. The inspector shows the lock card and locked settings.
- **Locks:** a wire drag that changes an inner wire does not start, and
  the status line says why. A delete of part of an instance asks
  "Cancel", "Decouple, then delete", or "Delete N nodes".
- **Update:** "Edit template" → the template tab → edit → "Save
  template" → the confirm with the list of filters → "Save and update".
- **Old:** an instance with an older version, or with no template, shows
  the bar over the canvas.
- **Decouple:** the inspector → "Decouple instance…" → the confirm. Undo
  brings the link back.
- **Delete, rename:** the detail panel of the Templates tab, and the
  toolbar of a template tab.
- **Tabs:** Ctrl+Page Down and Ctrl+Page Up, the close button of a
  template tab, and the close warning of the window.

And these edge cases:

- a filter open with unsaved changes during a template save;
- a template file deleted outside the plugin;
- two instances of one template in one filter;
- a click on a filter under "Used in N filters", in the Templates tab and in a template tab, for the filter of this window and for another filter;
- "Edit template" in a second window;
- undo after an insert and after a decouple.
