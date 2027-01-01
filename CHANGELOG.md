# Changelog

## [0.0.0-beta.4] - 2027-01-01

### Fixed

- **Talos**: bronze ingots no longer heal it, and it jumps higher, as in the original mod.
- **Bosses and portals**: Talos, Charybdis, Geryon, the Giant Boar, Scylla and Circe no longer go through portals.
- **Cyclops**: it jumps higher, as in the original mod.

## [0.0.0-beta.3] - 2026-12-31

### Fixed

- **Hydra**: the hydra of the lair dies when all its heads are charred. Before, it counted more heads than it had and could not be killed that way. `/summon` also works with it now.
- **Quest items**: chests and centaurs can give quest items from the start. Before, a server gave none until the first player had joined, and printed errors.
- **Songs**: the songs of the instruments are also loaded with the data packs, not when the first player joins.

## [0.0.0-beta.2] - 2026-12-31

### Fixed

- **Server freezes**: creatures and dolphins that look for their camp, lair or village no longer load or generate distant chunks. Before, this could freeze a server for more than a minute and shut it down. They now only look for structures in the chunks already loaded around them.

## [0.0.0-beta.1] - 2026-12-29

### Beta

- **First beta for Minecraft 26.1.2 (NeoForge)**: port of Greek Fantasy 19.2.6 (skyjay1, GPLv3) with its creatures, 12 bosses, blocks, items, enchantments, potions, quests, songs, structures and world generation. It includes the fixes of the Minecraft 1.21.1 builds up to `0.0.0-beta.7`.
- **Languages**: English and 12 translations, not reviewed by native speakers yet.
- **Optional integrations**: JEI (quest items) and Better Combat (attack data for the weapons of the mod).

### Fixed

Compared with `0.0.0-beta.7` for Minecraft 1.21.1:

- **Step height**: 15 creatures climb full blocks without jumping, as in the original mod: Naiad, Triton, Siren, Cyclops, Shade, Bronze Bull, Cerberus, Charybdis, Geryon, Giant Boar, Hydra, Nemean Lion, Python, Scylla and Talos.

### Known limitations

- This is the first build for this Minecraft version and it has had little testing in game.
- Makhai have no way to appear in survival: in the original they depend on RPG Gods, which is not supported.
