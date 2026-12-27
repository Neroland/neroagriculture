package za.co.neroland.neroagriculture.kitchen;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.resources.Identifier;

import org.jetbrains.annotations.Nullable;

/** Strict reader for {@code data/<namespace>/neroagriculture/meals/<name>.json}; an error names the field. */
public final class MealDefinitionParser {
    public record Result(@Nullable MealDefinition definition, @Nullable String error) {
        public boolean valid() { return definition != null; }
    }

    private MealDefinitionParser() { }

    public static Result parse(Identifier id, JsonObject json) {
        try {
            Identifier result = identifier(json, "result");
            int serves = integer(json, "serves", 1);
            int ticks = integer(json, "time", 200);
            String hint = json.has("hint") ? json.get("hint").getAsString() : MealDefinition.defaultHint(id);
            if (!json.has("ingredients") || !json.get("ingredients").isJsonArray()) {
                throw new IllegalArgumentException("ingredients must be a list");
            }
            List<MealIngredient> ingredients = new ArrayList<>();
            for (JsonElement line : json.getAsJsonArray("ingredients")) ingredients.add(ingredient(line));
            return new Result(new MealDefinition(id, result, serves, ticks, ingredients, hint), null);
        } catch (RuntimeException e) {
            return new Result(null, id + ": " + e.getMessage());
        }
    }

    private static MealIngredient ingredient(JsonElement element) {
        if (!element.isJsonObject()) throw new IllegalArgumentException("an ingredient must be an object");
        JsonObject line = element.getAsJsonObject();
        MealIngredient.Kind kind = null;
        String field = null;
        for (MealIngredient.Kind candidate : MealIngredient.Kind.values()) {
            String name = candidate.name().toLowerCase(java.util.Locale.ROOT);
            if (!line.has(name)) continue;
            if (kind != null) throw new IllegalArgumentException("an ingredient names only one of species, item and tag");
            kind = candidate;
            field = name;
        }
        if (kind == null) throw new IllegalArgumentException("an ingredient needs a species, an item or a tag");
        return new MealIngredient(kind, identifier(line, field), integer(line, "count", 1));
    }

    private static Identifier identifier(JsonObject json, String field) {
        if (!json.has(field) || !json.get(field).isJsonPrimitive()) throw new IllegalArgumentException("missing " + field);
        String raw = json.get(field).getAsString();
        try {
            return Identifier.parse(raw);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(field + " is not a valid identifier: '" + raw + "'");
        }
    }

    private static int integer(JsonObject json, String field, int fallback) {
        return json.has(field) ? json.get(field).getAsInt() : fallback;
    }
}
