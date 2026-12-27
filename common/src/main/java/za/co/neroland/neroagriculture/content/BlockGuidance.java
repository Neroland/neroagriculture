package za.co.neroland.neroagriculture.content;

import java.util.Map;

public final class BlockGuidance {
    private static final Map<String, String> GUIDES = Map.ofEntries(
            Map.entry("field_generator", "field_generator"),
            Map.entry("fragment_extractor", "fragment_extractor"),
            Map.entry("seed_research_bench", "seed_research_bench"),
            Map.entry("seed_synthesizer", "seed_synthesizer"),
            Map.entry("territe_grow_bed", "territe_grow_bed"),
            Map.entry("forgite_grow_bed", "powered_grow_bed"),
            Map.entry("orbite_grow_bed", "powered_grow_bed"),
            Map.entry("colonite_grow_bed", "powered_grow_bed"),
            Map.entry("voidite_grow_bed", "powered_grow_bed"),
            Map.entry("oxygen_plant", "bioreactor"),
            Map.entry("galley_stove", "galley_stove"),
            Map.entry("pantry", "pantry"),
            Map.entry("prep_counter", "prep_counter"),
            Map.entry("serving_counter", "serving_counter"),
            Map.entry("crew_feast", "crew_feast"));

    private BlockGuidance() { }

    /** Guides that carry a second tooltip line under {@code <key>.more}. */
    public static boolean hasMore(String guideKey) {
        return guideKey != null && (guideKey.endsWith(".seed_synthesizer") || guideKey.endsWith(".powered_grow_bed")
                || guideKey.endsWith(".bioreactor"));
    }

    public static String guideKey(String name) {
        String guide = GUIDES.get(name);
        return guide == null ? null : "tooltip.neroagriculture.guide." + guide;
    }
}
