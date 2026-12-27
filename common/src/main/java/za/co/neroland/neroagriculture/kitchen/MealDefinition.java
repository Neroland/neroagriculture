package za.co.neroland.neroagriculture.kitchen;

import java.util.List;

import net.minecraft.resources.Identifier;

/** One dish the Galley Stove can cook: what goes in, what comes out and how long it takes. */
public record MealDefinition(Identifier id, Identifier result, int serves, int ticks, List<MealIngredient> ingredients,
        String hintKey) {
    public static final int MAX_INGREDIENTS = 6;
    public static final int MAX_SERVES = 16;
    public static final int MIN_TICKS = 20;
    public static final int MAX_TICKS = 12_000;
    public static final int MAX_KEY_LENGTH = 128;

    public MealDefinition {
        ingredients = List.copyOf(ingredients);
        if (id == null || result == null) throw new IllegalArgumentException("missing result");
        MealIngredient.checkLength(id);
        MealIngredient.checkLength(result);
        if (ingredients.isEmpty() || ingredients.size() > MAX_INGREDIENTS) {
            throw new IllegalArgumentException("a dish needs 1 to " + MAX_INGREDIENTS + " ingredients");
        }
        if (serves < 1 || serves > MAX_SERVES) throw new IllegalArgumentException("serves must be 1 to " + MAX_SERVES);
        if (ticks < MIN_TICKS || ticks > MAX_TICKS) {
            throw new IllegalArgumentException("time must be " + MIN_TICKS + " to " + MAX_TICKS + " ticks");
        }
        if (hintKey == null || hintKey.isBlank() || hintKey.length() > MAX_KEY_LENGTH) {
            throw new IllegalArgumentException("hint must be a translation key of up to " + MAX_KEY_LENGTH + " characters");
        }
        if (ingredients.stream().map(line -> line.kind() + "/" + line.id()).distinct().count() != ingredients.size()) {
            throw new IllegalArgumentException("the same ingredient is listed twice");
        }
    }

    /** The translation key a dish uses for its hint when its file names none. */
    public static String defaultHint(Identifier id) {
        return "meal." + id.getNamespace() + "." + id.getPath().replace('/', '.') + ".hint";
    }
}
