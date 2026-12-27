# Compatibility

NeroAgriculture's engineered food and alien produce contribute to the common `c:foods` item tag.
NeroColonies includes that tag in its food supply, so either produce can supply a colony when both mods
are installed. The colony counts each item as one ration; player-specific food effects do not apply to
colony stock. The tag also works without NeroColonies and does not replace other mods' entries.
A colony can also build a [Seed Nursery](Colony-Seed-Nursery.md), whose Farmers grow Prospora in their fields, and a
[Mess Hall](Colony-Seed-Nursery.md#mess-hall), which lifts its morale and cooks Field Stew. Cooked meals are in `c:foods` too.

NeroCreatures' Stalker Hide and Stalker Sinew have optional Colonite definitions. Their seeds require
the corresponding physical drop and research, and convert 20 fragments per item. They are omitted
when the items are absent. Technical drops, boss rewards and processed components are not included in
these curated definitions.

NeroAgriculture hard-depends on **Neroland Core alone**. Every other integration is optional and dormant
until the other mod is present — the mod runs fully standalone with nothing registered. External mods
interoperate only through Core capabilities, `c:` common tags, and the provider seams in
`CompatContracts` — no third-party classes appear anywhere in `common/` except the compile-only
recipe-viewer plugins under `compat/jei` and `compat/emi`, which load only when that viewer is installed.

## Integration routes

| Mod | Route | Status |
| --- | --- | --- |
| Neroland Core | Hard dependency (registration, machines, NF energy, upgrades, side config, gates, fluids) | Live |
| Nerospace | `EnvironmentApi` (planet atmosphere) + `OxygenApi` (greenhouse oxygen), via its public API as an optional compile-only dependency; planet visits via dimension identity plus a join-time backfill from its `NerospaceVisits` API | Live — see [Nerospace integration](Nerospace-Integration.md) |
| Nerospace | `CycleApi` (space weather), terraforming overlay hand-off | Not wired — Nerospace exposes no public cycle query, and its overlay API needs a server-installed claim policy and an acting player |
| Nerotech / NeroPower | `AgricultureApi.BIOFUEL` consumer seam + `c:` biofuel fluid/item tags | Contract-ready; live when a consumer registers |
| Energized Power | Core Forge-Energy bridge + `c:` material/biofuel tags | Live (targets 26.1+/26.2) |
| Create | Generic item/fluid I/O via Core side config + `c:` tags (no Create classes); the Greenhouse and Terraforming Controllers are tagged `create:non_movable` (see [Create compatibility](Create-Compatibility.md)) | Data loads with Create on 1.20.1 and 1.21.1; dormant on 26.1+ until Create ports |
| Nerospace | Space suit air through its public suit API: Oxygen Efficiency refills a sealed suit a little (`compat.nerospace_suits`) | Live, see [Nerospace integration](Nerospace-Integration.md#oxygen-from-a-meal) |
| Any credits provider (NeroEconomy) | [Serving Counter](Restaurant.md) sales through Core's currency API; without a provider meals are free for players | Live |
| Any mod with food or settlers | Item tag `neroagriculture:meals` (what guests eat) and entity type tag `neroagriculture:diners` (who the guests are); NeroColonies' Nerans are in it | Live (data) |
| AE2 | Component-backed seed/fragment variants via generic item handlers | Dormant until AE2 ports to 26.1+ |
| Mekanism | Ore discovery via `c:ores/*`, material/biofuel tags | Dormant until Mekanism ports to 26.1+ |
| Ad Astra | Dimension environment via `DimensionEnvironments` datapack + `EnvironmentApi` | Dormant until Ad Astra ports to 26.1+ |
| NeroLogistics | Moves component-backed items via generic `WorldlyContainer`/side config | Contract-ready |
| NeroColonies | `AgricultureApi.DietProvider` (varied-diet metadata) | Contract-ready |
| NeroEconomy | Item tags `#neroagriculture:fragments`, `#neroagriculture:fertilisers`, `#neroagriculture:biofuels` (plus the `c:` tags) for tag-keyed commodity data; no code link. `AgricultureApi.PremiumGoodsProvider` is deprecated | Data-only |
| Any Core listener (NeroQuests `custom_event`, NeroEvents) | Core `ThresholdEvents` channels `neroagriculture:tower_output` (see [Crop Towers](Crop-Towers.md#output-threshold-event)) and `neroagriculture:terraform_stage` (see [Terraforming](Terraforming.md#stage-threshold-event)); record gates `neroagriculture:first_research`, `first_harvest`, `greenhouse_keeper`, `tower_grower`, `terraform_complete`, `first_meal_served`, `head_chef`, `first_guest` | Live |
| NeroQuests | Bundled quest pack, chapter `neroagriculture:field_ledger` (data only, dormant without NeroQuests); see [NeroQuests integration](NeroQuests-Integration.md). `AgricultureApi.ObjectiveProvider` and the terraforming/pollination events remain available | Live (data) |
| NeroCreatures | `AgricultureApi.DroneAssistanceProvider` | Contract-ready |
| NeroEvents | `CycleApi.Provider`, terraforming events | Contract-ready |
| JEI / EMI | Native recipe-viewer plugins for the six fabrication types; see [Recipe viewers](Recipe-Viewers.md) | Live (EMI via the community 26.x port) |

## For integrators

`za.co.neroland.neroagriculture.compat.CompatContracts` is the single entry point: it exposes
`register*`/`remove*` helpers for every seam plus `hasBiofuelConsumer()`, `externalCycle(...)` and
`environmentOrDefault(...)`. Registering is safe at any time; with nothing registered the mod uses its local
defaults (habitable environment, identity cycle, no external power/oxygen consumers).

## Honest limitations

Live, in-game verification of the external mods above (Create, AE2, Mekanism, Ad Astra) cannot be performed
until those mods publish MC 26.1+ builds — until then their routes are exercised only by the mod's own
contract tests and the generic Core/tag mechanisms, and are accurately labelled **dormant** rather than
claimed as working. Live cross-mod runtime for the Nero siblings is consolidated into the Stage 18 matrix.

See also: [Material Catalog and Crop Storage](Material-Catalog-and-Crop-Storage.md), [Biofuel and Fragment
Blocks](Biofuel-and-Fragment-Blocks.md).
