# State

A filter can count stacks, and keep a value, across many stacks. This page
tells how that state changes, when it clears, and how the plugin saves it.

## The state nodes

- `state.counter` adds 1 when a stack appears while its input `count` is
  `true`. It starts at 0.
- `state.variable` keeps its input `value` when a stack appears while its
  input `set` is `true`. It gives no value before that, or 0 when "No
  value gives 0" is ticked (see
  [nodes.md](./nodes.md#no-value-gives-0)).

Each node has its own state, by its `id`. A change of the `id` clears that
state.

## When state changes

A stack that appears is the only event that changes state.
`FilterEngine.appeared(filters, itemValues)` does it:

1. Each state node computes its change from the state before the event.
2. Then the filter applies all the changes.

So each node sees the state from before the event. `FilterEngine.apply`
never changes state, because the plugin runs a graph again at each tick and
at each change of the filters.

After the change, the tracker runs the filters again for every stack, so
each stack sees the new state.

## The scopes

Each filter sets its own `stateScope`. A missing or unknown scope is a load
error.

| `stateScope` | The state clears when | Signal |
| --- | --- | --- |
| `logout` | the player goes back to the login screen | `GameStateChanged` to `LOGIN_SCREEN` |
| `bank` | the player opens the bank, a deposit box, or the shared bank | `WidgetLoaded` with `InterfaceID.BANKMAIN`, `BANK_DEPOSITBOX`, or `SHARED_BANK` |
| `session` | the RuneLite client stops | none: the state is only in memory |
| `persisted` | never | the plugin saves it for each account |

- A world hop does not go through `LOGIN_SCREEN`, so it does not clear
  `logout` state (see
  [client-signals.md](../client-signals.md#login-and-world-hop)).
- `CONNECTION_LOST` is not a logout. If the client then goes to the login
  screen, the state clears.
- One open of the shared bank gives two events (see
  [client-signals.md](../client-signals.md#the-bank)). A clear of an empty
  state does nothing, so the second event does no harm.

## One state for each file

`FilterStates.attach(file, filter)` gives each filter file one
`FilterState`. A filter that loads again, after an edit, keeps that state.
`clear(scope)` clears the states of one scope.

## The saved state of each account

Two accounts on one client do not share `persisted` state. At the login
screen, no account is known, so the plugin loads and saves `persisted`
state only after `RuneScapeProfileChanged` gives the account.

```
login screen                        account unknown, persisted state not loaded
RuneScapeProfileChanged(new key)  ──▶ load state/<key>/*.json on the background executor
RuneScapeProfileChanged(other key) ──▶ save the old account, then load the new one
```

- `accountChanged(key)` gives a copy of the persisted states of the old
  account to save, then clears them.
- Until the load ends, a `persisted` filter reads an empty state. A change
  that comes before the load stays in memory. `loaded(key, saved)` merges
  the saved state: counters add, and a variable that was set before the
  load wins. So no drop is lost.
- A load for an account that is no longer current is ignored.
- If the new profile is `null`, the plugin saves the old account and does
  not load another.
- The plugin also saves each 60 seconds, and at `shutDown()`.
  `persisted()` gives the copy, on the client thread. The background
  executor writes it.

The format of a state file is in [format.md](./format.md#a-state-file).
