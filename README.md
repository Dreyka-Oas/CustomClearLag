# Custom Clear Lag

A server fills up with dropped items and slows down. Custom Clear Lag runs the clean-up command of your choice at
regular intervals, warns the players first, and is set from a screen in the game.

Server side: players do not need the mod to join. A player who has it also gets the settings screen.

## Versions

| Minecraft | Fabric | NeoForge | Forge |
|---|---|---|---|
| 1.20.1 | yes | | yes |
| 1.21.1, 1.21.4, 1.21.8, 1.21.11 | yes | yes | yes |
| 26.1.2, 26.2, 26.3 | yes | yes | yes |
| 26.4.1 | yes | yes (NeoForge beta) | yes |

Fabric needs [Fabric API](https://modrinth.com/mod/fabric-api).

## Commands

They need the owner level (4).

| Command | What it does |
|---|---|
| `/cclearlag` | opens the settings screen (prints the status when the mod is only on the server) |
| `/cclearlag status` | time left, and the command that will run |
| `/cclearlag now` | cleans up now |
| `/cclearlag stop <true or false>` | stops or starts the automatic clean-up |
| `/cclearlag reset` | starts the countdown again |
| `/cclearlag set <setting> <value>` | changes a setting without the screen |

## Settings

`config/oas/custom_clear_lag.json`, also read again while the server runs.

| Setting | Default | Meaning |
|---|---|---|
| `time` | `5` | minutes between two clean-ups, 1 to 1440 |
| `command` | `kill @e[type=minecraft:item]` | what a clean-up runs; separate several commands with `&&` |
| `show_messages` | `true` | tells every player before and during a clean-up |
| `warning_seconds` | `60` | how long before a clean-up the warning comes, 0 for none |

The settings of older versions (`config/oas_work/clear_lag.json`) are taken over at the first start, except
the old default command `kill @e`, which also killed players: the new default replaces it.

## Build

Java 25, plus Java 8, 17 and 21 for the older Minecraft versions.

```
./gradlew assemble                  # every version, jars in build/jars
./gradlew :neoforge-1.21.1:assemble # a single one
```

`src/common` holds the mod, `src/<loader>` its entry points, `src/compat` the few lines that change from one Minecraft
version to another; `versions/<loader>/<version>/gradle.properties` says which of them a jar takes.

## License

[Apache-2.0](LICENSE)
