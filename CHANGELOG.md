# Changelog

## [0.0.0-beta.10] - 2027-01-01

### Fixed

- **Talos**: bronze ingots no longer heal it, and it jumps higher, as in the original mod.
- **Bosses and portals**: Talos, Charybdis, Geryon, the Giant Boar, Scylla and Circe no longer go through portals.
- **Cyclops**: it jumps higher, as in the original mod.
- **Step height**: 15 creatures, among them the Cyclops, Talos, the Hydra and Cerberus, climb full blocks without jumping, as in the original mod.
- **Winged Sandals**: the server remembers after a restart which players were flying with them.

### Added

- **Notice file**: the JAR now includes the `NOTICE` file, next to `LICENSE`.

## [0.0.0-beta.9] - 2026-12-31

### Fixed

- **Hydra**: the hydra of the lair dies when all its heads are charred. Before, it counted more heads than it had and could not be killed that way. `/summon` also works with it now.
- **Quest items**: chests and centaurs can give quest items from the start. Before, a server gave none until the first player had joined, and printed errors.
- **Songs**: the songs of the instruments are also loaded with the data packs, not when the first player joins.

## [0.0.0-beta.8] - 2026-12-31

### Fixed

- **Server freezes**: creatures and dolphins that look for their camp, lair or village no longer load or generate distant chunks. Before, this could freeze a server for more than a minute and shut it down. They now only look for structures in the chunks already loaded around them.

## [0.0.0-beta.7] - 2026-12-28

### Fixed

- **Automaton**: it no longer crashes the game or the server when it shoots.
- **Talos**: it shoots its arrows again. Before, it stopped before firing. Its attacks recharge at the speed of the original mod, and it follows players who hold a bronze ingot.
- **Cyclops cave chest**: the enchanted club can only have the six enchantments of the original mod. Before, it could have any enchantment.
- **Enchanted loot**: the chests of the Ara camp, the Arachne and Python pits, the maze, the cyclops cave and the ocean village choose their enchantments like vanilla loot. Before, any enchantment could appear.
- **Vases in structures**: the vases of the hydra lair, the marble shrine and the maze contain 3 or 4 food items again instead of one.

## [0.0.0-beta.6] - 2026-12-27

### Fixed

- **Held spears**: the spears and the bident are visible in the hand again, with their 3D model and their throwing pose. Before, they were invisible while held.

## [0.0.0-beta.5] - 2026-12-27

### Fixed

- **Quest and instrument screens**: they are no longer blurred and darkened.
- **Gorgon**: its face appears in front of the player again.
- **Pegasus**: it has its wings back, foals included.
- **Unicorn**: the horn uses its own texture.
- **Hydra**: the heads bite, move their necks and grow when they appear.
- **Golden Ram**: it has its original size and lowers its head to graze.
- **Spears and bident**: a thrown weapon leaves the inventory. Before, it stayed there and could also be picked up, so it was duplicated.
- **Spears from the maze boss chest**: they apply Slowness when they hit or are thrown.
- **Olive oil**: placing it gives the empty bottle back.

## [0.0.0-beta.4] - 2026-12-27

### Fixed

- **Armor durability**: the Hellenic and snakeskin armor, the Helm of Darkness, the winged sandals and the Nemean lion hide now wear out, can break and no longer stack.
- **Armor protection**: each piece gives the protection of the original mod again. Chestplates and leggings had their values swapped, and the snakeskin helmet and boots and the Nemean lion hide were also wrong.
- **Winged sandals**: the jump boost and the fall protection work again. When the sandals are about to break they lose all their bonuses, including speed and step height.

### Notes

- Armor you already own keeps working and starts at full durability.

## [0.0.0-beta.3] - 2026-12-26

### Fixed

- **Creatures that never spawned**: Ara, Empusa, Gorgon, Minotaur, Mad Cow, Dryad, Satyr and Naiad now spawn naturally, and Ara camps, Satyr camps and shrines generate again. Their biome tags pointed to `c:` tags that do not exist, so the whole tag was dropped.
- **World generation**: olive trees and the olive, birch and spruce harpy nests now generate.
- **Recipes**: the discus, the panflute and the wooden lyre can be crafted.
- **Saplings**: olive, pomegranate and golden saplings drop themselves when broken and count as saplings for other mods and recipes.
- **Heads**: the Cerberus, Gigante and Orthus heads have their own 3D model as a block and as an item.

### Added

