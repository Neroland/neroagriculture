# NeroAgriculture Wiki

Player- and contributor-facing documentation for **NeroAgriculture**, part of the
Neroland ecosystem. Built on **Neroland Core**.

> **Status:** resource-seed economy rework. The Field Generator provides starter power. The built-in
> catalog has research and synthesis recipes; common tagged metals have a conservative fallback.
> Other discovered materials may need a datapack definition or recipes.

Minecraft 1.20.5 on NeoForge requires loader 20.5.21-beta.

## Minecraft versions

NeroAgriculture supports Minecraft 1.20 through 1.20.6, 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11,
26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4 and 26.4.1. Fabric has every version, Forge every version but 1.20.5 (Forge has
not released it), and NeoForge 1.20.2 and later. Legacy NeoForge 1.20.1 uses the Forge 1.20.1 jar.
Use Java 17 through 1.20.4, Java 21 for later 1.x releases, and Neroland Core 1.39.1 or newer
(below 2.0) for the same game version and loader. JEI and EMI integration begins with 1.21.1 and is not yet available on
26.4.

## The core loop

NeroAgriculture is a *resource farm*: **craft a resource seed → grow it → harvest the resource**.

1. **Extract** a resource with the **Fragment Extractor** to get **Tier Fragments** (the ladder
   currency) plus a component-tinted **Resource Fragment**.
2. **Upgrade** Tier Fragments up the five-step **Cosmic-ascent ladder** — Territe → Forgite → Orbite →
   Colonite → Voidite — in the **Fragment Infuser** (NeroFlux-powered). Producing each tier opens the
   next native progression gate, so the whole ladder is reachable standalone.
3. **Craft a Prospora Seed** (the base item) and synthesize a **Resource Seed** in the Seed Synthesizer
   from *the real resource + matching Tier Fragments + a Prospora Seed*.
4. **Grow** the Resource Seed on a tier grow bed; harvest **Resource Fragments**; convert **N
   Fragments → the resource**.
5. **Fuse** two resources into an **alloy seed** (e.g. Iron Fragment + Coal → Steel) in the Infuser.

See [Resource-seed economy](Resource-Seed-Economy.md) for the full walkthrough.

## Contents

- [Demo World](Demo-World.md) — walk through a ready-built, running farm from the Singleplayer menu.
- [Resource-seed economy](Resource-Seed-Economy.md)
- [Fusion and alloy seeds](Fusion-and-Alloy-Seeds.md)
- [Sibling-mod progression overlays](Sibling-Overlays.md)
- [Nerospace integration (planet visits)](Nerospace-Integration.md)
- [NeroQuests integration (quest pack and milestone gates)](NeroQuests-Integration.md)
- [Crafting recipes](Crafting-Recipes.md)
- [Material catalog and crop storage](Material-Catalog-and-Crop-Storage.md)
- [Resource crops](Resource-Crops.md)
- [Resource fragment](Resource-Fragment.md)
- [Grow beds](Grow-Beds.md)
- [Nutrient fluid (Bioreactor)](Nutrient-Fluid.md)
- [Growth conditions](Growth-Conditions.md)
- [Fabrication chain](Fabrication-Chain.md)
- [Seed research](Seed-Research.md)
- [Material recipe datapacks](Material-Recipe-Datapacks.md)
- [Kitchens and cooking](Kitchens-and-Cooking.md): Galley Stoves, fifteen meals, the Crew Feast and the Cookbook
- [Restaurant](Restaurant.md): sell meals to players and villagers
- [Automation (Auto Planter & Harvester)](Automation.md)
- [Automated crop towers](Crop-Towers.md)
- [Fertiliser](Fertiliser.md)
- [Side configuration](Side-Configuration.md)
- [Genetics](Genetics.md)
- [Breeding and mutations](Breeding.md)
- [Pollination](Pollination.md)
- [Biofuel and fragment blocks](Biofuel-and-Fragment-Blocks.md)
- [Seasonal and stellar cycles](Seasonal-Cycles.md)
- [Terraforming](Terraforming.md)
- [Compatibility](Compatibility.md)
- [Create compatibility](Create-Compatibility.md)
- [Colony buildings: Seed Nursery and Mess Hall (NeroColonies)](Colony-Seed-Nursery.md)
- [Recipe viewers (JEI & EMI)](Recipe-Viewers.md)
- [NeroLink module (companion clients)](Link-Module.md)
- [Art and visuals](Art-and-Visuals.md)
- [Configuration](Configuration.md)
- [Administration](Administration.md)
- [Performance](Performance.md)
- [Privacy and erasure](Privacy-and-Erasure.md)
- [FAQ](FAQ.md)

### Food & alien crops (secondary side-system)

Food and alien farming is a self-contained optional branch — not on the resource-progression critical
path. What it grows goes into the meals of a [kitchen](Kitchens-and-Cooking.md). See [Engineered foods](Engineered-Foods.md), [Food effects](Food-Effects.md),
[Alien crops](Alien-Crops.md), [Planet varieties](Planet-Varieties.md),
[Greenhouse construction](Greenhouse-Construction.md),
[Greenhouse troubleshooting](Greenhouse-Troubleshooting.md), and
[Oxygen and life support](Oxygen-and-Life-Support.md).

## See also

- [Build & contributor context](../AGENTS.md)

## Stage history

- [Stage 2 foundation and stable IDs](Stage-2-Foundation.md)
