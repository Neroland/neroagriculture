package za.co.neroland.neroagriculture.kitchen;

import net.minecraft.resources.Identifier;

/** One line of a cooking recipe: some of one item, of one item tag, or of one engineered or alien species. */
public record MealIngredient(Kind kind, Identifier id, int count) {
    public static final int MAX_COUNT = 16;
    /** The longest id a dish or an ingredient may have, because both are sent to players. */
    public static final int MAX_ID_LENGTH = 128;

    /** The order is the order in which ingredients are matched: the most exact kind first. */
    public enum Kind { SPECIES, ITEM, TAG }

    public MealIngredient {
        if (kind == null || id == null) throw new IllegalArgumentException("ingredient needs an id");
        checkLength(id);
        if (count < 1 || count > MAX_COUNT) {
            throw new IllegalArgumentException("ingredient count must be 1 to " + MAX_COUNT);
        }
    }

    static void checkLength(Identifier id) {
        if (id.toString().length() > MAX_ID_LENGTH) {
            throw new IllegalArgumentException("an id may have at most " + MAX_ID_LENGTH + " characters");
        }
    }
}
