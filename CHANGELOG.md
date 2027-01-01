# Changelog

All notable changes to **NeroAgriculture** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.22.0] - 2027-01-01

### Added

- **A company can run your restaurant.** If you belong to a company, for example one from NeroEconomy, a strip above your
  Serving Counter's screen says who players pay. Click it to choose yourself or one of your companies. If the company closes
  or you leave it, the counter pays you again.
- **Order meals from your colony.** With NeroColonies 2.0.0 or later, a colony with a Mess Hall takes orders for Ration
  Wraps, Cookbooks, Bread, Steaks and Baked Potatoes. From level II its Cooks also make Field Stew, Harvest Pie, Mushroom
  Risotto and the Crew Feast, with the normal recipes and the colony's shared power.

### Changed

- Requires Neroland Core 1.42.0.
- Updated NeoForge, Forge and Nerospace to their latest versions.

### Fixed

- Fluid pipes from other mods can now fill Grow Beds and the controllers with Nutrient, and empty the Bioreactor and the
  Biofuel Converter.
- The wiki now says that crops of Orbite tier and higher need a sealed greenhouse on terraformed land too.
- Crashes that another mod caused while the game starts are no longer reported as NeroAgriculture's.
- For contributors: `tools/launch.py`, which the Run, Debug and Server tasks use, also starts on Python 3.8.

## [0.21.0] - 2026-12-28

### Changed

- Block textures have new, slightly brighter shading. Every block keeps its own colours.
- The small lights on machines now glow green, NeroAgriculture's own colour, instead of cyan. Nothing else about a block changes.
- Crops, greenhouse glass and greenhouse doors are unchanged.
- For contributors: block textures are finished by `tools/neroland_style.py` (`--check`).

### Fixed

- For contributors: a full run of `tools/gen_textures.py` works again. It paints the resource fragment, no longer adds two
  unused Field Generator textures, and leaves the finished seed and fragment icons alone when it only fills gaps.

## [0.20.0] - 2026-12-28

### Added

- **Your restaurant in the companion app.** With NeroLink, the app can show your Serving Counters: the dishes left, the price,
  what you sold, today's guests and the emeralds in the till. It never says who bought a meal.

### Changed

- Requires Neroland Core 1.39.2.

## [0.19.0] - 2026-12-27

### Added

- **Kitchens.** The Galley Stove cooks real meals with Nero Flux. Put a Pantry and Prep Counters beside it and they work as
  one kitchen: the stove takes food from the Pantry, and each of the first four Prep Counters makes it a tenth faster.
- **Fifteen meals and the Crew Feast.** Meals use your engineered food, alien produce and ordinary farm goods, feed you
  better and give effects that last for minutes. A Crew Feast is set down as a block and feeds eight.
- **Well Fed**, a new effect of hearty meals that slowly refills your saturation.
- **Cookbooks and Recipe Cards.** Try ingredients to find new dishes. A Cookbook in the stove writes them down, lets you pick
  a dish to cook again and gives a hint for each one you have not found. Two Cookbooks can share what they know.
- **Ration Wraps.** Put them in the stove and the meals come out packed: they stack to 64, with effects three quarters as
  long.
- **Restaurants.** The Serving Counter sells meals to other players for credits, or gives them away on a server without
  credits. Villagers come to eat once a day, pay in emeralds, pay more for a varied menu and sometimes leave a Recipe Card.
- **Mess Hall for NeroColonies**, a dining room in three levels that opens the Cook trade, lifts the colony's morale and,
  from level II, cooks Field Stew for it.
- Six quests in the Field Ledger chapter for NeroQuests, and the milestones First Meal Served, Head Chef and First Guest.
- With Nerospace, dishes and crops that give Oxygen Efficiency also refill a sealed space suit a little.
- Data packs can add dishes (`data/<namespace>/neroagriculture/meals/`), food that guests eat (`neroagriculture:meals`) and
  creatures that come as guests (`neroagriculture:diners`).
- Settings `kitchen.energy_per_tick`, `restaurant.max_price`, `restaurant.villager_guests`, `restaurant.guests_per_day` and
  `compat.nerospace_suits`.
- With JEI or EMI, a meal's page says where it is cooked and how to find it.
- A working kitchen and a small restaurant in `/neroagriculture gallery` and in the Nero Mods Demo world.

### Changed

- Requires Neroland Core 1.39.1.
- Builds against Nerospace 2.24.0.
- Updated the Neroland build plugins to 0.6.3.
- Updated NeoForge for Minecraft 26.4.1 to its latest build.
- For contributors: the Run, Debug and Server tasks in the workspace now build the Neroland mods they need before the game
  starts, through `tools/launch.py`, and the Fabric jars Gradle asks for whichever loader you start. They also cover
  Minecraft 26.4.1.

### Fixed

- Hovering over a gauge shows its numbers again on Minecraft 26.4. The tooltips never showed on seven screens: the status
  screen, Crop Tower, Grow Bed, Genetics Station, fabrication machines, processors and area machines.
- The Field Generator is mined at the proper speed with a pickaxe, and is highlighted as a machine.
- Crash reports no longer include other mods' broken mixins as if they were ours.

## [0.18.0] - 2026-12-24

### Added

- An exhibit in Neroland Core's Nero Mods Demo world (**Singleplayer**, then **Nero Mods Demo**) on Minecraft 26.3 and
  newer: a sealed greenhouse, an ore farm with a Harvester, a fragment and seed line, a crop tower with a Bioreactor and
  a genetics corner, ready-built and powered. See the wiki page Demo World.

### Changed

- Requires Neroland Core 1.37.3.
- Updated the Neroland build plugins to 0.6.1.
- Updated NeoForge, Forge and Fabric API to their latest builds.
- Builds against Nerospace 2.21.0.
- Crash reports name two tags differently (`mc_side` and `build`), because Sentry reserves the old names.
- Rewritten store page description: shorter, current, with a first-hour guide.

### Fixed

- The creative inventory no longer crashes when a Forge client joins a server without NeroAgriculture.
- Two breeding crosses that shipped but were never loaded now work: Grain Loaf with Sunfruit gives Driftmelon, and
  Emberroot with Magmagourd gives Glowcap.
- The End's stellar cycle now applies: crops grow faster in Stellar Bright and slower in Stellar Dark.
- The Seed Synthesizer and seed fusion run on servers that turned owner tracking off, and in machines without an owner
  when research is not required.
- The gallery's Fertiliser Applicator holds a fertiliser it can use.

## [0.17.0] - 2026-12-20

### Added

- Minecraft 26.4.1 on NeoForge, Fabric and Forge.

### Changed

- The Minecraft 26.4 builds now declare 26.4 only; 26.4.1 has its own builds.
- Requires Neroland Core 1.37.0.
- Updated NeoForge for 26.4 to 26.4.0.34-beta and Forge for 26.4 to 26.4-67.0.8.
- Updated the Neroland build plugins to 0.6.0.

## [0.16.2] - 2026-12-17

### Added

- Gallery images in `art/gallery/`, taken by the new `captureGallery` Gradle task (a Fabric 26.4 client game test that
  builds the gallery scene and saves 1920x1080 screenshots; see `art/gallery/README.md`).

### Changed

- Builds against Neroland Core 1.35.2, Nerospace 2.19.3. Neroland Core 1.35.2 or newer is now required.

