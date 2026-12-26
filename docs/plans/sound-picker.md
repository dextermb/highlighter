# Sound picker

**Status:** in progress. Part A (the volume slider) is built, and
waits for a test in the game. Part B (flat list or folders) is next.
`docs/editor/sound-field.md` and `docs/decisions/editor.md` (43 to 46,
and 103 to 106) hold what is true.

## Resolved

1. **The alert uses `playSoundEffect(id, volume)`.** Yes. The alert of a
   Sound node plays also when the game sounds are muted. Each Sound node
   gets its own volume setting, because one fixed volume is not correct
   for all alerts.
2. **No "Recently heard" list.** Rejected.
3. **No keyboard way to play the active row.** Rejected. A click on ▶
   stays the only way.
4. **The volume is a slider, in percent.** Rejected: the four levels of
   `SoundEffectVolume` (32, 64, 96, 127), because a user cannot set a
   value between them.
5. **The list can show folders.** A toggle in the sound list changes it
   from a flat list to a folder tree, and back. The folders come from the
   `Synth` table (see "The Synth table" below).

## Part A: the volume slider

Built. See `docs/editor/sound-field.md#the-volume`. What is still ahead:

### Test in the game

1. Mute the game sounds. Make an item drop that a Sound node matches.
   The sound plays.
2. Set the slider to 10%, then to 100%. Play and the alert both change.
3. Unmute the game sounds. Move the slider. Write down if the volume
   changes. This tells if the game volume wins (decision 45).
4. Load a filter that was saved before this change. It loads, and the
   slider shows 75%.

## Part B: flat list or folders

### The Synth table

The table is `DBTableID.Synth` (table 88). A read of the local game cache
(`~/.runelite/jagexcache`, 26 December 2026) gives these facts:

- Each row is one folder. `NAME` is the folder name. `SUB_MENU` holds the
  child folders. `SYNTH` holds the sounds of the folder, as pairs of a
  name and an ID. `PARENT_DIRECTORY` holds the parent folder.
- The table has 668 folders and 11,471 sounds. `sounds.tsv` has 13,562
  names, so about 2,100 named sounds are in no folder. One ID is in two
  folders.
- The table has one root row, `synth`. The list does not show it,
  because each path starts with it. The root holds one sound, `default`
  (2741), which shows at the top level. The top level also has 25
  folders: `animationrefresh`, `areas`, `armour`, `atmospherics`,
  `bosses`, `deadman`, `doorsandopenables`, `equipsounds`,
  `holidayevents`, `interfaces`, `leagues`, `macroevents`, `magic`,
  `minigames`, `miscscenery`, `npc`, `other`, `poh`, `quest`, `raids`,
  `shields`, `skills`, `speedrunning`, `weapons`, and
  `wildernessbossrework`.
- The folder names are internal names, in lower case with no spaces.

Examples of the paths:

```
interfaces > grandexchange
    3924  ge_collect_coins
    3925  ge_trade_ok              the default sound of a Sound node
atmospherics > market
    2112  coin_single_1
    2114  coins_jingle_1
    2115  coins
    2116  counting_coins_1
skills > sailing > jobboard
   10791  sailing_coins_02
quest > 100thquest > dwarf_dupe1
    1015  100_drop_coin
```

The plugin reads the table in the game, on the client thread, with
`client.getDBTableRows(DBTableID.Synth.ID)` and
`client.getDBTableField(row, column, tupleIndex)`. The API has no call
that reads a whole row. The hub builds the plugin, so a read at build
time is not possible.

### The workflow

```
Sound
┌ ⌕ Coins jingle 1            2114 ┐ [▶]
├ ▸ animationrefresh               ┤
├ ▾ atmospherics                   ┤
├   ▾ market                       ┤
├       Coin single 1         2112 ▶ ┤
├       Coins jingle 1        2114 ▶ ┤   orange: the active row
├       Coins                 2115 ▶ ┤
└ 13,562 sounds        [Flat│Folders] ┘
```

- **The toggle.** The footer of the list has a toggle with two states,
  "Flat" and "Folders". A click changes the list at once. The list stays
  open, and the active sound stays active.
- **The state is kept.** The plugin keeps the state in a hidden config
  item, `soundListFolders` (default `false`, so flat). The state is the
  same for all Sound nodes and stays after a restart. A new key needs no
  migration.
- **Folder rows.** A folder row shows ▸ (closed) or ▾ (open), the folder
  name, and the number of sounds in it and in its child folders. Each
  level has a larger indent. Folders are in name order. In a folder, the
  child folders come first, then the sounds, in ID order.
- **Sound rows.** A sound row is the same as in the flat list: the name
  from `sounds.tsv`, the ID, and ▶. The list does not show the names of
  the `Synth` table, so a sound has the same name in both views.
- **Sounds in no folder.** The last top folder, "No folder", holds the
  named sounds that the table does not have.
- **When the list opens,** the folders on the path of the chosen sound
  open, and the chosen sound is the active row, in the middle of the
  view. All other folders are closed. A sound that is in two folders
  opens in the first folder in name order.
