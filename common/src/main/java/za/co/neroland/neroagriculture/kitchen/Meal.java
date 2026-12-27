package za.co.neroland.neroagriculture.kitchen;

import java.util.List;
import java.util.Locale;

import net.minecraft.resources.Identifier;

/**
 * The dishes NeroAgriculture brings, with what eating one does. How a dish is cooked is data
 * ({@code data/neroagriculture/neroagriculture/meals}), so a pack can change the recipe or add a dish of its own.
 */
public enum Meal {
    FIELD_STEW(8, 0.8F, effect("neroagriculture:well_fed", 180, 0)),
    HARVEST_PIE(10, 0.8F, effect("neroagriculture:well_fed", 240, 0)),
    MUSHROOM_RISOTTO(9, 0.9F, effect("neroagriculture:well_fed", 240, 0)),
    SUNFRUIT_SALAD(7, 0.8F, effect("minecraft:night_vision", 480, 0)),
    EMBERROOT_CURRY(9, 0.8F, effect("minecraft:fire_resistance", 360, 0)),
    MAGMAGOURD_SOUP(8, 0.8F, effect("minecraft:haste", 300, 1)),
    FROSTBERRY_SORBET(6, 0.6F, effect("neroagriculture:freeze_immunity", 480, 0), effect("minecraft:speed", 120, 0)),
    GLOWCAP_NOODLES(9, 0.8F, effect("minecraft:night_vision", 480, 0), effect("minecraft:haste", 180, 0)),
    DRIFTMELON_FLOAT(6, 0.6F, effect("neroagriculture:low_gravity_adaptation", 360, 0),
            effect("minecraft:jump_boost", 120, 0)),
    LUNGMOSS_BROTH(7, 0.8F, effect("neroagriculture:oxygen_efficiency", 360, 0),
            effect("minecraft:water_breathing", 360, 0)),
    OXYVINE_WRAP(8, 0.8F, effect("neroagriculture:oxygen_efficiency", 600, 0)),
    ALGAE_CRACKERS(5, 0.6F),
    SPOREPOD_SKEWERS(9, 0.9F, effect("minecraft:strength", 180, 0)),
    GLOOMVINE_GUMBO(10, 0.9F, effect("minecraft:resistance", 180, 0)),
    VOID_CHORUS_TART(7, 0.8F, effect("minecraft:slow_falling", 240, 0), effect("minecraft:regeneration", 20, 0));

    /** One effect of a meal; the strength starts at 0 as in the game. */
    public record Effect(Identifier id, int seconds, int amplifier) { }

    private final int nutrition;
    private final float saturation;
    private final List<Effect> effects;

    Meal(int nutrition, float saturation, Effect... effects) {
        this.nutrition = nutrition;
        this.saturation = saturation;
        this.effects = List.of(effects);
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public String packedId() { return "packed_" + id(); }
    public int nutrition() { return nutrition; }
    public float saturation() { return saturation; }
    public List<Effect> effects() { return effects; }

    private static Effect effect(String id, int seconds, int amplifier) {
        return new Effect(Identifier.parse(id), seconds, amplifier);
    }
}