- **Palladium** now stops monsters from spawning around it. Its range is configurable.
- **Circe** can replace a witch when it spawns. The chance is configurable.
- **Nemean Lion**: lightning that strikes an ocelot under the Strength effect can turn it into the lion. The chance is configurable.
- **3D armor models** for the Hellenic helmet, the Nemean lion hide and the winged sandals.
- **Golden sapling recipe**: any sapling plus a golden fleece.
- **Recipe book**: the recipes of the mod are unlocked as you obtain their ingredients.
- **Better Combat**: attack data for the weapons of the mod (optional).
- **Mod logo** in the mod list.

### Notes

- Camps, shrines, nests and trees only generate in new chunks.
- Makhai have no way to appear in survival: in the original they depend on RPG Gods, which is not supported.

## [0.0.0-beta.2] - 2026-12-26

### Beta

- **Added 12 translations**: Spanish (Spain and Mexico), Brazilian Portuguese, French, German, Italian, Russian, Polish, Japanese, Korean, Simplified Chinese and Traditional Chinese, covering all 466 texts. Not reviewed by native speakers yet.
- **Made the remaining fixed texts translatable**: the Scarecrow Jones name of the mysterious box and the note names of the instrument screen.

## [0.0.0-beta.1] - 2026-12-07

### Beta

- **NeoForge 21.1.259 port**: migrated from the Forge build to NeoForge with ModDevGradle: registries, events, config, payload networking, data attachment for the friendly Guardian, item handler capability for vases, global loot and structure modifiers, `neoforge/` data folders, `c:` tags and `neoforge:` model loaders. Verified loading in a dev client.
- **Fixed sirens not spawning in water**: the Siren entity type used the monster category (ground spawn placement); it now uses the water creature category like the original, so the shipwreck spawn modifier works. Confirmed in game (6 sirens near a shipwreck).
- **In-game model fixes**: restored the original 1.19.2 mob model geometry, and added the missing sapling and spawn egg assets. All mobs and mob heads were checked in a dev client.
- **Added JEI integration**: quest item subtypes are shown per quest in JEI (optional dependency; JEI 19.76 needs `mezz_config` in the dev runtime only).
- **Added global loot modifiers and item tags**: replace-drops and bronze-scrap loot modifiers, and the Arion, Cerastes, Orthus food and Charybdis trigger item tags.
- **Resolved the F5 TODOs**: Shade on player death, Arion and Golden Ram conversions, Raising and dolphins seeking the ocean village.
- **Added the mysterious box outcomes (F7c)**: the original `mcfunction` outcomes are rewritten as Java code.
- **Added songs, satyr music and instrument screen (F7b)**: 7 songs data-driven, synced to the client.
- **Added the quest system (F7a)**: 23 quests, data sync, quest loot modifier and quest screen.
- **Added the ocean village, shipwreck spawn modifier and Triton goals (F6d)**.
- **Added the labyrinth (F6c)**: maze structure, piece data manager and 13 maze pieces (44 templates). Greek Fantasy ids inside the structure templates were renamed to `hellas_bestiary`.
- **Added template structures (F6b)**: 13 structures with templates and processors, the full Centaur, and `MoveToStructureGoal` for Ara, Centaur, Cyclops and Satyr.
- **Added world generation (F6a)**: 24 biome spawns, 15 biome tags, features (olive, pomegranate, golden tree, reeds, ores, 7 harpy nests) and the dimension filter.
- **Added 12 bosses (F5c)**: Cretan Minotaur, Arachne, Talos, Scylla, Giant Boar, Python, Nemean Lion, Hydra, Cerberus, Bronze Bull, Charybdis, Geryon; Talos, the Bronze Bull and Cerberus are summoned by block pattern.
- **Added the creatures (F5b)**: simple monsters, Dryad, Naiad, Lampad, Satyr, Triton, Elpis, Makhai, Sparti, Gorgon, Minotaur, Shade, Cerastes, Automaton, Arion, Pegasus, Unicorn, Golden Ram, Orthus and the Gigante.
- **Added effects, potions, enchantments, banner pattern and brewing recipes**.
- **Added blocks and items**: marble and limestone blocks, goblets, heads, mysterious box, oil lamp, food, bronze items, weapons, tools, armor, legendary items, bows, throwables, instruments and the quest item.
- **Initial Forge 1.21.1 skeleton**: port of Greek Fantasy 19.2.6 (skyjay1, GPLv3) with registry, config and creative tab.

### Known limitations

- Cerberus, Gigante and Orthus heads have no custom block entity or item renderer (the original had one per head): they render as plain blocks, with no special rendering in hand, inventory or when worn. Known visual limitation, planned for a later release.
