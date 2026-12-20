# Test suite of Custom Clear Lag

Everything below is replayed on the final jars before a release. One failure: fix it, then replay all. Results are in
`results.md`.

| Nb | What | Versions | Run | Expected |
|---|---|---|---|---|
| 1 | The jars build, with OasCore inside, metadata filled and icon | 26 | `./gradlew assemble`, then `projet/tests/jars.py` | `26/26` |
| 2 | Dedicated server, no player | 26 | `projet/tests/servers.py` | `26/26` |
| 3 | In the game, in French: the screen and what a clean-up removes | 26 | `projet/tests/clients.py` | `26/26`, pictures looked at |
| 4 | A game joined to a dedicated server: an item picked in the grid reaches the server's file, then a French game without any mod reads the messages in French | one per loader | `projet/tests/joined.py` | 3 `OK`, pictures looked at |
| 5 | Share of the server's main thread spent in the mod and OasCore, with 2000 entities loaded and one clean-up | 1 | `projet/tests/bench.py` | 1 % at most |

## Test 2

Default file, status in English, default clean-up (items go, cow and armour stand stay), list alone, all but the list, no
item, creatures chosen, creature with a name tag kept, unknown creature name ignored, broken file ignored, refused command
told, hand edit used, countdown with its warning and its message, two commands run, stop, old command form, stop kept after
a restart, settings kept after a restart. On NeoForge 1.21.1, three old settings files taken over. No error in the log.

## Test 3

Minutes typed, an item and a creature picked in the grid, the file holding them, the two picked removed and the two others
kept, "all but the list" chosen and followed, French answer, no error in the log.
