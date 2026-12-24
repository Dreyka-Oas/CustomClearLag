# Changelog

## 1.2.1

- On Fabric, Fabric API is now a required dependency: without it Fabric itself says what is missing.
- OasCore 1.4.3 inside: fixes in the settings screen (scrollbar, pick windows, damaged files) and against players
  flooding a server.

## 1.2.0

New
- Fabric and Forge, and every version from 1.20.1 to 26.4.1.
- Choose the items to remove by clicking them in a grid, those of your other mods included. Remove only these, or all
  but these.
- Choose creatures to remove the same way. Players are never removed, nor creatures with a name tag.
- A settings screen: `/oas custom_clear_lag`, or the OAS button of the pause menu.
- `/cclearlag status` and `/cclearlag now`.
- The warning before a clean-up is back, with a delay you choose, and messages can be turned off.
- Extra commands after each clean-up, separated with `&&`.
- The settings are in `config/oas/custom_clear_lag/custom_clear_lag.json`. Your old ones are taken over.
- English and French, also for players who join without the mod.

Fixed
- The countdown ran several times too fast: it now lasts the minutes you asked for.
- The default clean-up removes dropped items only. It used to kill every entity, players included.
  If your old settings still hold that `kill @e`, it is dropped too; a command you wrote yourself is kept.
- `/cclearlag stop <true or false>` and `/cclearlag reset` work as documented. The old short form still works.
- The settings file is no longer read on every tick.
- A broken settings file no longer stops the server: it is kept aside and replaced by the defaults.