## [0.16.1] - 2026-12-14

### Changed

- Build: Gradle 9.9.4 and the Neroland convention plugins 0.5.0 (Stonecutter 0.10.1, Fabric Loom 1.20.2,
  ForgeGradle 7.0.42).
- Dependencies: NeoForge 26.4.0.31-beta, Forge 26.2-65.1.8, Neroland Core 1.35.1, Nerospace 2.19.0, Fabric API
  0.155.5+26.1.2, Fabric API 0.161.2+26.2, Fabric API 0.169.4+26.3, Fabric API 0.169.4+26.4, Sentry 8.68.0.
- CI: every GitHub Action now follows its latest major tag, so fixes and minor updates arrive without a change here.
- Tooling: markdownlint 0.42.2 for the local Gradle helper server.

## [0.16.0] - 2026-12-12

### Added

- Hovering an empty upgrade slot now shows which modules the machine accepts: Range Modules on the Auto Planter,
  Harvester and Fertiliser Applicator (with how far they widen the work area), Speed and Efficiency Modules on the
  Fragment Extractor, Fragment Infuser and Seed Synthesizer. The Field Generator and Seed Research Bench say that
  modules have no effect on them.

### Changed

- Dependencies: Neroland Core 1.35.0 (now the minimum), NeoForge 26.4.0.24-beta, Forge 26.4-67.0.4,
  NeroSpace 2.17.1.

## [0.15.0] - 2026-12-11

### Changed

- Upgrade modules now come from Neroland Core. NeroAgriculture no longer registers its own Agriculture Speed Module
  and Agriculture Efficiency Module; every machine takes Core's Speed, Efficiency, Range and Capacity Modules
  (`nerolandcore:speed_module` and the rest) and anything in Core's `neroland:upgrades/*` item tags. Core's Range
  Module now widens the Auto Planter, Harvester and Fertiliser Applicator work area. The old
  `neroagriculture:speed_module` and `neroagriculture:efficiency_module` items convert to Core's automatically when a
  world loads, wherever they are, so modules already in a machine keep working. Their recipes and textures are gone;
  use Core's recipes.
- The Planter is now called the **Auto Planter** (its id, `neroagriculture:planter`, is unchanged).
- Dependencies: Neroland Core 1.33.0 (now the minimum), NeoForge 26.4.0.16-beta, Forge 26.4-67.0.2,
  NeroSpace 2.15.2.
- Build: the main development target is now Minecraft 26.4 (settings plugin 0.4.0); older lines are backports.

## [0.14.3] - 2026-12-10

### Fixed

- Minecraft 26.4: creating or loading a world no longer stops on "Preparing for world creation". Minecraft 26.4
  accepts only its own command argument types, and this mod's commands used Brigadier's text and number arguments,
  which crashed the command setup. They now use Neroland Core's `CommandArguments`, which picks the right type for
  each Minecraft version; the commands work as before.
- Minecraft 26.4: the Biofuel and Nutrients fluid tags no longer name the flowing fluids, which 26.4 folded into
  their source fluids, so the tags load again.

### Changed

- Dependencies: Neroland Core 1.32.0, NeroSpace 2.14.0.
- Store page: the NeroLink app is out of beta, so the description now links to the app instead of the beta sign-up.

## [0.14.2] - 2026-12-10

### Fixed

- Crash reporting could crash the game: when another mod logged an error whose exception chain loops back on
  itself, the log listener followed the loop until the stack overflowed and the log call threw. It now walks each
  chain once, stops after 64 exceptions, and never lets its own failure reach the code that was logging.
- The check that skips other mods' mixin failures stops after 32 causes, so a looping cause chain cannot hang it.

### Changed

- Dependencies: Neroland Core 1.31.1.

## [0.14.1] - 2026-12-10

### Fixed

- The Research Bench now researches Hybrid Gloomvine from Weeping Vines. Vines alone researched both Hybrid Gloomvine and Greenxertz Oxyvine, so the bench picked one of them; Vines now always give Greenxertz Oxyvine.

## [0.14.0] - 2026-12-08

### Added

- Minecraft 26.4 on NeoForge, Fabric and Forge.
- The code is updated for the Minecraft 26.4 API (block sound sets, menu slot sections, the new screen, command permission and client registry calls).
- Create compatibility (optional data, loaded only when Create is installed): the Greenhouse Controller and the
  Terraforming Controller are tagged `create:non_movable`. The greenhouse index and a finished terraformed region
  are keyed by the controller's position, so a contraption may no longer carry either away. See the wiki page
  *Create compatibility*.

### Changed

- Dependencies: Forge 26.4-67.0.0, NeoForge 26.4.0.4-beta, Fabric API 0.169.3+26.4, Neroland Core 1.31.0, Forge 26.2-65.1.7, Forge 26.3-66.1.11, JEI 19.76.1.484 (1.21.1), JEI 27.55.0.122
  (1.21.11), JEI 29.54.0.123 (26.1.2), JEI 31.25.0.136 (26.3), Nerospace 2.13.0, the Neroland convention plugins
  0.3.0.

## [0.12.0] - 2026-12-04

"Seed Nursery."

### Added

- **Seed Nursery** for NeroColonies: a mod building in three levels (`seed_nursery_1` to `_3`, settled, growing,
  growing; 9 x 7, 11 x 9 and 13 x 11) under `data/neroagriculture/nerocolonies/blueprints/`. A small greenhouse of
  Greenhouse Frame and Greenhouse Glass with Void Crystal lights; a Farm Station from level I, a Hydroponics
  Station from level III, fragment-block planters and Crop Tower Frame racks that stay on the same cells as it
  grows. It opens the Farmer trade.
- A NeroColonies crops file (`data/neroagriculture/nerocolonies/crops/seed_nursery.json`, read by NeroColonies
  1.0.0+): while a colony has a Seed Nursery, its Farmers sow Prospora Seeds from colony storage in the outer ring
  of level-3 fields, harvest ripe Prospora and replant it; the needs list asks for 16 seeds when none is stored or
  growing. Only Prospora: the grow-bed, food and alien crops keep their identity in a block entity, which a colony
  never places.
- `tools/gen_colony_blueprints.py` (standard library only; `--check` fails on drift) generates and checks the
  blueprints and checks the crops file; `colony/ColonyBlueprintsTest` checks both.
- Display names `Seed Nursery I` to `III` in `en_us`; wiki page `Colony-Seed-Nursery.md`.

Data only: no Java or manifest dependency on NeroColonies, no new block or item, no tending file, and nothing
gates a NeroAgriculture block, recipe or item.

## [0.11.4] - 2026-12-03

### Changed

- Build: the Gradle scripts use neroland-gradle 0.2.0. Maven Central dependencies are fetched through Google's
  mirror first, so release builds stall less often when Maven Central is slow (`-Pneroland.centralMirror=false`
  turns the mirror off).
- Build: the shared plugins now know which JEI Fabric artifacts exist for each Minecraft line, so the
  `jei_fabric_<mc>=false` overrides in `gradle.properties` are gone.
- The GitHub wiki copy of each page now opens with a link to the same page on nerolandmc.net (wiki publish workflow only; the mod is unchanged).

## [0.11.3] - 2026-12-02

### Changed

