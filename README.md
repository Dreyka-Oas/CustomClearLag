# Custom Clear Lag

A server fills up with dropped items and slows down. Custom Clear Lag removes them at regular intervals, along with the
creatures you choose, and warns the players first.

You pick items and creatures by clicking them in a grid, those of your other mods included. Remove only the items of
your list, or everything but them. Players are never removed, nor creatures with a name tag.

It works on the server alone: players do not need the mod to join, and read the messages in English or French.

## Versions

| Minecraft | Fabric | NeoForge | Forge |
|---|---|---|---|
| 1.20.1 | yes | | yes |
| 1.21.1, 1.21.4, 1.21.8, 1.21.11 | yes | yes | yes |
| 26.1.2, 26.2, 26.3 | yes | yes | yes |
| 26.4.1 | yes | yes (NeoForge beta) | yes |

Guide, film and pictures: [the mod's site](https://custom-clear-lag.persodreykaoas.workers.dev/en).

Fabric needs [Fabric API](https://modrinth.com/mod/fabric-api). The settings screen comes from
[OasCore](https://github.com/Dreyka-Oas/OasCore), which is inside the jar: nothing else to install.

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

## Build

Java 25, plus Java 8, 17 and 21 for the older Minecraft versions.

```
./gradlew assemble                  # every version, jars in build/jars
./gradlew :neoforge-1.21.1:assemble # a single one
```

`src/common` holds the mod, `src/<loader>` its entry points, `src/compat` the few lines that change from one Minecraft
version to another; `versions/<loader>/<version>/gradle.properties` says which of them a jar takes. OasCore must be in
the local Maven repository first: `./gradlew publishToMavenLocal` in its own folder.

The tests are listed in `projet/tests/suite.md`.

## License

[MIT](LICENSE)
