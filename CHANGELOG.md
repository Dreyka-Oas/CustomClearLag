# Changelog

## 1.2.0

New
- Fabric and Forge, and every version from 1.20.1 to 26.4.1.
- `/cclearlag` opens a settings screen. A change is saved at once.
- `/cclearlag status`, `now` and `set`.
- The warning before a clean-up is back, with a delay you choose, and messages can be turned off.
- Several clean-up commands, separated with `&&`.
- The settings are in `config/oas/custom_clear_lag.json`. Your old ones are taken over.
- English and French.

Fixed
- The countdown ran several times too fast: it now lasts the minutes you asked for.
- The default clean-up removes dropped items only. It used to kill every entity, players included.
  If your old settings still hold that `kill @e`, it is replaced too; a command you wrote yourself is kept.
- `/cclearlag stop <true or false>` and `/cclearlag reset` work as documented. The old short form still works.
- The settings file is no longer read on every tick.
- A broken settings file no longer stops the server: it is kept aside and replaced by the defaults.
