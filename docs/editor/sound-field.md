# The sound field

This page tells how the user chooses and plays the sound of a Sound node.
The code is in `SoundField`, `SoundNames`, and `SoundTree`.

The setting `soundId` of a Sound node shows a search field and a Play
button, not a number field.

```
Sound
┌ ⌕ Coins jingle 1            2114 ┐ [▶]
├ Coin single 1               2112 ▶ ┤   the list scrolls, 8 rows in view
├ Coins jingle 1              2114 ▶ ┤   orange: the active row
├ Coins                       2115 ▶ ┤
└ 13,562 sounds                      ┘
```

- At rest, the field shows the name of the sound and its ID. An ID with
  no name shows "No name".
- The field and its Play button have a fixed width of 280 pixels, the
  width of the settings column. At rest, a name that is too long ends
  with "…" (`TextFit.fit`), and the tooltip shows the full name. When the
  field gets focus, it shows the full name. A row of the list also cuts a
  long name, so the ID and ▶ stay in view.
- When the field gets focus, it selects its text and opens the list. The
  list holds each sound in ID order (`SoundNames.all`). The chosen sound
  is the active row, in the middle of the view, so the sounds near it in
  ID order show above and below it. An ID with no name gets a "No name"
  row at the top, and that row is active.
- To type replaces the text, and the list then holds the matches only,
  500 at most. `SoundNames.search` gives them: for a text, the names that
  start with it, then the names that hold it. For digits, the exact ID,
  then the IDs that start with those digits. Each group is in ID order.
  The first match is active. To delete all the text shows the full list
  again.
- A number from 0 to 65535 with no name gets a "No name" row at the top,
  because a new game sound has a number before the file has its name.
- ↑ and ↓ move the active row. Enter chooses it. Esc closes the list and
  shows the chosen sound again. To leave the field does the same. With the
  list closed, ↓, ↑, or a click in the field opens it again.
- A click on a row chooses it. A click on the ▶ at the right end of a row
  plays that sound, and the list stays open.
- Play plays the chosen sound at the volume of the node. The button is
  orange for 1.4 seconds. `HighlighterPlugin` plays it on the client
  thread with `client.playSoundEffect(id, volume)`, so the sound plays
  also when the game sounds are muted (see
  [decisions/editor.md](../decisions/editor.md#the-sound-field)).
  The alert of the node uses the same call.
- A choice saves the number in the graph, as a typed number did before.

## Flat list or folders

```
├ ▸ animationrefresh             4 ┤
├ ▾ interfaces                  11 ┤
├   ▾ grandexchange              7 ┤
├       Ge trade ok         3925 ▶ ┤   orange: the active row
└ 13,562 sounds                      ┘
```

- The RuneLite settings of the plugin have the switch "Sound list in
  folders", under the three charge switches (config group `highlighter`,
  key `soundListFolders`). It is off by default, so the list is flat. It is
  the same for all Sound nodes. The list reads it each time it opens.
- A folder row shows ▸ (closed) or ▾ (open), the folder name, and the
  number of sounds in it and in its child folders. Each level has a
  larger indent. In a folder, the child folders come first, then the
  sounds. The last top folder, "No folder", holds the named sounds that
  no folder holds.
- A sound row is the same as in the flat list, with the name from
  `sounds.tsv`.
- When the list opens, only the folders on the path of the chosen sound
  are open, and the chosen sound is the active row.
- ↑ and ↓ move the active row. → opens a closed folder, or moves to the
  first child of an open folder. ← closes an open folder, or moves to the
  parent folder. Enter on a folder opens or closes it. A click on a
  folder row does the same.
- To type gives the flat list of matches in both views. To delete all the
  text shows the folders again.
- If the plugin has no folders, the list is flat, also when the switch
  is on. The folders come from a table of the game (see
  [sound-folders.md](./sound-folders.md)).

## The volume

```
Volume
[━━━━━━━━━━━━━━━━━●━━━━━━]  75%
```

- The setting `volume` shows a slider from 1% to 100%, and the value
  next to it. The default is 75%. A node with no `volume` in the file
  shows 75%.
- The value changes while the user drags. It saves in the graph when the
  user releases the slider, or for each step of an arrow key.
- `SoundVolume.toClient` changes the percent to the volume of the client,
  0 to 127. The Javadoc of `playSoundEffect(id, volume)` says that the
  volume applies when the game sounds are muted. When they are on, the
  volume of the player applies. The hint of the node says so.
- The names come from `sounds.tsv` in the plugin jar (see
  [development.md](../development.md#the-sound-names)).
