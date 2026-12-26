# The sound folders

This page tells where the folders of the sound list come from, and how
the plugin reads them. The code is in `SoundFolders`, `SoundFolder`,
`SoundTree`, and `HighlighterPlugin.readSoundFolders`. What the user
sees is in [sound-field.md](./sound-field.md#flat-list-or-folders).

## The Synth table

The game has a DB table of sound folders, `DBTableID.Synth` (table 88).
A read of the local game cache on 26 December 2026 gave these facts:

| Column | Constant | What it holds |
| --- | --- | --- |
| 0 | `COL_NAME` | The folder name, for example `grandexchange`. |
| 1 | `COL_SUB_MENU` | The rows of the child folders. |
| 2 | `COL_SYNTH` | The sounds of the folder, each as a pair of a name and an ID. |
| 3 | `COL_PARENT_DIRECTORY` | The row of the parent folder. The root has none. |

- Each row is one folder. The table has 668 rows and 11,471 sounds.
- `sounds.tsv` has 13,562 names, so about 2,100 named sounds are in no
  folder.
- One row, `synth`, has no parent. It is the root, and each path starts
  with it, so the list does not show it. Its one sound, `default` (2741),
  shows at the top level.
- The names are internal names, in lower case with no spaces. The list
  shows them as they are, because the plugin cannot split them into
  words.

Examples of the paths, without the root:

```
interfaces > grandexchange       3925 ge_trade_ok, 3924 ge_collect_coins
atmospherics > market            2112, 2114, 2115, 2116
skills > sailing > jobboard      10791 sailing_coins_02
```

## The read

The API has no call that reads a whole row. So the plugin calls
`client.getDBTableRows(DBTableID.Synth.ID)`, and then
`client.getDBTableField(row, column, tupleIndex)` for each column of each
row, on the client thread.

- `COL_NAME` and `COL_PARENT_DIRECTORY` use `tupleIndex` 0.
- `COL_SYNTH` uses `tupleIndex` 1, because the cache holds each pair as
  (name, ID). This is not verified in the game yet.
- The tree uses the parent links, not `COL_SUB_MENU`.

```
editor opens ──▶ HighlighterPlugin.readSoundFolders   (once, client thread)
                   │  getDBTableRows, getDBTableField
                   ▼
                 SoundFolders.read(rows, field, names)  pure: the tree
                   │                                    without the root,
                   ▼                                    and "No folder"
                 soundFolders (volatile field)
                   ▼
SoundField ──▶ SoundTree ──▶ the visible rows of the list
```

- The read starts when an editor window opens, and runs one time. If it
  gives no rows, or it throws, the next editor window tries again. The
  result stays until the plugin stops.
- `SoundFolders.read` takes the table through the interface `DbField`, so
  a test gives it a fake table. Folders are in name order. Sounds are in
  ID order, with the names of `sounds.tsv`. The named sounds that no
  folder holds go in a last top folder, "No folder".
- After the read, a `DEBUG` log line gives the number of rows, the
  sounds in all, and the sounds in "No folder". If the sounds in "No
  folder" are all 13,562, the `tupleIndex` of `COL_SYNTH` is wrong.
