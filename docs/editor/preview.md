# The preview

This page tells how the preview runs the open graph on the stacks on the
ground.

The switch next to "Preview" runs the open graph, with the changes
that are not saved, on each stack on the ground now.

```
toggle on, each change, each 2 s ──▶ clientThread.invoke(): StackTracker.currentValues()
                                  ──▶ the Swing thread: Preview.lines(graph JSON, values)
```

- Each row gives one stack, for example `Nature rune x10`, and under it
  the styles that the graph sets, for example
  `text colour #FF00FF, label 'rune!'`. A swatch shows the text colour.
- A graph that does not load gives its errors in place of the lines.
- The preview shows the open graph only, not the other filters.
- The preview loads a new copy of the filter each time, so its state is
  empty: a counter reads 0, and a variable has no value. The preview never
  changes the real state.
