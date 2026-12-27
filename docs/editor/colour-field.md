# The colour field

This page tells how the user chooses a colour for a node. The code is in
`ColourField`, `ColourWheel`, and `ColourText`.

A setting whose value is a colour (`#RRGGBB`) shows the colour field, not
a plain text field. Today these are `colour` of each style, menu, and
inventory node, and `fillColour` and `outlineColour` of "Ground marker".

```
Text colour
┌ ■ #FFAA00                     ┐   the swatch, then the hex code
├───────────────────────────────┤
│          ╭───────╮            │
│        ╱     ◯   ╲           │   the ring: the current colour
│       │     ·     │           │
│        ╲         ╱            │
│          ╰───────╯            │
│ Brightness ━━━━━━━━●━━  100%  │
└───────────────────────────────┘
```

## Open and close

- The field is 174 pixels wide, the control column of the settings grid
  (see [inspector.md](./inspector.md#settings)).
- A click on the swatch opens the popover under the field. The popover is
  as wide as the field, or as wide as the wheel needs, and its right edge
  lines up with the right edge of the field. When the hex
  field gets focus, the popover opens too.
- Esc closes the popover. To leave the field closes it. Enter closes it
  and writes the typed code.
- The popover cannot take focus, so the hex field keeps focus while the
  user drags in the popover. This is the same as the list of the sound
  field (see [sound-field.md](./sound-field.md)).

## The wheel and the slider

- The angle on the wheel gives the hue. Red is at the right. The hue goes
  counter-clockwise, so yellow is above red and to the right, and green is
  at the upper left.
- The distance from the centre gives the saturation: white at the centre,
  the full colour at the edge. A drag past the edge stays on the edge.
- The slider under the wheel gives the brightness, from 0% to 100%. The
  wheel gets darker with the slider.
- `ColourWheel.hueAndSaturation` changes a point into a hue and a
  saturation. `ColourWheel.point` changes them back into the point of the
  ring.
- The field keeps the hue, the saturation, and the brightness as three
  numbers. So a move of the slider to 0% and back keeps the hue, and a
  move on the wheel keeps the brightness.
- The wheel is drawn one time into an image at twice its size, at a
  brightness of 100%. A black layer with an opacity of 100% minus the
  brightness gives the other brightnesses. So a drag does not draw the
  wheel again.

## When the setting changes

- A press, a drag on the wheel, or a move of the slider writes the
  setting at once. So the swatch, the node on the canvas, and the preview
  change during the drag.
- A typed code moves the ring and the slider when it is a full
  `#RRGGBB` code. It writes the setting at Enter, or when the user leaves
  the field, the same as the other text settings. A close of the editor
  window also writes it.
- `ColourText.of` writes the colour as `#RRGGBB` in upper case, the same
  as the defaults in `NodeCatalog`.
- The field has no alpha. The opacity of a colour is a separate setting,
  for example `opacity` of "Text background".
- A value that is not a full `#RRGGBB` code, for example `#FFF` from Edit
  as JSON, shows a plain text field with no popover.