- Build: the Gradle scripts now use the shared Neroland convention plugins (`za.co.neroland.*` from
  [neroland-gradle](https://github.com/Neroland/neroland-gradle)), so they hold only what NeroAgriculture does
  differently.

### Fixed

- The 26.x jars now declare an upper Minecraft bound (for example `[26.3,26.4)` on NeoForge, `>=26.3 <26.4` on
  Fabric), so they no longer claim to load on newer Minecraft versions they were never built for.
- Forge: `mods.toml` now declares the minimum Forge build NeroAgriculture was compiled against, and the bundled
  Sentry is the same version (8.64.0) the mod compiles against instead of 8.45.0.
- Forge 1.20-1.20.4: the jar manifest now names the mixin config (with its refmap), as Forge before 1.20.5
  expects.
- Build: a comment-only root `build.gradle.kts` is back so Dependabot's Gradle updates work again; Gradle never
  evaluates it.

## [0.11.2] - 2026-12-01

### Changed

- Build: every Gradle script is now Kotlin DSL (`settings.gradle.kts`, `stonecutter.gradle.kts` and each loader's
  `build.gradle.kts`). The conversion is one to one: the jars, their contents and the build tasks are unchanged.
  The unused root `build.gradle` is gone.

## [0.11.1] - 2026-11-29

### Fixed

- Ducts now move Nutrient from the Bioreactor to grow beds. The Bioreactor used to let fluid out only through
  its bottom face, so a duct on any other side got nothing, and grow beds took no fluid through their bottom
  face, so a duct run under a row of beds did nothing either. The Bioreactor now outputs on every face, and
  beds, the greenhouse controller, crop towers and the terraforming controller accept Nutrient on every face.
- Nutrient no longer leaks back out of crop towers or terraforming controllers. Their bottom face defaulted to
  fluid output, so a duct touching it drained them.
- A pipe can no longer fill a machine with a fluid it cannot use. The Bioreactor and Biofuel Converter accept no
  fluid at all now, and the Nutrient consumers accept only Nutrient. Before, any fluid could get into an empty
  tank, and the machine stopped working until it was broken. Tanks that already hold the wrong fluid are emptied
  when the world loads, except the Bioreactor's and Biofuel Converter's, which can now be piped out.
- The 0.11.0 quest test failed on the Minecraft 1.20.x NeoForge builds, which ship recipes in the older
  `recipes` folder.

### Added

- The Bioreactor pushes Nutrient into any machine touching it, so a bed placed against it needs no pipe. You can
  turn this off in its side configuration.
- The Bioreactor and Biofuel Converter screens show their tank, with a hover tooltip that says whether it is
  filling or draining, and say why the machine is idle: needs Biomass, needs power, tank full, waste slot full,
  or wrong fluid in tank.
- The Nutrient Fluid wiki page has a table of which NeroLogistics pipe carries what, how to set duct faces and
  filters, and a troubleshooting checklist for a Bioreactor that is running while the beds stay empty.

### Changed

- Bioreactors, Biofuel Converters, grow beds, greenhouse controllers, crop towers and terraforming controllers
  placed before 0.11.1 move to the new fluid face layout once, when the world loads. Fluid faces you change after
  that are kept. Item and power faces are not touched.

## [0.11.0] - 2026-11-29

### Added

- Buckets work with Nutrient fluid. Use an empty bucket on the Bioreactor to draw a Nutrient Bucket, and use a
  Nutrient Bucket on a grow bed, greenhouse controller, crop tower controller or terraforming controller to tip in
  1,000 mB. Only whole buckets move; when there is not enough fluid or room, the action bar says so. Before this,
  beds could only be fed by pipe, and the Nutrient Bucket could not be filled or emptied into a machine.
- The Bioreactor and powered grow bed tooltips say where Nutrient comes from and how to move it.
- A Field Ledger quest, **Feeding the Beds**: craft a Bioreactor. Biomass Stock unlocks it.
- A Nutrient Fluid wiki page covering who uses it, how to make it, how to move it and what to check when a bed
  runs dry. Grow Beds, FAQ, Crafting Recipes, Side Configuration, Oxygen and Life Support and NeroQuests
  Integration link to it.

### Changed

- The Oxygen Plant is now called the **Bioreactor**, which is what it does: it turns Biomass into Nutrient fluid.
  The block id stays `neroagriculture:oxygen_plant`, so placed machines, recipes and datapacks keep working.
- A grow bed out of Nutrient now reads "No nutrient (from a Bioreactor)".

## [0.10.0] - 2026-11-27

### Added

- Builds for Minecraft 1.21.3, 26.1 and 26.1.1 on Fabric, Forge and NeoForge, and for NeoForge 1.20.2 and 1.20.3,
  matching Neroland Core's cells. Nerospace has no build for these lines yet, so the planet features stay off there
  until it does. No JEI or EMI build exists for them, so recipe viewers show no NeroAgriculture pages there. On
  NeoForge 1.20.2 machines expose energy, fluid and items through the older capability system.

### Changed

- The Nerospace resource-seed materials take and give the Neroland Core items (`nerolandcore:`), since every
  Nero ore and its raw material moved to Core 1.25.0. Material ids stay `nerospace:`, and these seeds still
  appear only while Nerospace is installed.
- Requires Neroland Core 1.25.0 or newer.

## [0.9.1]

### Added

- Minecraft 1.20 through 1.20.6 on Fabric, 1.20 through 1.20.4 and 1.20.6 on Forge, and
  1.20.4 through 1.20.6 on NeoForge. NeoForge 1.20.5 uses loader 20.5.21-beta.
- Legacy item tags preserve material identity, harvest counts, genetics, species and fragment charge.
- The greenhouse door stays hand-openable on 1.20.x and uses the vanilla oak door sound set.

### Changed

- Requires matching Neroland Core 1.24.0 or newer (below 2.0). JEI and EMI integration begins with
  Minecraft 1.21.1.

### Fixed

- Forge capability registration waits until machines have initialized their side configuration.

## [0.9.0] - 2026-11-26

### Added

- Minecraft 1.20.5 on NeoForge 20.5.21-beta, with Neroland Core 1.24.0 or newer.

- Builds for Minecraft 1.20.5 on Fabric and 1.20.6 on Fabric, Forge and NeoForge, with
  Neroland Core 1.23.0. These builds include the resource-seed economy and vanilla recipes.
  The optional JEI and EMI integration begins with Minecraft 1.21.1.

### Fixed

- Fixed a crash when EMI loads fabrication recipes on Minecraft 26.3. The integration uses
  NeroAgriculture's synced recipe list on that version.

## [0.8.0] - 2026-11-22

### Added

- NeroAgriculture's data now appears in Neroland Core's player data export (`/neroland data exportme`): the
  player's own loaded automation machines (block, dimension, position). Needs Neroland Core 1.20.1.

### Fixed

- Error reports now go through NeroAgriculture's own Sentry client instead of the shared global one, so another
  mod starting Sentry can no longer silence NeroAgriculture's reports or have its own dropped. Handled-error
  reports now carry their `handled` and `source` tags.

## [0.7.1] - 2026-11-26

### Added

- New statistic **Crops Harvested** (`neroagriculture:crops_harvested`): one for every mature crop you harvest, by hand or by breaking it. NeroTrophies uses it for the harvest trophies.
- New milestone `neroagriculture:terraform_complete`, opened for a Terraforming Controller's owner when its project completes (needs `automation.track_owner`, which is on by default).

## [0.7.0] - 2026-11-21

### Changed

- Transitioning to stable versions: the alpha/beta label is dropped from the version number, so this release is **0.7.0** (previously 0.7.0-beta.2). Nothing else changes with the version label.

- Hovering a gauge now shows what it is, how much, and the rate.

### Dependencies

- Updated Neroland Core from 1.17.0 to 1.17.6.
- Updated Nerospace from 2.0.0-alpha.1 to 2.2.0.
- Updated Fabric Loader from 0.19.5 to 0.20.1.
- Updated Fabric API (Minecraft 1.21.1) from 0.116.17+1.21.1 to 0.116.18+1.21.1.
- Updated Fabric API (Minecraft 26.3) from 0.162.0+26.3 to 0.166.2+26.3.
- Updated NeoForge (Minecraft 1.21.1) from 21.1.265 to 21.1.266.
- Updated NeoForge (Minecraft 26.1.2) from 26.1.2.116 to 26.1.2.126.
- Updated NeoForge (Minecraft 26.2) from 26.2.0.90 to 26.2.0.93.
- Updated NeoForge (Minecraft 26.3) from 26.3.0.76 to 26.3.0.103.
- Updated Forge (Minecraft 1.21.1) from 1.21.1-52.1.20 to 1.21.1-52.1.21.
- Updated Forge (Minecraft 1.21.11) from 1.21.11-61.2.4 to 1.21.11-61.2.5.
- Updated Forge (Minecraft 26.1.2) from 26.1.2-64.1.4 to 26.1.2-64.1.6.
- Updated Forge (Minecraft 26.2) from 26.2-65.1.4 to 26.2-65.1.6.
- Updated Forge (Minecraft 26.3) from 26.3-66.0.11 to 26.3-66.1.8.
- Updated JEI (Minecraft 1.21.1) from 19.70.0.468 to 19.70.0.469.
- Updated JEI (Minecraft 1.21.11) from 27.54.0.115 to 27.54.0.116.
- Updated JEI (Minecraft 26.1.2) from 29.47.0.109 to 29.53.0.115.
- Updated JEI (Minecraft 26.2) from 30.42.0.236 to 30.48.0.244.
- Updated JEI (Minecraft 26.3) from 31.12.0.65 to 31.17.0.113.
- Updated the EMI port for Minecraft 26.3 to build+62 on Fabric and NeoForge.
- Updated Stonecutter from 0.9.8 to 0.10.
- Updated the Gradle distribution from 9.8.1 to 9.9.1.
- Updated the Sentry Java SDK from 8.60.0 to 8.64.0.

## [0.7.0-beta.2] - 2026-11-04

Resource-farming overhaul beta.

### Added

- Field Generator: an early coal- or charcoal-powered source for adjacent machines.
- Extraction, research and synthesis recipes for all built-in catalog materials; vanilla ore materials
  also accept their ordinary mining drops as samples.
- Conservative catalog-backed fabrication for explicit material definitions and selected common tagged
  metals, with sample, discovery and research requirements and existing recipe precedence.
- Optional catalog definitions for Nerosium, Nerosteel, Xertz Quartz, Cindrite and Glacite; the three
  planet-specific resources require a visit and their corresponding growing world.
- Optional Mars Hematite and Nyxara Voidglass seeds require their actual items, planet visits and
  matching growing worlds; each has distinct seed and fragment models.
- Optional Stalker Hide and Stalker Sinew material definitions for NeroCreatures.
- Sample-based definitions for string, leather, slime balls, gunpowder, blaze rods and ender pearls.
- Owner-aware progression for crop towers, including Core data erasure and migration of ownerless towers.
- Distinct coal, iron, copper, gold, redstone, diamond and five planetary-material seed models on Minecraft 26.1.2 and newer;
  matching fragments and existing seeds select them from their saved material component.
- Metal, crystal and carbon crop model families, with a generic fallback and migration for existing crops.
- Seed tooltips show catalog-defined base yield, conversion and world or gate requirements. The revised
  catalog network packet requires the same overhaul build on clients and servers.

### Changed

- Territe grow beds now open a passive farming screen with seed and output slots. Seed use on a bed's
  side opens its screen; seed use on top still plants by hand.
- Automatic common-metal recipes and generic conversion exclude ore-only discoveries, including config
  overrides, to avoid farming ore blocks. Explicit datapack definitions and conversion recipes remain available.
- The Field Generator recipe unlocks in the vanilla recipe book from its ordinary crafting ingredients.
- Speed and yield fertiliser can be applied directly to grow beds by hand.
- Positive seasonal yield modifiers no longer round a productive resource harvest down to zero.
- Crop towers respect material world restrictions and report a wrong-world seed without consuming it;
  manual and automated harvests also leave existing crops intact when their required world changes.
- Fresh coal crops yield two fragments instead of one, reducing the wait for the first conversion.
- Resource crops grow faster on random ticks, shortening the wait for starter and higher-tier harvests.
- The research bench uses a crafting table instead of a lectern, reducing the early book and leather cost.
- A crop can roll for a bonus seed on its first harvest only, preventing repeated copying of its genetics.
- Player-bound automation uses its recorded owner; it pauses when that owner is unavailable, and older
  ownerless machines can be claimed by opening them with owner tracking enabled.

### Fixed

- Crop towers can use stored power for hostile-environment growth even when the cost exceeds their
  external transfer rate; the low-power status accounts for the environment surcharge.
- Grow beds, greenhouses, area machines and terraforming controllers use their stored energy for internal
  work instead of limiting each operation to the machine's external transfer rate.
- Resource crop textures now use neutral shading so material tints remain visible instead of darkening
  red and purple crops against green pixels.
- Coal dropped by ordinary mining is accepted for extraction, research and seed synthesis; coal ore
  blocks remain accepted where the common coal ore tag is available.
- Alloy fusion now checks the target material's discovery and research when research is enabled.
  Existing seeds and world data are unchanged; fusion recipes need a matching research recipe.
- Harvest yield caps and catalog-defined material colours now apply consistently across farm paths.

## [0.6.1-beta.1] - 2026-10-31

First NeroAgriculture builds for Minecraft 1.21.x, companion-client support, a two-way Nerospace
environment bridge and two POPIA/GDPR fixes. No block, item, recipe or tag id changes, and no gameplay
balance change. Existing worlds load unchanged. **Now requires Neroland Core 1.17.0 or later** on every
Minecraft version.

### Added

- **Minecraft 1.21.x builds.** NeroAgriculture now also builds for Minecraft 1.21.1, 1.21.4, 1.21.5,
  1.21.8 (also runs on 1.21.7), 1.21.10 (also runs on 1.21.9) and 1.21.11, on NeoForge, Fabric and
  Forge, next to the 26.x jars. The 1.21.x jars need Java 21. Crops, grow beds, machines, greenhouses,
  terraforming, the optional Nerospace integration, saved data and player-data export and erasure work
  the same as on 26.x. JEI recipe pages are included on every version and EMI pages where EMI exists
  (1.21.1 and 26.x). On Fabric 1.21.2 to 1.21.8 the server does not send fabrication recipes to the
  client, so JEI there shows no fabrication pages. On 1.21.1 the recipes are converted to that
  version's format at build time.

**Nerospace environment and oxygen bridge**

- On Nerospace planets, Nerospace now answers the open-air growing environment directly — atmosphere,
  hazard and terraforming stage — instead of NeroAgriculture guessing from its own dimension table. The
  practical effect is that a **terraformed** planet supports open-sky farming while a dead one still
  needs a sealed greenhouse.
- A formed, powered greenhouse publishes its oxygen production back into Nerospace's atmosphere model
  as a bounded, expiring contribution around the controller. Breaching, unpowering or breaking the
  greenhouse retracts it at once.
- Nerospace stays silent for the overworld, the nether, the end and every other mod's dimension, so
  datapack environments are never overridden. A completed local terraforming project still wins over
  Nerospace's reading of the same spot.
- New config key `compat.nerospace_environment` (default `true`, server-authoritative).
- Nerospace is consumed as an **optional compile-only** dependency (`nerospace_version`, new, pinned
  to `2.0.1` — the first Nerospace release built for every Minecraft version NeroAgriculture supports;
  an older Nerospace is refused by the loader). It is listed as optional in all three manifests, is neither
  shipped nor required, and every Nerospace type sits behind a holder class the JVM only loads once
  the mod is confirmed present — so the mod runs unchanged with Nerospace absent. Nothing reflects.
- **Not wired, deliberately:** `CycleApi` (Nerospace exposes no public space-weather query) and the
  terraforming overlay hand-off (Nerospace's overlay API is claim-gated and needs an acting player, so
  forwarding our block-entity events would be a silent no-op on every server).
- **Privacy:** nothing player-identifying crosses this seam in either direction. The environment query
  carries no actor, and the oxygen source id is derived from the greenhouse controller's block
  position, never from its owner.

**NeroLink module** (`za.co.neroland.neroagriculture.link`, module id `neroagriculture`, schema `1`)

- NeroAgriculture now registers with Neroland Core's link registry, so a companion client can show you
  your own farm. Four read sections — `crops` (your grow beds, what is planted and what is blocking
  it), `machines` (fabrication, area and terraforming machines with progress), `greenhouse` (the
  greenhouses enclosing your beds: seal state, volume, oxygen, leak) and `fragments` (per-tier progress
  up the Cosmic-ascent ladder, discovered materials and gate state).
- Two owner-scoped live topics — `greenhouse` (a greenhouse you farm in changed seal state) and
  `terraforming` (one of your projects reached a new stage) — plus one rate-limited alert when a
  greenhouse you farm in stops being sealed. No broadcast topics: a farm is not a public place.
- **One action, `acknowledge_alert`, and nothing else.** Every other candidate write creates items,
  consumes items or changes the world, which is the class of action that should require being in the
  world. No link action can plant, harvest, fertilise or alter crops.
- **No `towers` section.** The Crop Tower Controller records no owner and its in-world gate check falls
  back to `getNearestPlayer`, which is not a permission model — a player idling near somebody else's
  tower would have been handed its contents. The section is omitted rather than approximated, and
  becomes available (additively) once the controller records a placing player. `greenhouse` passes the
  same test only because it is scoped indirectly: a greenhouse is reported to you when it encloses a
  grow bed *you* own, so the authorisation comes from the bed.
- New config key `link.module_enabled` (default `true`); `false` registers nothing at all. A failure
  registering the module is logged and swallowed — farming is unaffected.
- New wiki page [Link module](wiki/Link-Module.md), and the new surface is disclosed in
  [`PRIVACY.md`](PRIVACY.md) and [Privacy and erasure](wiki/Privacy-and-Erasure.md).

### Fixed

- Crafting recipes now unlock in the recipe book the first time a player picks up one of their ingredients (45 recipe-unlock advancements, generated by `tools/gen_recipe_unlocks.py`; run it again after adding a recipe, `--check` verifies).
- **Machines, grow beds, controllers and fragment blocks drop again when mined with a pickaxe.**
  The mod shipped no `minecraft:mineable/pickaxe` block tag, so every block that needs the correct
  tool (grow beds, all machines and controllers) dropped nothing when broken, and the frames, glass,
  door and fragment blocks mined slowly. They are now all tagged as pickaxe-mineable (any pickaxe
  tier). Crops and fluids are unchanged.
- **Block and loot drops work as intended on Minecraft 26.3** (NeoForge, Fabric and Forge). Minecraft
  26.3 changed the loot-table file format and silently ignores the old one, so conditions and drop
  modifiers (explosion survival, door/slab block-state checks, drop counts, random chances) were skipped.
  The 26.3 builds now ship every loot table in the new format. 26.1.2 and 26.2 were not affected.
- **The erasure tombstone store no longer crashes the server on a corrupt file.**
  `ErasedOwners.get` read `data/erased_owners.dat` straight through `computeIfAbsent`, and it is
  consulted on *every owned block-entity load* — so an unreadable file threw once per chunk load,
  forever, **and** stopped erased owners being dropped from saved NBT. That made it an erasure failure,
  not only a stability bug. Every fetch now routes through Neroland Core's shared
  `za.co.neroland.nerolandcore.data.SavedDataRecovery` (Core 1.15.0, the version already required),
  with the primary → last-known-good backup → fresh-store ladder used across the ecosystem, reporting
  the failure as handled telemetry instead of crashing.
- **Erasure and retention now reach the recovery backup.** The backup is a second copy of the same
  UUIDs, so a new tombstone is forced into it in the same request that records the erasure, and an
  expired tombstone is forced out of it in the same pass that prunes it — the
  `privacy.erasure_retention_days` window applies to both copies.
- **The Nerospace planet-visit adapter's session map is registered for erasure.** The in-memory
  last-seen-dimension entry was session-scoped and therefore low risk, but an erasure request now
  clears it immediately rather than waiting for the player to disconnect.

### Changed

- **Now requires Neroland Core 1.17.0 or later.**
- Release uploads now target CurseForge and GitHub Releases only.
- Removed automatic project description and gallery uploads.
- Renamed the website overview source to `art/description.md` and refreshed public documentation links.
- **The Nerospace visit-history backfill now calls Nerospace's public API directly.** On join,
  historical planet visits are read from `NerospaceVisits.visitedPlanets` (Nerospace 1.0.3+) through
  the same optional compile-only dependency as the environment bridge, replacing the reflective
  `compat/nerospace/NerospaceVisitHistory` probe that guessed at method names. Behaviour is unchanged
  — visits made before NeroAgriculture was installed are still backfilled once per join, and live
  tracking still compares dimension ids — and any failure still degrades silently to live tracking.
  The `compat.nerospace_visits` description now names Nerospace 1.0.3+ instead of `1.0.0-beta.8`.

## [0.5.0-beta.1] - 2026-10-11

Survival crafting recipes for every machine, controller, grow bed and farm block, a NeroQuests quest
pack, four personal milestone gates and a terraforming channel. Requires Neroland Core 1.15.0; still no
other dependency (NeroQuests stays optional).

### Added

- **Survival crafting recipes** for the whole block line, which until now was creative-only: the
  Fragment Extractor (iron, copper, a furnace, a piston and redstone — vanilla only, so Territe
  extraction is reachable from a fresh world) and the Territe Grow Bed (iron, a composter, dirt); the
  Fragment Infuser, Seed Synthesizer, Seed Research Bench, Planter, Harvester, Fertiliser Applicator,
  Fertiliser Processor, Greenhouse Frame (x8), Greenhouse Glass (x8), Greenhouse Controller, Crop Tower
  Frame (x4), Crop Tower Controller, Speed Module and Efficiency Module, all costing Territe Fragments
  plus vanilla parts; the Genetics Station, Pollination Beacon, Oxygen Plant and Biofuel Converter at
  Forgite; the Terraforming Controller and Terraforming Seed at Orbite; each higher grow bed from the
  bed below it plus four fragments of its tier; and a Blank Seed from wheat seeds, paper and a Territe
  Fragment. Recipes carry no progression gate: the fragment ladder itself paces them. See the wiki's
  Crafting Recipes page.
- **NeroQuests quest pack** — chapter `neroagriculture:field_ledger` "Field Ledger", 15 quests — that
  appears in the quest book when NeroQuests is installed; inert otherwise, no dependency. Five
  vanilla-ingredient crafts (fertilisers, biomass, crop waste) lead to the `ledger_opened` capstone,
  four gate quests follow the tier ladder (Refinement to Ascension), four record personal milestones
  (`first_reaping`, `seed_scholar`, `under_glass`, `vertical_farm`) and one server-wide world-log quest
  (`green_world`) completes when a terraforming project in any dimension reaches Complete.
- **Record gates** `neroagriculture:first_research`, `first_harvest`, `greenhouse_keeper` and
  `tower_grower`: player-scope Neroland Core gates the mod opens once for a player when they complete a
  Seed Research Bench research, harvest a mature NeroAgriculture crop by hand, open a running
  Greenhouse Controller or open a formed Crop Tower Controller. They have no prerequisites and gate
  nothing; the tier gates (`refinement` to `ascension`) are unchanged and keep their prerequisites. The
  greenhouse and tower milestones are recorded on interaction, so neither controller stores an owner.
- **Threshold event `neroagriculture:terraform_stage`** on Neroland Core's `ThresholdEvents` bus,
  fired on every terraforming stage change. Scope = the dimension id (never the position, the project
  id or a player); value and threshold = the stage (Seeded 1, Growing 2, Stabilising 3, Complete 4);
  `rising` is `false` only for a rollback to Dormant (0). The in-process `AgricultureApi` terraforming
  event is unchanged.

### Changed

- **Requires Neroland Core 1.15.0** (was 1.13.0): the `ThresholdEvents.fire(sourceModId, crossing)`
  overload. `neroagriculture:tower_output` crossings now name `neroagriculture` as their source too.
- The four tier quests in the quest pack are visible from the start (they were hidden behind their own
  gate while the ladder had no survival recipes).

## [0.4.0-beta.1] - 2026-10-11

Item tags for tag-keyed pricing, and a crop-tower output threshold event. Neroland Core only: no new
dependency (NeroEconomy is not needed for any of this).

### Added

- **Item tags** for data packs and economy mods to key on, so a tag-keyed commodity follows every new
  item with no code: `#neroagriculture:fragments` (the five tier fragments; the component-keyed
  `resource_fragment` stays out because its identity is in item components),
  `#neroagriculture:fertilisers` (fertiliser, speed and yield fertiliser) and `#neroagriculture:biofuels`
  (biofuel canister and bucket). The fragments and biofuels already sit in `c:fragments` and `c:biofuels`.
- **Threshold event `neroagriculture:tower_output`** on Neroland Core's `ThresholdEvents` bus. Scope = the
  dimension id (never a player); value = items harvested by every crop tower in that dimension in the
  last in-game hour (1,000 game ticks of server game time, a rolling window in ten 100-tick steps);
  threshold = new config `crop_tower.output_event_threshold` (default 512, 0 = off); `rising` is `true`
  once when the total reaches the threshold and `false` once when it drops back below. In-memory only, so
  a restart announces nothing. Usable by NeroQuests' `custom_event` and NeroEvents.

### Deprecated

- `AgricultureApi.PremiumGoodsProvider`, `AgricultureApi.PremiumGood`, `AgricultureApi.PREMIUM_GOODS` and
  `CompatContracts.registerPremiumGoodsProvider`. They were never implemented or read, priced in energy
  rather than credits, and keyed on a player. Price NeroAgriculture goods through the item tags above
  instead. Kept so existing callers still compile.

## [0.3.0-beta.1] - 2026-09-24

JEI and EMI recipe pages for the fabrication machines.

### Added

- **JEI and EMI pages for all six fabrication recipe types:** Material Extraction, Fragment Infusing,
  Fragment Fusion, Seed Synthesizing, Material Conversion and Seed Research, with the Fragment
  Extractor, Fragment Infuser, Seed Synthesizer and Seed Research Bench as workstations. Each page shows
  what the machine actually takes and gives, including the slots the recipe file does not list (a
  synthesizer's Tier Fragments and Prospora Seed, an infuser's Blank Seed, an extractor's Resource
  Fragment), plus the energy and time before upgrades. Resource Fragments and Seeds carry their
  material, so they read as "Iron Fragment", "Steel Seed" and so on. EMI support targets the community
  EMI Unofficial Port (Unstable), the only EMI build for Minecraft 26.x, on NeoForge and Fabric. With JEI
  and EMI both installed, the pages show once. Both viewers stay optional. See the wiki's Recipe viewers
  page.
- **Recipe sync for the fabrication recipes** on NeoForge and Fabric. 26.x clients no longer receive the
  full recipe list, so the server now sends the six fabrication recipe types to clients for the recipe
  viewers. Recipe definitions only; no player data.

## [0.2.1-beta.1] - 2026-09-24

### Fixed

- **Fabric: the game no longer crashes while loading.** The client registered the Resource Crop's tint
  against Minecraft's block colours during client start-up, before those colours exist, so Fabric
  clients stopped with a `NullPointerException` from `Minecraft.getBlockColors()`. The tint is now
  registered through Fabric API's `BlockColorRegistry`, which holds it until the colours are ready. Crops
  keep the same tint. NeoForge and Forge were not affected.

## [0.2.0-beta.1] - 2026-09-20

Minecraft **26.3** support. No gameplay, id, tag or config change.

### Added

- **Minecraft 26.3** as a new Stonecutter node on every loader — NeoForge `26.3.0.7-beta`,
  Forge `26.3-66.0.2` and Fabric (fabric-api `0.161.0+26.3`, NeoForm `26.3-1`) — built alongside
  26.1.2 and 26.2, so every release now ships **nine** loader × version jars.

### Changed

- VS Code run/debug configurations (`.vscode/launch.json`, `.vscode/tasks.json`) gain the three
  26.3 cells; the "Build all" task now builds all nine.
- CI (`multiloader.yml`, `publish.yml`) builds, attaches and publishes the 26.3 jars.
- Requires **Neroland Core 1.13.0** (was `1.8.0`) — the first Core release with a 26.3
  build. The loader range still derives from the pin (`[${nerolandcore_version},2.0)`).
- JEI pins moved to the newest published builds on each Minecraft version: `29.40.0.101` (26.1.2), `30.35.0.223` (26.2) and `31.3.0.18` (26.3). Compile-time API only — JEI remains a soft dependency and the shipped jar gains no hard requirement.

### 26.3 port notes

- Block classes build their codecs through Core's `BlockCodecs` (26.3 removed block-type codecs); `codec()` is kept without `@Override` so one source compiles on every version.
- 26.3 API differences are handled with Stonecutter blocks: `PoseStack#rotate` (was `mulPose`), the new `Prediction` argument on `drop` / `placeItemBackInInventory`, `setPermanentlyInvulnerable`, and similar renames.
- Crop `playerDestroy` overrides follow 26.3's `ServerLevel` / `ServerPlayer` signature. `PushReaction` constants follow 26.3's renames (`IMMOVEABLE`, `POPPED`).
- Build: the shared `common/` Java source is now preprocessed by Stonecutter for every non-active node (`stonecutterProcessCommon`), so common code can carry `//? if >=26.3 {` blocks, and `common/src/main/resources-<mc>` overlay folders are merged over the shared resources for matching nodes (`mergeCommonResources`). The active node still compiles the raw `common/` folder.
- Build plugins aligned with Neroland Core: ModDevGradle `2.0.147` (the older 2.0.141 cannot set up NeoForge 26.3), ForgeGradle `7.0.40`, Stonecutter `0.9.8`.

## [0.1.0-beta.1] - 2026-07-30

The **resource-seed economy** release. The mod is reframed around a standalone fragment ladder with
NeroAgriculture-native progression: the word "essence" is gone, every machine reports through a real
screen, and a full code + design audit was remediated in the same
cycle. Builds green across all six loader×MC cells (Fabric/Forge/NeoForge × 26.1.2/26.2).

### Added

**The fragment ladder and resource seeds**

- **Cosmic-ascent fragment ladder** — five tier items **Territe → Forgite → Orbite → Colonite →
  Voidite Fragment** (replacing the essences), condensed 4:1 up the ladder on the **Fragment
  Infuser** with steeply scaling NeroFlux + time costs. The per-resource drop is the **Resource
  Fragment**; compacted fragment blocks and decor follow the same naming.
- **Native, standalone progression** — NeroAgriculture-owned datapack gates `refinement` /
  `synthesis` / `transmutation` / `ascension` that open themselves as each tier's fragments are first
  produced, so the whole ladder is reachable with only Neroland Core installed.
- **Resource seeds require the real resource**: synthesized from the resource + tier-scaled matching
  fragments + a **Prospora Seed** — seeds amplify what you have found, never mint what you haven't.
  Harvests have a configurable seed-return chance (`growth.seed_return_percent`, default 10%).
- **Prospora base crop** — a farmland-planted bootstrap crop dropping Territe Fragments + its seed.
- **Fusion / alloy seeds** — data-driven `fragment_fusion` recipes on the Infuser; curated Steel,
  Energized Steel (dormant-safe) and Core-native Nero Alloy, fully datapack-extendable and clamped by
  `fusion.enabled` / `fusion.max_tier`.
- **Generic fragment → resource conversion** for every catalog material (per-material recipe JSONs
  still override), and a **dynamic creative tab** listing one seed per synced catalog material.
- **Tag-driven discovery** across `c:ingots/gems/ores/dusts/raw_materials`, with per-resource
  tier/gate/yield/conversion/colour/enabled overrides and a configurable default tier for unknown
  materials (`discovery.default_tier`, default Orbite).
- **Resource-colour tinting** — seeds, fragments and planted crops tint to their resource's ingot
  colour on all three loaders, driven by the shared colour resolver.

**Machines, screens and UX**

- **Every machine now has a real screen** in the shared texture-free style: fabrication machines,
  Genetics Station, Crop Tower, Grow Beds, Planter/Harvester/Fertiliser Applicator, the processors,
  and slot-free status panels for Greenhouse / Terraforming / Pollination Beacon. All gauges are
  labelled (Energy / Nutrient / Progress), and gauge values sync as a fraction of the live configured
  capacity.
- **Growth progress readouts** — Grow Beds show a live growth bar for the planted crop; Crop Towers
  show average growth plus a "Ripe n/m" mature-slot counter.
- **In-GUI build guides** — the Crop Tower and Greenhouse Controller screens carry a scrollable
  left-hand guide (with a block-layer sketch) walking through the build steps.
- **Working-area hologram toggle** on the area machines (end-rod outline, persisted per machine).
- **Grow beds are hopping pots** — auto-harvest into four hopper-extractable output slots and
  auto-replant from the seed slot; the full farm loop automates on the bed.
- **Greenhouse Door** — a two-block metal-and-glass airlock door: it counts as sealed shell whether
  open or closed, so walking in never breaches the greenhouse. Crafted 2×3 from Greenhouse Glass over
  Greenhouse Frame (yields 3).

**Ecosystem integration**

- **Nerospace planet-visit adapter** (runtime-guarded, no hard dependency): planet visits grant Core
  `material_discovered` milestones for planet-bound materials, making Nerospace-restricted materials
  researchable; historical visits backfill when Nerospace ≥ 1.0.0-beta.8 is present. Toggle:
  `compat.nerospace_visits`.
- **Optional sibling overlays** (`progression.sibling_overlays`, default off): higher tiers can
  additionally require the matching Neroland arc gate a sibling mod drives open — dormant-safe,
  standalone play is never blocked.

### Changed

- **Progression posture (playtest decision, 2026-07-16):** hard tier gates are **off by default** —
  no machine step or material is gate-blocked out of the box; the native gates stay registered for
  packs that want unlocks back. Pacing comes from the economy (real-resource sacrifice, the 4:1
  ladder, NF + time, yield caps) plus **Seed Research, now required by default**
  (`progression.require_research=true`).
- **Gate unlocks and machine/crop/pollination checks are owner-bound** (placer-recorded,
  erasure-covered), with a nearest-player fallback only for ownerless blocks.
- **Crop towers respect the environment**: per-layer climate checks with a configurable NeroFlux
  surcharge in hostile environments (`crop_tower.hostile_environment_nf_multiplier`, default 4)
  instead of bypassing the system.
- **Area machines** (Planter/Harvester/Applicator) start at a 7×7 area, extendable to 13×13 with
  range upgrades.
- **Biofuel is a fluid in its own right** — own properties, bucket and liquid block (lighter and
  runnier than nutrient) instead of sharing nutrient's definition.
- **Food & alien content de-emphasised** to a clearly-labelled secondary system; nothing removed.
- **Texture set repainted** to the fragment naming with a ~15% darker lab palette; tinted items use
  neutral greyscale bases so the resource colour multiplies cleanly.
- Internal: canonical cross-loader machine and screen tables in `common` (new machines can no longer
  silently miss capabilities or screens on one loader).

### Fixed

**Audit remediation (2026-07-29)**

- **Recipe lookup no longer scans and sorts the whole recipe manager every tick** — per-type cached
  index plus an idle gate on the fabrication machines; material matching cached per catalog.
- **Breaking a Grow Bed or Foundation Machine no longer voids its inventory**; all machines drop
  contents from the removal hook, covering creative breaks and explosions.
- **Crop block entities sync to the client** — in-world crop tints render the real material colour;
  grow beds no longer broadcast a full sync packet on every dirty-mark.
- **Server-scoped static caches are cleared on server stop** (terraforming regions, greenhouse index,
  cycles, catalog, gallery records, visit tracking) instead of leaking into the next world.
- **Forge honours per-side machine side-config dynamically**, matching Fabric/NeoForge.
- **Platform services preload at construction** even with telemetry opted out (mid-tick ServiceLoader
  crash class).
- **Player-data erasure reaches machines in unloaded chunks** via a persisted tombstone set with a
  retention window (`privacy.erasure_retention_days`, default 90). (POPIA/GDPR)
- **Greenhouse oxygen contributions are retracted** on breach/unpower/removal.
- Plus a full medium/low sweep: synthesizer hopper filter matches its recipe; tower harvests no
  longer burn fertiliser on jammed outputs and split yields across stacks; dedicated-server clients
  resolve materials/species from the synced catalog; screens no longer hard-code gauge maxima;
  compatibility panels cached per screen; menu slot filters, parser hardening, unified colour
  parsing, aggregated reload logging, surgical `gallery clear`, network action validation, Fabric
  dedicated-server classloading, zero-yield age reset, and client cache clearing on disconnect.

**Playtest and rendering fixes**

- **All machines accept battery/pipe power** — every machine exposes energy + fluid (side-config
  gated) and items on all three loaders.
- **Fluids render on all three loaders** (animated still/flow sprites; previously missing-texture
  checkerboard outside NeoForge).
- **UI overlap sweep** — fabrication, area-machine, grow-bed, genetics and tower screens re-banded so
  labels, slots and text never collide; the Crop Tower screen gained dedicated rows for its gauges,
  growth bar and status line.
- **Right-click with an item in hand opens machine UIs** instead of placing the held block; crops are
  walk-through (`noCollision`); block items translate via their block keys; seeds and fragments are
  named for their resource ("Iron Seed", "Redstone Fragment").
- **Gallery**: exhibits record what they place so `clear` removes exactly that; fluids and doors are
  excluded from the floating grid; the greenhouse exhibit's battery no longer blocks the controller's
  face and the dome has a walk-in Greenhouse Door.

### Notes

- **Privacy (POPIA/GDPR):** player data is UUID-only, opt-out, and routed through Core's shared
  `PlayerDataErasure` hook — now including unloaded-chunk machine owners via erasure tombstones;
  telemetry carries no personal data. See [Privacy and erasure](wiki/Privacy-and-Erasure.md).
- **Build:** all six cells compile and pass `ecjCheck` and unit tests. The new screens, door and
  tint paths are compile-verified; in-game visual checks continue on the dev machine.

## [0.0.1-alpha.2] - 2026-07-13

First consolidated alpha of NeroAgriculture — a sci-fi farming mod built on **Neroland Core**,
targeting **MC 26.1.2 and 26.2** on **Fabric, Forge and NeoForge** (the "six cells"). This release
brings the mod from an empty multiloader skeleton to a feature-complete alpha spanning the full
grow-to-fabricate loop, greenhouses, automation, genetics, life support, terraforming, and a cohesive
hand-authored art set.

### Added

**Material catalog and fabrication chain**

- Data-driven **material catalog** with conservative built-in defaults, a discovery scan cap, and
  datapack overrides/blacklist by material id. Server-authoritative, synced to clients.
- The **Essence Extractor**, **Essence Infuser**, **Seed Synthesizer** and **Seed Research Bench**,
  plus material/charged/blank seeds, the five neutral **essences** and **Material Essence**, with
  extracting / infusing / synthesizing / researching / conversion recipes.
- Per-tier **yield curves and yield caps**, progression-gate enforcement at start and completion,
  and an operator diagnostics command (`/neroagriculture catalog list|show|errors|report`).

**Resource crops and grow beds**

- **Resource crops** with eight growth stages, grown on tier **grow beds** (Terran, Industrial,
  Orbital, Colonial, Deepvoid). Right-click a fully grown crop to harvest its essence — the crop
  stays planted.
- Grow beds consume energy + nutrient per growth by tier; Terran is ungated and free.

**Food, alien crops and genetics**

- **Food** and **alien** species crops, food seeds, **Engineered Food** and **Alien Produce**, food
  effects and hybrid signature effects, and synthesizer gating for alien acquisition.
- **Genetics** — deterministic traits, breeding, mutations and pollination via the **Genetics
  Station** and **Pollination Beacon**.

**Greenhouses and growth conditions**

- Sealed **greenhouse** multiblock with cached validation, a dimension-based **environment model**,
  climate/growth-condition evaluation, and per-crop blocked-reason status.

**Automation, fertiliser and life support**

- **Planter**, **Harvester** and **Fertiliser Applicator** area machines with POPIA-safe opt-out
  owner tracking; **Fertiliser Processor** plus speed/yield fertilisers and per-bed dosing.
- **Oxygen Plant / Bioreactor** closed-loop life support with an oxygen-contribution seam.

**Biofuel, essence blocks and crop towers**

- **Biofuel** fluid + **Biofuel Converter** (renewable, below-primary-generation baseload) with a
  provider seam and `c:` energy/fuel tags.
- Compacted **essence blocks** for all five tiers, the finite **Essence Decor** block, and 9↔1
  compression recipes.
- **Crop Tower** controller + frame with virtual-slot batched plant/grow/harvest cycles.

**Seasonal cycles, terraforming and compatibility**

- Datapack-driven **seasonal/stellar cycles** applying growth and yield modifiers.
- **Terraforming** — staged region conversion via the Terraforming Controller + Terraforming Seed,
  with an environment region-override seam.
- **Compatibility** facade (`CompatContracts`) and `c:` discovery tags — every third-party
  integration is dormant-safe when the other mod is absent; NeroAgriculture hard-depends on Core only.

**Visuals and UI**

- A cohesive **"hydroponics lab"** texture set for every block and item (bright composite housing +
  bio-green accent + soil/foliage organics), generated procedurally by `tools/gen_textures.py`; the
  five essence tiers are coloured from the material catalog so art stays in lockstep with data.
- **Eight distinct growth sprites** per crop family (resource / food / alien) as cross models.
- **Layered multi-element 3D block models** for machines, grow beds and the beacon (plinth + inset
  body + console + posts; walled soil trays; column + lens), matching NeroTech/NeroSpace.
- **Per-machine GUI screens** dispatched by machine kind (Extractor / Infuser / Synthesizer /
  Research Bench), each with its own accent and input→process→output diagram.
- **`/neroagriculture gallery`** creative showcase command with a working demonstration **farm**
  (powered + nutrient-fed tier beds growing representative ores) and `gallery clear`.

**Telemetry, docs and tooling**

- Opt-out, anonymous **Sentry** crash reporting (EU ingest) — NeroAgriculture-only filtering, PII
  scrubbing, de-duplication and a per-session cap; toggle with `telemetryEnabled` in
  `config/neroagriculture.properties`. Adds a `PlatformInfo` ServiceLoader seam.
- Full player- and contributor-facing **wiki** under `wiki/`, plus a **wiki sync** GitHub workflow
  that publishes it to the repository wiki.

### Fixed

- **Own creative tab** — NeroAgriculture's items now live in their own creative tab instead of
  Neroland Core's.
- **Block render occlusion** — non-full-cube machines, beds and the beacon are now `noOcclusion`, and
  greenhouse glass uses a dedicated block that culls shared faces against adjacent glass (fixing the
  transparent-model-on-solid-block artefact).

### Notes

- **Privacy (POPIA/GDPR):** all player data is UUID-only, opt-out, and routed through Core's shared
  `PlayerDataErasure` hook; telemetry carries no personal data. See
  [Privacy and erasure](wiki/Privacy-and-Erasure.md).
- **Build:** all six loader×MC cells compile and pass `ecjCheck` and unit tests. Full in-game runtime
  verification across every cell is tracked for a later pass.
