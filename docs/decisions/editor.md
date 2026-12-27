# Decisions: the editor, the menu, the sound field, and groups

Each decision gives the reason for a choice, and the option that was
rejected when the choice was close. The numbers run across all the
pages of [decisions.md](../decisions.md).

## The editor

31. **A preview that the user can turn on and off.** The editor shows the
    result of the open graph for each stack on the ground now.
32. **A drag, with a double-click as a second way.** The design of the
    sidebar and the editor shows a drag. So the sidebar moves a filter with
    a drag of its handle, and the palette adds a node with a drag to the
    canvas. A double-click on a palette type also adds a node, because a
    drag is slow for many nodes.
33. **A filter delete asks first, and takes the saved state.** A dialog
    asks, then the file goes for good. Rejected: a `deleted/` folder. The
    state files of each account go too, so a new filter with the same file
    name does not start with old counters.
34. **Two ownership nodes, both under Item.** "Owned by" (`item.ownership`)
    gives yes or no, and "Ownership text" (`item.ownershipText`) gives a
    word for a label. The yes/no node does not move to Logic: the Logic
    nodes combine inputs, and the heading comes from the type id, so a move
    breaks each saved filter. The names tell the two nodes apart, and the
    palette shows them side by side. The name "Owner" was rejected, because
    it reads as the name of a player.
100. **Only the - and + buttons zoom.** Rejected after a test in the
    client: a scroll zooms at the mouse pointer. It did not work well.
    Java gives a mouse wheel and a two-finger trackpad swipe as the same
    `MouseWheelEvent`, so a swipe zoomed too. Also rejected: a pinch zooms.
    AWT sends a pinch on macOS to `com.apple.eawt.event`. The module
    `java.desktop` contains that package but does not export it, and the
    hub forbids reflection.
101. **Only Space + left drag pans.** A left drag on the empty canvas
    still draws a selection box. Rejected after a test in the client: a
    middle-button drag pans, and Shift + scroll pans sideways. They did
    not work well. Rejected: a left drag pans and Shift + drag draws the
    box, because it changes an action that users know. Rejected: a right
    drag pans, because the menu then opens at the release and not at the
    press.
102. **One more view of room past the nodes.** Without it, a graph that
    fits in the view cannot pan. A node position stays at 0 or more, so no
    saved file changes. Rejected: a canvas with no edge, because each node
    position can then be negative.

## The menu

35. **Mute and menu text colour set one property.** "Mute menu text" is the
    grey `#808080`, and "Menu text colour" is any colour. So the lower
    filter wins, as for each other style. Rejected: mute always wins,
    because that is a second rule that a user must learn.
36. **The option and the name change colour.** A muted entry then looks
    fully faded. Rejected: the name only, which is the default of the core
    Ground Items plugin.
37. **Our menu colour comes after the core plugin.** The colour comes in
    `MenuOpened`, after the core plugin colours a name, and its text has
    no closing tag, so the core plugin can still read it.
38. **No colour on the hovered entry.** The entry under the mouse keeps the
    hover colour of the game, so the user can see which entry a click
    takes. The top-left text with the menu closed is the entry under the
    mouse, so it keeps its usual colours too.
39. **Move up only among the item entries.** The sort never moves an item
    across an entry of another type, so an item never goes above an NPC, an
    object, a player, or "Walk here". `loot-filters` does the same, and the
    hub accepts it (see [menu.md](../ground-items/menu.md)). A move above an
    NPC or an object has no precedent for ground items.
40. **A new node for move up.** `menu.prioritise` is a new type, so each
    saved filter with `menu.deprioritise` still loads. Rejected: one node
    with an "up" or "down" setting, which needs a migration of each saved
    file.
41. **A priority from 1 to 100, with no wire.** A higher number goes higher.
    No negative number, because "Move down in menu" already moves an item
    down. A wired number, for example the stack value, can come later
    without a break of a saved file.
