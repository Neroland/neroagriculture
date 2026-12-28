package za.co.neroland.neroagriculture.config;

import za.co.neroland.nerolandcore.config.ConfigManager;
import za.co.neroland.nerolandcore.config.ConfigSchema;
import za.co.neroland.nerolandcore.config.ConfigValue;

/** Server-authoritative Stage 2 tuning surface. Lists use comma-separated identifiers. */
public final class AgricultureConfig {
    public static final ConfigSchema SCHEMA = ConfigSchema.create("neroagriculture",
            "NeroAgriculture discovery, cultivation and automation settings");

    public static final ConfigValue<Integer> DISCOVERY_SCAN_CAP = SCHEMA.intRange("discovery.scan_cap", 512,
            16, 65_536, true, "Maximum enabled catalog entries exposed and considered for client sync");
    public static final ConfigValue<String> MATERIAL_BLACKLIST = SCHEMA.string("discovery.material_blacklist", "",
            true, "Comma-separated material ids disabled before exposure");
    public static final ConfigValue<String> MATERIAL_OVERRIDES = SCHEMA.string("discovery.material_overrides", "",
            true, "Semicolon entries: id|tier=orbite|gate=id|yield=min:max:ramp|conversion=n|enabled=true");
    public static final ConfigValue<String> DISCOVERY_DEFAULT_TIER = SCHEMA.string("discovery.default_tier", "orbite",
            true, "Tier assigned to auto-discovered materials no heuristic recognises "
            + "(territe|forgite|orbite|colonite|voidite); invalid values fall back to orbite");
    public static final ConfigValue<Integer> CONDENSATION_TICKS = integer("condensation.ticks", 200, 1, 72_000);
    public static final ConfigValue<Integer> MACHINE_ENERGY_CAPACITY = integer("machines.energy_capacity", 100_000, 1_000, 10_000_000);
    public static final ConfigValue<Integer> MACHINE_ENERGY_RATE = integer("machines.energy_rate", 80, 1, 32_000);
    public static final ConfigValue<Integer> MACHINE_FLUID_CAPACITY = integer("machines.fluid_capacity_mb", 8_000, 1_000, 1_000_000);
    public static final ConfigValue<Integer> GROW_BED_ENERGY_COST = integer("grow_beds.energy_per_growth", 40, 0, 100_000);
    public static final ConfigValue<Integer> GROW_BED_NUTRIENT_COST = integer("grow_beds.nutrient_per_growth_mb", 25, 0, 10_000);
    public static final ConfigValue<Double> GROWTH_MULTIPLIER = decimal("growth.multiplier", 1.0, 0.05, 100.0);
    public static final ConfigValue<Double> YIELD_MULTIPLIER = decimal("growth.yield_multiplier", 1.0, 0.0, 100.0);
    public static final ConfigValue<Integer> SEED_RETURN_PERCENT = integer("growth.seed_return_percent", 10, 0, 100);
    public static final ConfigValue<Integer> YIELD_TIER_CAP_BASE = integer("growth.tier_yield_cap_base", 3, 1, 64);
    public static final ConfigValue<Integer> YIELD_TIER_CAP_STEP = integer("growth.tier_yield_cap_step", 1, 0, 16);
    public static final ConfigValue<String> CONTROLLED_TIER = SCHEMA.string("growth.controlled_tier", "orbite",
            true, "Lowest tier that always requires a sealed greenhouse (territe|forgite|orbite|colonite|voidite)");
    public static final ConfigValue<Integer> GREENHOUSE_VOLUME_CAP = integer("greenhouse.volume_cap", 4_096, 27, 65_536);
    public static final ConfigValue<Integer> GREENHOUSE_REVALIDATE_TICKS = integer("greenhouse.revalidate_ticks", 100, 20, 12_000);
    public static final ConfigValue<Integer> GREENHOUSE_UPKEEP_TICKS = integer("greenhouse.upkeep_ticks", 20, 1, 1_200);
    public static final ConfigValue<Integer> GREENHOUSE_NF_PER_VOLUME = integer("greenhouse.nf_per_32_volume", 2, 0, 10_000);
    public static final ConfigValue<Integer> GREENHOUSE_NUTRIENT_PER_CROP = integer("greenhouse.nutrient_mb_per_crop", 1, 0, 10_000);
    public static final ConfigValue<Integer> GREENHOUSE_OXYGEN_CAP_PER_32 = integer("greenhouse.oxygen_cap_per_32_volume", 8, 0, 10_000);
    public static final ConfigValue<Integer> GREENHOUSE_OXYGEN_NF_FACTOR = integer("greenhouse.oxygen_nf_per_unit", 4, 0, 10_000);
    public static final ConfigValue<Integer> BIOREACTOR_BIOMASS_PER_CYCLE = integer("bioreactor.biomass_per_cycle", 2, 1, 64);
    public static final ConfigValue<Integer> BIOREACTOR_NUTRIENT_MB_PER_CYCLE = integer("bioreactor.nutrient_mb_per_cycle", 400, 1, 10_000);
    public static final ConfigValue<Integer> BIOREACTOR_WASTE_PERCENT = integer("bioreactor.waste_byproduct_percent", 25, 0, 100);
    public static final ConfigValue<Integer> BIOREACTOR_TICKS = integer("bioreactor.process_ticks", 100, 1, 72_000);
    public static final ConfigValue<Integer> BIOFUEL_BIOMASS_PER_CYCLE = integer("biofuel.biomass_per_cycle", 3, 1, 64);
    public static final ConfigValue<Integer> BIOFUEL_MB_PER_CYCLE = integer("biofuel.biofuel_mb_per_cycle", 250, 1, 10_000);
    public static final ConfigValue<Integer> BIOFUEL_WASTE_PERCENT = integer("biofuel.waste_byproduct_percent", 20, 0, 100);
    public static final ConfigValue<Integer> BIOFUEL_TICKS = integer("biofuel.process_ticks", 120, 1, 72_000);
    public static final ConfigValue<Integer> BIOFUEL_ENERGY_PER_MB = integer("biofuel.energy_nf_per_mb", 3, 0, 100_000);
    public static final ConfigValue<Integer> BIOFUEL_PRIMARY_CEILING_NF_PER_MB = integer("biofuel.primary_generation_ceiling_nf_per_mb", 8, 1, 1_000_000);
    public static final ConfigValue<Integer> TOWER_MIN_HEIGHT = integer("crop_tower.min_height", 3, 1, 64);
    public static final ConfigValue<Integer> TOWER_MAX_HEIGHT = integer("crop_tower.max_height", 12, 1, 256);
    public static final ConfigValue<Integer> TOWER_SLOTS_PER_LAYER = integer("crop_tower.slots_per_layer", 4, 1, 64);
    public static final ConfigValue<Integer> TOWER_SLOTS_PER_PASS = integer("crop_tower.slots_per_pass", 6, 1, 4_096);
    public static final ConfigValue<Integer> TOWER_REVALIDATE_TICKS = integer("crop_tower.revalidate_ticks", 100, 20, 12_000);
    public static final ConfigValue<Integer> TOWER_HOSTILE_NF_MULTIPLIER = SCHEMA.intRange(
            "crop_tower.hostile_environment_nf_multiplier", 4, 1, 64, true,
            "NF cost multiplier a tower layer pays when its environment would fail the crop's climate "
            + "check (towers keep growing in hostile environments, at this surcharge)");
    public static final ConfigValue<Integer> TOWER_OUTPUT_THRESHOLD = SCHEMA.intRange(
            "crop_tower.output_event_threshold", 512, 0, 1_000_000_000, true,
            "items crop towers in one dimension may harvest in the last in-game hour (1,000 game ticks) before "
            + "the neroagriculture:tower_output threshold event fires (rising when reached, falling when back "
            + "below); 0 disables the event");
    public static final ConfigValue<Boolean> FUSION_ENABLED = SCHEMA.bool("fusion.enabled", true, true,
            "Enable fragment-fusion (alloy) recipes that combine two resources into an alloy seed");
    public static final ConfigValue<String> FUSION_MAX_TIER = SCHEMA.string("fusion.max_tier", "voidite", true,
            "Highest tier an alloy seed may be fused at (territe|forgite|orbite|colonite|voidite); "
            + "alloys whose resource sits above this tier cannot be fused");
    public static final ConfigValue<Boolean> REQUIRE_RESEARCH = SCHEMA.bool("progression.require_research", true,
            true, "Require materials to be researched at the Seed Research Bench before synthesis/conversion "
            + "(on by default; hard tier gates remain off)");
    public static final ConfigValue<String> SIBLING_OVERLAYS = SCHEMA.string("progression.sibling_overlays", "off",
            true, "Whether higher tiers ALSO require a sibling mod's Core arc gate: off (default — no "
            + "hard gates), auto (only when the opener mod is loaded), or on (always)");
    public static final ConfigValue<Boolean> NEROSPACE_VISITS = SCHEMA.bool("compat.nerospace_visits", true,
            true, "Grant material_discovered for planet-bound materials from Nerospace planet visits — "
            + "live dimension entry plus, with Nerospace 1.0.3+, historical visit backfill on join; "
            + "off leaves planet-bound research locked to visits that are never recorded");
    public static final ConfigValue<Boolean> NEROSPACE_SUITS = SCHEMA.bool("compat.nerospace_suits", true, true,
            "Dishes that ease breathing also refill a sealed Nerospace suit a little");
    public static final ConfigValue<Boolean> NEROSPACE_ENVIRONMENT = SCHEMA.bool("compat.nerospace_environment",
            true, true, "Let Nerospace answer the open-air growing environment on its own planets, and "
            + "publish greenhouse oxygen back into its atmosphere model; off (or with Nerospace absent) "
            + "falls back to this mod's own dimension environment table and local life support");
    public static final ConfigValue<Boolean> LINK_MODULE_ENABLED = SCHEMA.bool("link.module_enabled", true,
            true, "Expose NeroAgriculture data to companion clients through Neroland Core's NeroLink "
            + "registry (own farms only — see wiki/Link-Module.md); off registers nothing at all, and "
            + "no snapshot, action or event leaves the mod");
    public static final ConfigValue<Boolean> CYCLES_ENABLED = SCHEMA.bool("cycles.enabled", true, true,
            "Enable seasonal/stellar-cycle growth and yield modifiers");
    public static final ConfigValue<Boolean> TERRAFORM_ENABLED = SCHEMA.bool("terraforming.enabled", true, true,
            "Allow terraforming projects to make a region habitable in Agriculture's environment model");
    public static final ConfigValue<Integer> TERRAFORM_RADIUS = integer("terraforming.region_radius", 8, 1, 64);
    public static final ConfigValue<Integer> TERRAFORM_TOTAL_PROGRESS = integer("terraforming.total_progress", 6_000, 20, 1_000_000);
    public static final ConfigValue<Integer> TERRAFORM_PROGRESS_PER_TICK = integer("terraforming.progress_per_tick", 2, 1, 10_000);
    public static final ConfigValue<Integer> TERRAFORM_ENERGY_PER_TICK = integer("terraforming.energy_per_tick", 20, 0, 100_000);
    public static final ConfigValue<Integer> TERRAFORM_NUTRIENT_PER_TICK = integer("terraforming.nutrient_mb_per_tick", 2, 0, 10_000);
    public static final ConfigValue<Integer> AUTOMATION_INTERVAL = integer("automation.interval_ticks", 20, 1, 1_200);
    public static final ConfigValue<Integer> AUTOMATION_RANGE = integer("automation.range", 8, 1, 64);
    public static final ConfigValue<Integer> AUTOMATION_PER_PASS = integer("automation.columns_per_pass", 4, 1, 81);
    public static final ConfigValue<Integer> AUTOMATION_ENERGY_PER_OP = integer("automation.energy_per_op", 60, 0, 100_000);
    public static final ConfigValue<Boolean> AUTOMATION_TRACK_OWNER = SCHEMA.bool("automation.track_owner", true,
            true, "Record the placing player's UUID (only) on automation machines for claim checks; opt-out");
    public static final ConfigValue<Integer> ERASURE_RETENTION_DAYS = SCHEMA.intRange(
            "privacy.erasure_retention_days", 90, 1, 3650, true,
            "Days an erasure request's UUID tombstone is kept so owners saved in unloaded chunks are "
            + "still purged when those chunks load; pruned automatically afterwards");
    public static final ConfigValue<Integer> FERTILISER_MAX_DOSE = integer("fertiliser.max_dose", 8, 1, 64);
    public static final ConfigValue<Integer> FERTILISER_DURATION_TICKS = integer("fertiliser.duration_ticks", 6_000, 20, 720_000);
    public static final ConfigValue<Integer> FERTILISER_ENERGY_PER_APPLY = integer("fertiliser.energy_per_apply", 40, 0, 100_000);
    public static final ConfigValue<Integer> GENETICS_HARDINESS_RELAX = integer("genetics.hardiness_hostile_relax", 3, 1, 5);
    public static final ConfigValue<Integer> POLLINATION_CHANCE_PERCENT = integer("genetics.pollination_chance_percent", 6, 0, 100);
    public static final ConfigValue<Integer> POLLINATION_MUTATION_PERCENT = integer("genetics.mutation_chance_percent", 20, 0, 100);
    public static final ConfigValue<Integer> POLLINATION_COOLDOWN_TICKS = integer("genetics.pollination_cooldown_ticks", 200, 20, 72_000);
    public static final ConfigValue<Integer> POLLINATION_BEACON_RANGE = integer("genetics.beacon_range", 4, 1, 16);
    public static final ConfigValue<Integer> KITCHEN_ENERGY_PER_TICK = integer("kitchen.energy_per_tick", 12, 0, 100_000);
    public static final ConfigValue<Integer> RESTAURANT_MAX_PRICE = integer("restaurant.max_price", 10_000, 0, 30_000);
    public static final ConfigValue<Boolean> RESTAURANT_VILLAGER_GUESTS = SCHEMA.bool("restaurant.villager_guests", true,
            true, "Villagers near a stocked Serving Counter buy one meal a day each");
    public static final ConfigValue<Integer> RESTAURANT_GUESTS_PER_DAY = integer("restaurant.guests_per_day", 24, 0, 1_000);
    public static final ConfigValue<String> DIMENSION_ALLOWLIST = text("dimensions.allowlist", "");
    public static final ConfigValue<String> DIMENSION_DENYLIST = text("dimensions.denylist", "");

    // --- telemetry (anonymous crash reporting; CLIENT-LOCAL opt-out, not server-synced) -----
    public static final ConfigValue<Boolean> TELEMETRY_ENABLED = SCHEMA.bool("telemetryEnabled", true, false,
            "anonymous error reporting to the developers (stack trace + mod/MC/loader/OS/Java versions only — "
            + "never names, UUIDs, IPs, or world data; POPIA/GDPR-compliant). On by default; set false to opt out "
            + "(takes effect on restart). See PRIVACY.md");

    private AgricultureConfig() { }

    public static boolean telemetryEnabled() {
        return TELEMETRY_ENABLED.get();
    }

    private static ConfigValue<Integer> integer(String key, int value, int min, int max) {
        return SCHEMA.intRange(key, value, min, max, true, key);
    }

    private static ConfigValue<Double> decimal(String key, double value, double min, double max) {
        return SCHEMA.doubleRange(key, value, min, max, true, key);
    }

    private static ConfigValue<String> text(String key, String value) {
        return SCHEMA.string(key, value, true, key);
    }

    public static void init() {
        ConfigManager.register(SCHEMA);
    }
}
