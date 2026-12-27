# Development

This page tells how to run the tests and the plugin in the development
client, where the logs go, and how to measure again.

## The tests

Run `./gradlew test` in the root of the repository. The tests are JUnit 4,
and they need no game client.

The GitHub workflow `.github/workflows/tests.yml` runs the same command:

- for each commit to a pull request,
- for each commit to `master`, which includes the merge of a pull request.

It uses JDK 11, because the build compiles to Java 11 and the RuneLite
client is Java 11 bytecode. When a test fails, the run keeps the HTML test
report for 7 days as the artifact `test-report`.

## Run the development client

1. Run `./gradlew run` in the root of the repository.
2. Log in as the "Using Jagex Accounts" page of the RuneLite wiki tells:
   <https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts>.

The `run` task starts `HighlighterPluginTest`, which loads the plugin and
starts RuneLite with `--developer-mode` and `--debug`.

Only a person may play the game. Do not use a tool to send input to the
game client (see `AGENTS.md`).

### The macOS flag

On macOS, the `run` task adds the JVM flag
`--add-opens=java.desktop/com.apple.eawt=ALL-UNNAMED`.

- **Why.** Gradle starts the client on its own JDK. On Java 17, the module
  system blocks access to `com.apple.eawt`, and RuneLite uses that package
  for full screen. With no flag, the client stops at start with
  `IllegalAccessError: ... cannot access class com.apple.eawt.FullScreenAdapter`.
- **Where the flag comes from.** The RuneLite launcher gives the same flag
  on macOS. The bootstrap file
  <https://static.runelite.net/bootstrap.json> lists it in
  `clientJvm17MacArguments`.
- The `run` task of the RuneLite `example-plugin` template has no such flag,
  so the template has the same fault on macOS with Java 17.

## The sound names

`src/main/resources/com/dextermb/highlighter/sound/sounds.tsv` holds one
line for each sound: the ID, a tab, and the name of the constant in
`net.runelite.api.gameval.SoundEffectID`. The editor shows these names
(see [editor/sound-field.md](./editor/sound-field.md)).

To make the file again for a new RuneLite version:

1. Run `./gradlew test`, so that Gradle downloads the new `runelite-api`
   jar.
2. Run `./scripts/sound-names.sh`. It reads the newest `runelite-api` jar
   in the Gradle cache with `javap`, and writes the file. To use a
   different jar, give its path as the first argument.
3. Run `./gradlew test`. `SoundNamesTest` checks the file against
   constants of `SoundEffectID`.

The plugin does not make the file at build time (see
[decisions/editor.md](./decisions/editor.md#the-sound-field)).

## The NPC names

`src/main/resources/com/dextermb/highlighter/npc/npcs.tsv` holds one line
for each NPC: the ID, a tab, and the name of the constant in
`net.runelite.api.gameval.NpcID`. The NPC field shows these names (see
[npcs.md](./npcs.md)).

To make the file again for a new RuneLite version:

1. Run `./gradlew test`, so that Gradle downloads the new `runelite-api`
   jar.
2. Run `./scripts/npc-names.sh`. It works as `sound-names.sh` does. To use
   a different jar, give its path as the first argument.
3. Run `./gradlew test`. `NpcNamesTest` checks the file against
   constants of `NpcID`, and against the count of 17,005 NPCs. If the new
   jar has a different count, change the count in the test.

## The logs

`src/test/resources/logback-test.xml` sets the log levels of the
development client:

- The root level is `INFO`.
- The package `com.dextermb.highlighter` is at `DEBUG`.
- The logs go to the terminal and to `~/.runelite/logs/client.log`.

`client.log` also holds lines from the client itself, for example the
RuneScape profile key, and lines from other plugins. Do not share the whole
file in public.

## The measurement build

Two probes log the events that the docs need, at `DEBUG` level:

- `WearLog` logs the items that degrade. It is in the plugin, and logs
  only at `DEBUG`, so only the development client shows its lines. See
  [charges/measure.md](./charges/measure.md).
- `GroundItemProbe` logs the ground items. It is only in a commit.

The class `GroundItemProbe` logs the
events that the docs need, at `DEBUG` level. It is in commit `d9b4010`:

```sh
git show d9b4010:src/main/java/com/dextermb/highlighter/GroundItemProbe.java
```

Then register it on the `EventBus` in `startUp()`, call
`GameEventManager.simulateGameEvents` for it, and unregister it in
`shutDown()`. Its log lines start with the class name, so
`grep GroundItemProbe ~/.runelite/logs/client.log` finds them. It logs only
whether a profile is known, not the profile key or a player name.

The results are in [ground-items/measurements.md](./ground-items/measurements.md)
and [client-signals.md](./client-signals.md).