42. **Move down wins, and two stacks take the highest priority.** A
    deprioritised entry is not sorted. An entry cannot tell which of two
    stacks of one item on one tile it takes, so it gets the highest
    priority of the two.

## The sound field

43. **The names come from `SoundEffectID`.** The class
    `net.runelite.api.gameval.SoundEffectID` has a name for almost each
    sound: 13,562 names for the IDs 0 to 13682, in `runelite-api` 1.13.10.
    Rejected: the OSRS Wiki list of sound IDs. It stops at 26 February
    2025, and its licence does not let the plugin copy it.
44. **A resource file, not reflection.** The hub forbids reflection, so
    the plugin cannot read the fields of the class at run time.
    `scripts/sound-names.sh` writes the names into `sounds.tsv`, and the
    file is in the repository (see
    [development.md](../development.md#the-sound-names)). Rejected: a Gradle
    task that writes the file at build time, because the hub builds the
    plugin, and a custom task makes the review harder.
45. **The sound plays when the game sounds are muted.** Play and the
    alert of a Sound node use `playSoundEffect(id, volume)`. The Javadoc
    says that this overload plays "even if the player's sound effect
    volume is muted", and uses the volume of the player when it is not
    muted. So a user always hears the sound that they test, and the alert
    that they set.
46. **The file keeps the number.** The search only helps the user to find
    the ID. A filter file still holds `"soundId": 2114`, so no saved filter
    changes.
103. **Each Sound node has its own volume.** One fixed volume is not
    correct for all alerts. Play uses the volume of the node, so the test
    sounds the same as the alert.
104. **The volume is a slider, in percent from 1 to 100.** A percent is
    easy to read in the file, as an opacity is. 0% is not on the slider,
    because a muted Sound node has no use. Rejected: the four levels of
    `SoundEffectVolume` (32, 64, 96, 127), because a user cannot set a
    value between them.
105. **A missing volume reads as 75%.** Filters saved before the setting
    have no `volume`, and they must load with no error. 75% is 95 of 127,
    near `MEDIUM_HIGH` (96), which Play used before. The editor shows the
    default, and the file gets the value only when the user changes it.
106. **The slider saves on release.** Each save loads the filter again
    for the status line and the preview. So a drag saves one time, not
    one time for each step.
107. **The sound list can show folders.** A switch in the plugin
    settings, under "Track Barrows wear", changes the list from a flat
    list to the folders of the game. Rejected after a review: a toggle in
    the footer of the list, because the choice is a preference that a
    user sets one time, not a control for each search.
108. **The plugin reads the folders in the game, one time.** It reads the
    `Synth` table on the client thread when an editor first opens.
    Rejected: a resource file made from the cache, because the folders
    change with each game update.
109. **The folder names stay as the game gives them.** A name such as
    `grandexchange` has no spaces. Rejected: a hand list of readable
    names, because 668 names need care at each game update.
110. **A search stays flat.** A match list with folder rows is hard to
    read, and a user who types already knows the name.

## Groups

47. **A group is a stop scope only.** A `stop` ends the run of its own
    group, and the next group runs. A group does not limit where its
    filters run, and its name is free text with no meaning to the plugin.
    Rejected: a "Shows on" setting on each group, and a "Place" item
    value from the group names.
48. **Groups are sections of the sidebar.** Each group has a header, with
    its filters under it. Rejected: a group tag on each row of one mixed
    list, because the order of a run is then hard to see.
49. **Each filter is in exactly one group.** There is no "no group" state,
    so the rules have no special case.
50. **The groups are in `order.json`.** The order and the on/off state are
    there already. A filter file stays the same, so an imported filter
    brings no group from another user. Rejected: a `group` field in each
    filter file.
51. **An old `order.json` reads as one group, "Filters".** So a `stop`
    works as it did before groups, with no migration step.
52. **A group has a name and a collapsed state only.** No on/off switch for
    a group. The user turns each filter off.
53. **A delete moves the filters.** They go to the group above, or below
    for the first group. No filter file is deleted, and the last group
    cannot be deleted.
54. **Two ways to move a group.** A drag of the header, or "Move group up"
    and "Move group down" in its menu, as decision 32 gives a second way
    for the palette.
55. **Two calls in the engine.** `applyGroups(groups, item)` runs the
    groups, and `apply(filters, item)` runs one list as one group. Java
    erases `List<Filter>` and `List<FilterGroup>` to one type, so the two
    calls cannot share a name.

## The colour field

128. **A popover with a colour wheel, the same as the list of the sound
     field.** The user asked for it on 2026-12-26. Rejected: the RuneLite
     picker `ColorPickerManager`, because it opens a separate dialog with
     a square, not a wheel.
129. **The plugin draws the wheel itself.** Swing has no colour wheel, and
     `JColorChooser` does not use the RuneLite theme.
130. **The wheel and the slider write the setting at each change.** So
     the user sees the colour on the node and in the preview before they
     choose it. The user chose this on 2026-12-26. Rejected: a write only
     when the popover closes.
131. **No alpha in the popover.** The file holds `#RRGGBB` only, and each
     colour with an opacity has its own opacity setting.

## One look across the editor

166. **The settings panel shows the wires of a node** (the user,
     2026-12-27). It is Option B of three designs. Rejected: one that
     fixes the contrast and the focus but shows no wires, and one with
     tabs, because the tabs put the preview behind a click.
167. **A grey glyph for each category, not a coloured dot.** Thirteen
     hues cannot each stay 15° away from the accent, the warning, the
     danger, the good green and the four type colours. So colour keeps
     its meaning for a type, the selection, a warning and a danger.
168. **A shape for each port type.** Rejected: a type word on each input
     row, because a node of 180px has no room for it.
169. **An idle node keeps its height.** The badge "No effect" in the
     header replaces the note row. So no wire end moves when a node
     becomes idle, and no saved position changes.
170. **`Theme.FIELD_LINE` for the border of each control.** It has the
     value of `Theme.HANDLE`, but its name gives its role. `#3a3a3a` was
     1.38:1 to 1.53:1, under the 3:1 of WCAG 1.4.11.
171. **One focus ring in the shared buttons.** `FilledButton`,
     `FilledToggle` and `Switch` paint it, so each control that uses them
     gets it.
172. **The wires of the selection are 3px, and the others go to 35%.**
     With no selection, each wire is 2px and opaque, as before.
173. **A slider for each number range.** `NodeCatalog.range` gives the
     range, and a test loads both ends, as for the choices.
174. **One help text for the palette and the inspector.** `NodeHelp`
     gives the first sentence and the rest.
175. **The fold state of the palette, the hover and the wire emphasis are
     in memory only.** The filter file does not change.
176. **Tab and Shift+Tab move the selection in file order** (the user,
     2026-12-27). Rejected: an arrow key to the nearest node in a
     direction, because "nearest" changes when a node moves.
177. **No accessible tree for the canvas** (the user, 2026-12-27). The
     selected node shows the orange outline, the canvas scrolls to it,
     and the inspector names it with its wires. Rejected: an accessible
     child for each node, because it is the largest change. A screen
     reader reads the node in the inspector, not on the canvas.
178. **One undo puts back a disconnect** (the user, 2026-12-27). The ×
     handle makes a disconnect one click, so it must be easy to undo.
179. **A menu node has the glyph of "Style and menu"** (the user,
     2026-12-27). Before, it had the colour of Place.
180. **The palette stays 220px wide** (the user, 2026-12-27). The longest
     name, "Can have charges", fits.
181. **Each palette group is open in a new window, and a search opens
     each group with a result** (the user, 2026-12-27).
182. **The canvas hint is in the status line** (the user, 2026-12-27). No
     node can cover it there.
