package za.co.neroland.neroagriculture.kitchen;

import java.util.List;

import net.minecraft.resources.Identifier;

import org.jetbrains.annotations.Nullable;

/** The dishes of the server this client is on, in the server's order. */
public final class ClientMealCatalog {
    private static volatile List<MealDefinition> meals = List.of();

    private ClientMealCatalog() { }

    public static void accept(MealCatalogSyncPayload payload) { meals = payload.meals(); }
    public static void clear() { meals = List.of(); }
    public static List<MealDefinition> meals() { return meals; }

    public static @Nullable MealDefinition byId(Identifier id) {
        for (MealDefinition meal : meals) {
            if (meal.id().equals(id)) return meal;
        }
        return null;
    }
}
