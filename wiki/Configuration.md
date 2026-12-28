# Configuration

All server-authoritative tuning lives in NeroAgriculture's config (registered through Core's config system).
Values are grouped by system; the most useful keys are listed below. Lists use comma-separated identifiers.

## Discovery and catalog

- `discovery.scan_cap` — maximum enabled catalog entries exposed/synced.
- `discovery.material_blacklist` — material ids disabled before exposure.
- `discovery.material_overrides` — per-material tier/gate/yield/conversion/enabled overrides.
- `discovery.default_tier` — tier for auto-discovered materials no heuristic recognises (default `orbite`;
  invalid values fall back to `orbite`).

## Growth, beds and yield

- `growth.multiplier`, `growth.yield_multiplier` — global growth speed and yield scaling.
- `growth.tier_yield_cap_base`, `growth.tier_yield_cap_step` — the hard per-tier yield ceiling.
- `growth.controlled_tier` — lowest tier that always needs a sealed greenhouse.
- `grow_beds.energy_per_growth`, `grow_beds.nutrient_per_growth_mb` — powered-bed running costs.

## Progression

- `progression.require_research` — require Seed Research Bench research before synthesis/conversion
  (**on by default**; hard tier gates remain off).
- `progression.sibling_overlays` — cross-mod arc-gate overlays: `off` (default), `auto`, or `on`
  (see [Sibling Overlays](Sibling-Overlays.md)).

## Automation, fertiliser and privacy

- `automation.interval_ticks`, `automation.columns_per_pass`, `automation.energy_per_op` — Auto Planter/Harvester pacing.
- `automation.track_owner` — record placer UUIDs for claim checks and owner-bound progression (opt-out;
  while disabled, nobody's research can be checked, so the Seed Synthesizer and seed fusion run without it, and
  only gated materials stay closed; see [Privacy](Privacy-and-Erasure.md)).
- `growth.seed_return_percent` — chance for a bonus seed on a resource crop's first manual or grow-bed
  harvest; later harvests cannot roll again, even after replanting.
- `privacy.erasure_retention_days` — how long erasure tombstones are kept so owners saved in unloaded
  chunks are still purged when those chunks load (default 90 days). The window applies to the tombstone
  file's crash-recovery backup too.
- `link.module_enabled` — expose your own farm to companion clients through Neroland Core's NeroLink
  registry (default on; see [Link module](Link-Module.md)). `false` registers nothing at all.
- `compat.nerospace_visits` — grant `material_discovered` for planet-bound materials when a player
  enters the planet's dimension, and backfill earlier Nerospace visits once per join (see
  [Nerospace integration](Nerospace-Integration.md)).
- `compat.nerospace_environment` — let Nerospace answer the open-air growing environment on its own
  planets, and publish greenhouse oxygen back into its atmosphere (default on; see
  [Nerospace integration](Nerospace-Integration.md)). `false`, or Nerospace absent, uses this mod's own
  dimension environment table and local life support everywhere.
- `compat.nerospace_suits`: dishes that ease breathing also refill a sealed Nerospace suit a little (default on; see
  [Nerospace integration](Nerospace-Integration.md#oxygen-from-a-meal)).
- `fertiliser.max_dose`, `fertiliser.duration_ticks` — fertiliser cap and lifetime.
- `telemetryEnabled` — anonymous crash reporting, **on by default** and **opt-out**. Client-local (never
  synced from the server); set `telemetryEnabled = false` in `config/neroagriculture.properties` to switch
  it off (takes effect on restart). See [Privacy](Privacy-and-Erasure.md).

## Greenhouse, oxygen and bioreactor

- `greenhouse.volume_cap`, `greenhouse.revalidate_ticks`, `greenhouse.upkeep_ticks`.
- `greenhouse.nf_per_32_volume`, `greenhouse.nutrient_mb_per_crop`, `greenhouse.oxygen_cap_per_32_volume`.
- `bioreactor.*` — biomass → nutrient rates and loss.

## Kitchens and restaurants

- `kitchen.energy_per_tick`: Nero Flux a Galley Stove uses each tick while it cooks (default 12, 0 to 100000).
- `restaurant.max_price`: the highest price an owner can set on a Serving Counter, in credits (default 10000, 0 to
  30000). A counter that already asks more keeps its price until its owner changes it.
- `restaurant.villager_guests`: villagers near a stocked Serving Counter buy one meal a day each (default on).
- `restaurant.guests_per_day`: how many villager guests one Serving Counter serves in a day (default 24, 0 to 1000).

See [Kitchens and cooking](Kitchens-and-Cooking.md) and [Restaurant](Restaurant.md).

## Genetics, cycles, biofuel, towers, terraforming

- `genetics.hardiness_hostile_relax`, `genetics.pollination_chance_percent`, `genetics.mutation_chance_percent`,
  `genetics.beacon_range`.
- `cycles.enabled` — seasonal/stellar modifiers on/off.
- `biofuel.energy_nf_per_mb`, `biofuel.primary_generation_ceiling_nf_per_mb`.
- `crop_tower.min_height`, `crop_tower.max_height`, `crop_tower.slots_per_layer`, `crop_tower.slots_per_pass`.
- `crop_tower.hostile_environment_nf_multiplier` — NF surcharge for tower layers whose environment would
  fail the crop's climate check (default 4; towers keep growing, they just pay more).
- `crop_tower.output_event_threshold` — items the crop towers of one dimension may harvest in the last
  in-game hour before the `neroagriculture:tower_output` threshold event fires (default 512; 0 disables).
- `terraforming.enabled`, `terraforming.region_radius`, `terraforming.total_progress`,
  `terraforming.progress_per_tick`.

See also: [Administration](Administration.md), [Material Recipe Datapacks](Material-Recipe-Datapacks.md).