- **The keyboard.** ↑ and ↓ move the active row. → opens a closed folder.
  On an open folder, → moves to its first child. ← closes an open folder.
  On a sound or a closed folder, ← moves to the parent folder. Enter on a
  folder opens or closes it. Enter on a sound chooses it. Esc closes the
  list, the same as today.
- **The mouse.** A click on a folder row opens or closes it. A click on
  a sound row chooses it. A click on ▶ plays the sound.
- **Typed text.** To type gives the flat list of matches in both views,
  the same as today. To delete all the text shows the folder tree again.
- **No table.** If the read gives no rows, the toggle is off and the
  list is flat. The tooltip of the toggle says "The game has not loaded
  the sound folders."

### Decisions (proposed)

- **The plugin reads the table one time.** It reads it on the client
  thread when the editor first opens, and keeps the result until the
  plugin stops. The read is about 668 rows × 4 columns of calls.
  Rejected: a resource file made from the cache, because the folder
  data changes with each game update.
- **The folder names stay as the game gives them.** A name such as
  `grandexchange` has no spaces, so the plugin cannot split it into
  words. Rejected: a hand list of readable names, because 668 names need
  care at each game update.
- **Search stays flat.** A match list with folder rows is hard to read,
  and the user who types already knows the name.
- **The toggle is in the list, not in the plugin settings.** The user
  sees it where the choice matters.

### Data flow

```
editor opens
   │
   ▼
clientThread.invoke ── client.getDBTableRows(88)
   │                   getDBTableField(row, COL_NAME, 0)
   │                   getDBTableField(row, COL_SUB_MENU, 0)
   │                   getDBTableField(row, COL_SYNTH, 1)        the IDs
   │                   getDBTableField(row, COL_PARENT_DIRECTORY, 0)
   ▼
SoundFolders.read(rows, field)      pure: builds the tree, drops the root
   │
   ▼  SwingUtilities.invokeLater
SoundField ── SoundTree.rows(folders, names, open)   the visible rows
   │
   ▼
toggle ─▶ config soundListFolders
```

The value of `tupleIndex` for `COL_SYNTH` is not verified. The cache
holds each pair as (name, ID), so index 1 must give the IDs. The test in
the game must confirm it.

### The build

1. `SoundFolders` (package `sound`): `read(List<Integer> rows,
   DbField field)`, where `DbField` is `(row, column, tupleIndex) ->
   Object[]`. It gives the folder tree without the root, and adds
   "No folder" from `SoundNames`. `path(int soundId)` gives the folders
   to the sound.
2. `SoundTree` (package `sound`): `rows(SoundFolders, SoundNames,
   Set<Folder> open)` gives the visible rows, each with its depth and a
   folder or a sound. `parent(row)` and `firstChild(row)` serve the
   keyboard.
3. `HighlighterPlugin`: the read on the client thread, with
   `client::getDBTableField` as the `DbField`. The hidden config item
   `soundListFolders` in `HighlighterConfig`.
4. `EditorWindow` and `EditorView` pass the folders and the toggle state
   to `SoundField`, as they pass `SoundNames` today.
5. `SoundField`: the toggle in the footer, folder rows with ▸ and ▾, and
   the keys → and ←. The list model takes its rows from `SoundTree` in
   folder view.

### Seams for the tests

- `SoundFolders.read` with a fake `DbField` of four rows (a root, two
  folders, one child folder): the root is not in the tree, the root's
  sound is at the top level, and the child folder is under its parent.
- `SoundFolders.read`: a named sound that no folder holds is in
  "No folder". A read with no rows gives an empty tree.
- `SoundFolders.path(3925)` gives `interfaces`, then `grandexchange`.
  A sound in two folders gives the first folder in name order.
- `SoundTree.rows`: with no folder open, only the top folders show. To
  open a folder shows its child folders first, then its sounds in ID
  order, one level deeper. The count of a folder holds its child
  folders' sounds.
- `SoundTree.parent` and `SoundTree.firstChild` for ← and →.
- The toggle and the keys in `SoundField` are Swing wiring. The test in
  the game covers them.

### Docs

- `docs/editor/sound-field.md`: the toggle, the folder view, and its
  keys. The page is 45 lines now, so it stays one page.
- A new page, `docs/editor/sound-folders.md`: the `Synth` table, its
  columns, the `tupleIndex` that gives the IDs, and the read on the
  client thread. `docs/editor.md` and the table of `docs/README.md` name
  it.
- `docs/decisions/editor.md`: the decisions above, as 107 and on. Move
  the range of `decisions/items.md` in `docs/decisions.md` again.

### Test in the game

1. Open the editor and a Sound node. Open the list. Click "Folders". The
   folders show, and the path to the chosen sound is open.
2. Open `interfaces` and then `grandexchange`. `ge_trade_ok` (3925) is
   there. Play it.
3. Use ↑, ↓, →, ←, and Enter to move in the tree and to choose a sound.
4. Type "coins". The list is flat. Delete the text. The tree shows again.
5. Close and open RuneLite. The list opens in the view that you chose.
6. Open "No folder". It holds sounds.
