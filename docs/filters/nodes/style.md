# The style nodes

This page tells the settings of each style node, and how the despawn
countdown shows. The ports of each node are in
[nodes.md](../nodes.md#the-ports).

| Node | `type` | Settings |
| --- | --- | --- |
| text colour | `style.textColour` | `colour` |
| text background | `style.textBackground` | `colour`, `opacity` from 0 to 100 |
| border | `style.border` | `colour`, `width` from 1 to 10 |
| ground marker | `style.groundMarker` | `fillColour`, `fillOpacity` from 0 to 100, `outlineColour` |
| label | `style.label` | `text`. A text wired into the input `text` replaces it. |
| hide label | `style.hideLabel` | `hide`: `"label"`, or `"labelAndBeam"` for the label and the beam |
| loot beam | `style.lootBeam` | `colour` |
| icon | `style.icon` | none: shows the item image next to the label |
| despawn countdown | `style.despawnCountdown` | `show`: `"seconds"`, `"ticks"`, or `"pie"`. `position`: `"start"` or `"end"` of the label. `colour` |
| sound | `style.sound` | `soundId` from 0 to 65535. `volume`, a percent from 1 to 100. A missing `volume` reads as 75. |
| notification | `style.notification` | `message`. A text wired into the input `text` replaces it. |

- A colour is text such as `"#FF00FF"`.
- An opacity is a percent, because a user who edits the file can read a
  percent easily.
- A value out of its range is a load error.
- The sound and the notification come once for each stack.
- The editor shows `soundId` as a search field with a Play button, and
  `volume` as a slider (see [editor/sound-field.md](../../editor/sound-field.md)).
  The file holds the numbers only.
- `SoundVolume.toClient` changes the percent to the volume of the client,
  0 to 127: `round(percent × 127 / 100)`. So 100 is 127, and 75 is 95.
- The loot beam uses the model and the animation of the light beam of the
  core Ground Items plugin: model 5809 with colour 6371 changed, and
  `AnimationID.ENAKH_LIGHT_STREAMING`. The core `Lootbeam` class is not
  public, so `Beams` makes its own `RuneLiteObject` for each stack.

## The despawn countdown

`style.despawnCountdown` shows the time left before the stack despawns,
in the label box, at the start or at the end of the text. Its colour is
the setting `colour`.

| `show` | 300 ticks | 75 ticks |
| --- | --- | --- |
| `seconds` | `3:00` | `45s` |
| `ticks` | `300` | `75` |
| `pie` | a full pie | a part of the pie |

- The seconds are `ceil(ticks × 0.6)`. From one minute, the text is
  minutes and seconds. Below one minute, it is the seconds and `s`.
- The pie is the `ProgressPieComponent` of RuneLite, 10 pixels wide, as
  the core Ground Items plugin draws it. It is full at the first tick that
  the plugin sees the stack, and empty at the despawn. So a stack that is
  on the ground when the plugin starts shows a full pie at that time. The
  API gives no tick for the spawn of a stack.
- The countdown changes once each tick, not each frame. The tracker counts
  in ticks only (see [architecture.md](../../architecture.md#the-events)).
- A stack with no timer, for example a world spawn, shows no countdown.
  Its label still shows.
- The filters set only the settings of the countdown. The overlay reads
  the ticks left from the tracker, so the countdown does not make the
  filters run again.
- `CountdownText` gives the text and the fraction of the pie. It has no
  I/O, so the unit tests reach it.
