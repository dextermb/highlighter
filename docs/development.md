# Development

This page tells how to run the plugin in the development client, where the
logs go, and how to use the measurement build.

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

## The logs

`src/test/resources/logback-test.xml` sets the log levels of the
development client:

- The root level is `INFO`.
- The package `com.dextermb.highlighter` is at `DEBUG`.
- The logs go to the terminal and to `~/.runelite/logs/client.log`.

To read only the lines of the measurement build:

```sh
grep GroundItemProbe ~/.runelite/logs/client.log
```

`client.log` also holds lines from the client itself, for example the
RuneScape profile key, and lines from other plugins. Do not share the whole
file in public.

## The measurement build

`GroundItemProbe` logs the events that the docs need, at `DEBUG` level.
`HighlighterPlugin.startUp()` registers it on the `EventBus` and calls
`GameEventManager.simulateGameEvents` for it. `shutDown()` unregisters it.

It logs these lines:

```
spawned item=1925 'Bucket' noted=false qty=1 ownership=self private=false visibleIn=100 despawnIn=300 visibleTime=541 despawnTime=741 tick=441 worldView=0 at=WorldPoint(x=2616, y=3254, plane=0)
despawned item=…
quantity 1 -> 2 item=…
game state LOGGED_IN tick=62 accountType=4
world view unloaded id=0 topLevel=true tick=62
profile changed previousKnown=false newKnown=true
bank interface loaded group=12 tick=142
```

- `visibleIn` and `despawnIn` are the ticks from the event to the visible
  time and to the despawn time.
- `accountType` is the value of varbit `IRONMAN`.
- The probe does not log the profile key or a player name. It logs only
  whether a profile is known.

The probe is for measurement only. Remove it before a release.

The results are in [ground-items/measurements.md](./ground-items/measurements.md)
and [client-signals.md](./client-signals.md).
