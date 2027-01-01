# NeroAgriculture

> Part of the Neroland sci-fi Minecraft mod ecosystem, built on **Neroland Core**.

**Status:** in development — version `0.22.0`, built around the **resource-seed economy**.
Progression runs on the standalone Cosmic-ascent fragment ladder — Territe → Forgite →
Orbite → Colonite → Voidite — with the Fragment Extractor, Fragment Infuser, Seed Synthesizer and
Seed Research Bench driving the datapack-driven resource-fragment conversion chain, plus grow beds,
greenhouses, crop towers, genetics, automation and terraforming. The harvest also feeds kitchens: Galley Stoves cook fifteen
meals, and Serving Counters sell them to players and villagers (see [Kitchens and cooking](wiki/Kitchens-and-Cooking.md)
and [Restaurant](wiki/Restaurant.md)).

Minecraft 1.20.5 on NeoForge requires loader 20.5.21-beta.

## Build targets

- **Minecraft:** 1.20 through 1.20.6, 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2,
  26.2, 26.3, 26.4 and 26.4.1. Fabric has every version, Forge every version but 1.20.5 (Forge has not released
  it), and NeoForge 1.20.2 and later (60 cells).
  Legacy NeoForge 1.20.1 uses the Forge 1.20.1 jar.
- **Java:** 17 through 1.20.4, 21 for later 1.x releases, and 25 for 26.x
- **Neroland Core:** 1.42.0 or newer (below 2.0)
- **Recipe viewers:** JEI and EMI integration begin with Minecraft 1.21.1 (not yet on 26.4)
- Mod id: `neroagriculture` · package `za.co.neroland.neroagriculture`

## Layout

The build is the repo root, with a flattened cross-loader structure driven by Stonecutter:

- `common/` — shared, loader-agnostic source spliced into every loader node
- `fabric/` — Fabric Loom
- `forge/` — ForgeGradle
- `neoforge/` — ModDevGradle
- `stonecutter.gradle.kts` — the real root build script (every build script is Kotlin DSL; the root
  `build.gradle.kts` is a comment-only file kept for Dependabot)

## Building

Neroland Core `1.42.0` is a required dependency. Local builds prefer artifacts published by the
sibling `../neroland-core` checkout; CI and fresh clones use GitHub Packages. See
[`USING-CORE.md`](USING-CORE.md) for setup and authentication details.

```sh
./gradlew :fabric:26.2:build          # one cell
./gradlew :neoforge:26.1.2:build :neoforge:26.2:build :neoforge:26.3:build \
          :forge:26.1.2:build :forge:26.2:build :forge:26.3:build \
          :fabric:26.1.2:build :fabric:26.2:build :fabric:26.3:build   # all nine
```

## Optional integrations

NeroAgriculture needs only Neroland Core. Other Neroland mods are optional and dormant when absent:
it ships a **NeroQuests quest pack** (chapter "Field Ledger", 27 quests) that appears in the quest
book when NeroQuests is installed, publishes Core threshold events (`neroagriculture:tower_output`,
`neroagriculture:terraform_stage`) and record gates that any Core listener can read, and exposes
provider seams for the rest of the ecosystem. NeroColonies can build its **Seed Nursery** and **Mess Hall**. None of this adds a dependency; see the wiki's
[Compatibility](wiki/Compatibility.md) and [NeroQuests integration](wiki/NeroQuests-Integration.md)
pages.

## Telemetry and privacy

NeroAgriculture ships anonymous crash reporting, **on by default** and **opt-out**, via Sentry (EU-region servers) so bugs in
the mod can be found and fixed. Reports carry a stack trace plus version strings (mod / Minecraft /
loader / OS / Java) and the list of loaded mod ids — never names, UUIDs, IPs or world data. Opt out
by setting `telemetryEnabled = false` in `config/neroagriculture.properties`.

Full disclosure, including what player data the mod stores and how erasure works:
[`PRIVACY.md`](PRIVACY.md).

See [`AGENTS.md`](AGENTS.md) / [`CLAUDE.md`](CLAUDE.md) for agent and contributor context.
