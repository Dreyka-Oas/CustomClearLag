# Custom Clear Lag

A server fills up with dropped items and slows down. Custom Clear Lag removes them at regular intervals, along with the
creatures you choose, and warns the players first.

You pick items and creatures by clicking them in a grid, those of your other mods included. Remove only the items of
your list, or everything but them. Players are never removed, nor creatures with a name tag.

It works on the server alone: players do not need the mod to join.

## Commands

They need the owner level (4), except `/oas`, which belongs to a player who has the mod.

| Command | What it does |
|---|---|
| `/oas custom_clear_lag` | opens the settings; the OAS button of the pause menu does too |
| `/cclearlag` or `/cclearlag status` | time left before the next clean-up |
| `/cclearlag now` | cleans up now |
| `/cclearlag stop <true or false>` | stops or starts the automatic clean-up |
| `/cclearlag reset` | starts the countdown again |

## Settings

Change them on the screen, or in `config/oas/custom_clear_lag/custom_clear_lag.json`. Both apply at once.

| Setting | Default | Meaning |
|---|---|---|
| `time` | `5` | minutes between two clean-ups, 1 to 1440 |
| `itemMode` | `only_listed` | `only_listed` removes the items of the list, `all_but_listed` every other item, `none` no item |
| `items` | `[]` | the item list, such as `["minecraft:cobblestone"]`; while it is empty, the first two modes remove every dropped item |
| `creatures` | `[]` | creatures to remove, such as `["minecraft:zombie"]` |
| `command` | empty | commands run after each clean-up, separated with `&&` |
| `showMessages` | `true` | tells every player before and during a clean-up |
| `warningSeconds` | `60` | how long before a clean-up the warning comes, 0 for none |

The settings of older versions (`config/oas_work/clear_lag.json`) are taken over at the first start. A command you wrote
yourself still runs, and nothing more is removed than what it did. The old default `kill @e`, which also killed players,
is dropped.

## Good to know

It runs on Fabric, NeoForge and Forge, from Minecraft 1.20.1 to 26.4.1. Fabric needs Fabric API. OasCore, which draws the
settings screen, is inside the jar: nothing else to install.

The mod speaks English and French. Each player reads the messages in their own language, even without the mod.

Guide, film and pictures: [the mod's site](https://custom-clear-lag.persodreykaoas.workers.dev/en).

Found a bug? [Tell me on GitHub](https://github.com/Dreyka-Oas/CustomClearLag/issues).
