# Client signals

This page tells what the client tells a plugin about login, a world hop,
the tick counter, the account, the account type, and the bank. The labels
are defined in [the docs index](./README.md#the-labels). The
measured results come from one session on 2026-12-20, on a group ironman
(see [development.md](./development.md#the-measurement-build)).

## Login and world hop

The game states come from `GameStateChanged`. (API)

```
login       LOGGING_IN ─▶ LOADING ─▶ LOGGED_IN ─▶ LOADING ─▶ LOGGED_IN ...
world hop   HOPPING ─▶ LOADING ─▶ LOGGED_IN
logout      LOGIN_SCREEN
```

- **A world hop does not go through `LOGIN_SCREEN`** (Measured, 2 of 2
  hops). So a plugin that acts on `LOGIN_SCREEN` does not act at a hop.
- **Each `LOADING` is a scene load.** `WorldViewUnloaded` fires for the
  top-level world view at each one, and twice in a world hop (Measured).
- `CONNECTION_LOST` is a separate state. What comes after it is not
  measured.

## The tick counter

`client.getTickCount()` counts game ticks. The item times use it (see
[ground-items/api.md](./ground-items/api.md)).

- It is `0` at `LOGGING_IN`, so it starts again at each login (Measured).
- It does not start again at a world hop. It was 774 before and after one
  hop, and 1675 in another (Measured, 2 of 2).

So a tick that a plugin saves is valid until the next login.

## The account

The 1.13.10 `Client` has no account hash. `ConfigManager.getRSProfileKey()`
gives one key for each RuneScape account. (Source)

The client posts `RuneScapeProfileChanged` (in `net.runelite.client.events`)
with `getPreviousProfile()` and `getNewProfile()`. The core Loot Tracker and
XP Tracker plugins use it. (Source)

- It came during `LOGGING_IN`, before `LOGGED_IN` (Measured, 1 of 1).
- It did not come at a world hop on the same account (Measured, 2 of 2).
- What it gives when `getNewProfile()` is `null` is not verified.

The client writes the profile key to `~/.runelite/logs/client.log` at
`DEBUG` level. (Measured)

## The account type

`client.getVarbitValue(VarbitID.IRONMAN)` (varbit 1777) gives the account
type. `net.runelite.api.vars.AccountType` lists `NORMAL`, `IRONMAN`,
`ULTIMATE_IRONMAN`, `HARDCORE_IRONMAN`, `GROUP_IRONMAN`, and
`HARDCORE_GROUP_IRONMAN`, with `isIronman()` and `isGroupIronman()`.
(Source)

- The value `4` is `GROUP_IRONMAN`, the fifth value of `AccountType`
  (Measured on a group ironman). The other values are not verified.
- **The varbit is not ready at the first `LOGGED_IN`.** It was `0` there,
  and `4` at the next scene load (tick 30). It was `0` again after each
  world hop (Measured, 2 of 2).

So a plugin must read the account type when the varbit changes, and must
not trust a `0` just after a login or a hop.

The group members are in `client.getClanSettings(ClanID.GROUP_IRONMAN)`.
(API)

## The bank

`WidgetLoaded` gives the group of each interface that opens. (API) Three
groups are banks:

| Interface | Constant | Group | Events at each open |
| --- | --- | --- | --- |
| Bank | `InterfaceID.BANKMAIN` | 12 | One: group 12 (Measured, 3 of 3) |
| Deposit box | `InterfaceID.BANK_DEPOSITBOX` | 192 | One: group 192 (Measured, 1 of 1) |
| Shared bank of a group ironman | `InterfaceID.SHARED_BANK` | 724 | Two: group 12, then group 724 four or five ticks later (Measured, 2 of 2) |

So a plugin that counts bank opens sees each open of the shared bank as
two events, and the first one has the group of the normal bank.
