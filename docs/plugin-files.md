# Plugin files

This page tells where a hub plugin can store its own files, and how it can
find a change that a user makes to them. The labels are defined in
[the docs index](./README.md#the-labels).

## The data directory

RuneLite gives each plugin its own data directory:

```
Plugin.getPluginDirectory()  ──▶  ~/.runelite/plugin-data/<internalName>
```

- `getPluginDirectory()` is a `protected final` method of `Plugin`. It
  returns a `Filepath`, and it makes the directory if it does not exist.
  (Source)
- It fails if `@PluginDescriptor` has no `internalName`. (Source)
- The path is `~/.runelite/plugin-data/`, not `~/.runelite/plugins/`. The
  constant `RuneLite.PLUGIN_DATA` sets it. (Source)

`AGENTS.md` asks for `Filepath` for all file I/O. To let a user choose a
file outside this directory, use `Filepath.Chooser`, not `JFileChooser`.

## How to find a change

`Filepath` has no method to watch a directory. (Source)

- A `java.nio.file.WatchService` needs a `java.nio.file.Path`. The only way
  to get one from a `Filepath` is `Filepath.Unchecked.getPath(Filepath)`.
  (Source) The name "Unchecked" suggests that RuneLite does not want
  plugins to use it, so the hub reviewers can refuse it. (Not verified)
- `WatchService.take()` blocks a thread until a change comes. That thread
  must stop in `shutDown()`, with no wait (see `AGENTS.md`).
- On macOS, the JDK `WatchService` also polls, with a delay of some
  seconds. (Not verified)

`Filepath` has `walk(int)` and `getLastModifiedTime()`. (Source) So a
plugin can read the list of files and their times at a fixed interval, on
a `ScheduledExecutorService`. `shutDown()` must cancel the
`ScheduledFuture` (see `AGENTS.md`).

A text editor can save a file in more than one step. So a poll can read a
file that is only part written.
