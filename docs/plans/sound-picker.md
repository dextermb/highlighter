# Sound picker

**Status:** the search field and the Play button are done, and a test in
the game passed. `docs/editor.md` ("The sound field") and
`docs/decisions.md` (43 to 46) hold what is true. This plan keeps only the
open questions, which are possible later work.

## Open questions

1. Must the alert of the Sound node also use `playSoundEffect(id, volume)`,
   so that it plays when the game sounds are muted?
2. A "Recently heard" list from `SoundEffectPlayed`, so that a user can
   hear a sound in the game and then choose it.
3. Categories from the `Synth` DB table (`DBTableID.Synth`, 668 rows,
   columns `NAME`, `SUB_MENU`, `SYNTH`, `PARENT_DIRECTORY`). Not verified
   in the game.
4. A keyboard way to play the active row of the list. Today only a mouse
   click on ▶ plays a row.
