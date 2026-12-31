# Results, version 1.2.0, 2026-12-20

| Test | Result |
|---|---|
| 1. Jars | 26/26 |
| 2. Dedicated servers | 26/26 |
| 3. In the game | 26/26, pictures looked at |
| 4. Joined to a server | NeoForge 1.21.1, Fabric 1.21.1 and Forge 1.20.1 pass, with the mod and then without any |
| 5. Cost on the server | 1 of 4074 samples, 0.02 % of the main thread |

Test 5 was run on NeoForge 1.21.1. Comparing the length of a tick without and with the mod was tried first and given up.
Three series of 2000 entities gave -11 %, +32 % and +5 %, while the same server alone went from 6.1 to 8.8 ms from one
start to the next.

Some games of test 3 failed at first because of the kept test world, not of the mod: the player was in the sky, against a
hill or out of the map. Each game now starts in a new flat world, and the animals float and cannot be hurt. Fabric 26.4.1,
NeoForge 1.21.1 and Forge 1.20.1 were played again that way; the 23 others passed in the kept worlds.

Replayed on the final jars (OasCore 1.3.0 final, licence inside): tests 1 to 4 pass on all 26. Fabric 1.21.1 failed in test 3
and 4 only while both ran at the same time on one game; each passed when played again alone.

# Results, version 1.2.1, 2026-12-31

| Test | Result |
|---|---|
| 1. Jars | 26/26 |
| 2. Dedicated servers | 26/26 |
| 3. In the game | 26/26 |
| 4. Joined to a server | NeoForge 1.21.1, Fabric 1.21.1 and Forge 1.20.1 pass |

The first run of test 3 failed on three cells because the test clicked a fixed place, which moves with the version. It now
finds the typed text on screen. Test 5 (cost on the server) was not run again.
