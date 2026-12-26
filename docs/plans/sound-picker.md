# Sound picker

**Status:** built, waiting for a test in the game. The volume slider
(Part A) and the flat list or folders (Part B) are in the code.
`docs/editor/sound-field.md`, `docs/editor/sound-folders.md`, and
`docs/decisions/editor.md` (43 to 46, and 103 to 110) hold what is true.
This plan keeps only the tests in the game. Delete it when they pass.

## Resolved

1. **The alert uses `playSoundEffect(id, volume)`.** Yes, with a volume
   for each Sound node.
2. **No "Recently heard" list.** Rejected.
3. **No keyboard way to play the active row.** Rejected.
4. **The volume is a slider, in percent.** Rejected: the four levels of
   `SoundEffectVolume`.
5. **The list can show folders.** A switch in the plugin settings,
   "Sound list in folders", changes the view.

## Test in the game: the volume slider

1. Mute the game sounds. Make an item drop that a Sound node matches.
   The sound plays.
2. Set the slider to 10%, then to 100%. Play and the alert both change.
3. Unmute the game sounds. Move the slider. Write down if the volume
   changes. This tells if the game volume wins (decision 45).
4. Load a filter that was saved before this change. It loads, and the
   slider shows 75%.

## Test in the game: flat list or folders

1. Open the editor and a Sound node. Look for the `DEBUG` log line "Read
   668 rows of the sound folder table: 13,562 sounds in all, ...". The
   number in "No folder" must be near 2,100. The first test gave "Could
   not read the sound folder table", because a missing column throws in
   the client. The read now catches it.
2. In the plugin settings, "Sound list in folders" is under "Track
   Barrows wear". Turn it on. Open the list. The folders show, and the
   path to the chosen sound is open.
3. Open `interfaces` and then `grandexchange`. `Ge trade ok` (3925) is
   there. Play it.
4. Use ↑, ↓, →, ←, and Enter to move in the tree and to choose a sound.
5. Type "coins". The list is flat. Delete the text. The folders show
   again.
6. Close and open RuneLite. The list opens in the view that you chose.
7. Open "No folder". It holds sounds.
8. Turn the switch off. Open the list again. It is flat.
