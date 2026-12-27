package za.co.neroland.neroagriculture.kitchen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.resources.Identifier;

import org.junit.jupiter.api.Test;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.food.BuiltinFoods;

/** The dishes that ship: each file reads cleanly, names its own dish, and no two can be mistaken for each other. */
class MealFilesTest {
    private static final String CREW_FEAST = "crew_feast";

    @Test
    void everyDishHasAFileAndEveryFileADish() throws IOException {
        Set<String> expected = Stream.of(Meal.values()).map(Meal::id).collect(Collectors.toCollection(TreeSet::new));
        expected.add(CREW_FEAST);
        Map<String, MealDefinition> meals = meals();
        assertEquals(expected, meals.keySet());
        meals.forEach((name, meal) -> assertEquals(NeroAgricultureCommon.MOD_ID + ":" + name, meal.result().toString()));
    }

    @Test
    void aDishIsFoundFromItsOwnIngredientsAndFromNoOther() throws IOException {
        Map<String, MealDefinition> meals = meals();
        for (MealDefinition meal : meals.values()) {
            // One stack for each line, as a cook would lay them out; twice as much still makes the same dish.
            for (int times = 1; times <= 2; times++) {
                int batches = times;
                MealDefinition found = MealMatcher.discover(meals.values(), meal.ingredients(),
                        (line, stack) -> line.kind() == stack.kind() && line.id().equals(stack.id()),
                        stack -> stack.count() * batches);
                assertEquals(meal, found, meal.id().toString());
            }
            Set<Identifier> needs = ids(meal);
            for (MealDefinition other : meals.values()) {
                assertTrue(other == meal || !needs.containsAll(ids(other)), other.id() + " is part of " + meal.id());
            }
        }
    }

    @Test
    void ingredientsAreExactAndEverySpeciesExists() throws IOException {
        Set<Identifier> species = BuiltinFoods.definitions().stream().map(food -> food.id()).collect(Collectors.toSet());
        for (MealDefinition meal : meals().values()) {
            for (MealIngredient line : meal.ingredients()) {
                if (line.kind() == MealIngredient.Kind.SPECIES) {
                    assertTrue(species.contains(line.id()), meal.id() + " needs " + line.id());
                } else {
                    // No common tag for these foods exists on every loader and Minecraft version.
                    assertEquals(MealIngredient.Kind.ITEM, line.kind(), meal.id().toString());
                    assertEquals("minecraft", line.id().getNamespace(), meal.id().toString());
                }
            }
        }
    }

    @Test
    void everyDishHasANameAndAHint() throws IOException {
        JsonObject lang = read(resources().resolve("assets/neroagriculture/lang/en_us.json"));
        for (Map.Entry<String, MealDefinition> meal : meals().entrySet()) {
            String kind = meal.getKey().equals(CREW_FEAST) ? "block" : "item";
            assertTrue(lang.has(kind + ".neroagriculture." + meal.getKey()), meal.getKey());
            assertTrue(lang.has(meal.getValue().hintKey()), meal.getValue().hintKey());
        }
        for (Meal meal : Meal.values()) assertTrue(lang.has("item.neroagriculture." + meal.packedId()), meal.packedId());
    }

    @Test
    void theMealTagsHoldEveryFreshAndPackedMeal() throws IOException {
        Path tags = resources().resolve("data/neroagriculture/tags/item");
        Set<String> packed = Stream.of(Meal.values()).map(meal -> "neroagriculture:" + meal.packedId())
                .collect(Collectors.toCollection(TreeSet::new));
        Set<String> all = new TreeSet<>(packed);
        for (Meal meal : Meal.values()) all.add("neroagriculture:" + meal.id());
        assertEquals(packed, values(tags.resolve("packed_meals.json")));
        assertEquals(all, values(tags.resolve("meals.json")));
    }

    private static Set<String> values(Path tag) throws IOException {
        Set<String> values = new TreeSet<>();
        read(tag).getAsJsonArray("values").forEach(value -> values.add(value.getAsString()));
        return values;
    }

    private static Set<Identifier> ids(MealDefinition meal) {
        return meal.ingredients().stream().map(MealIngredient::id).collect(Collectors.toSet());
    }

    /** Every shipped dish by file name, read by the parser the game uses. */
    private static Map<String, MealDefinition> meals() throws IOException {
        List<Path> files;
        try (Stream<Path> list = Files.list(resources().resolve("data/neroagriculture/neroagriculture/meals"))) {
            files = list.toList();
        }
        Map<String, MealDefinition> meals = new TreeMap<>();
        for (Path file : files) {
            String name = file.getFileName().toString().replace(".json", "");
            MealDefinitionParser.Result result = MealDefinitionParser.parse(
                    Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, name), read(file));
            assertNotNull(result.definition(), result.error());
            meals.put(name, result.definition());
        }
        return meals;
    }

    private static JsonObject read(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    }

    private static Path resources() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            Path resources = dir.resolve("common/src/main/resources");
            if (Files.isDirectory(resources.resolve("data/neroagriculture"))) return resources;
        }
        throw new AssertionError("common/src/main/resources not found");
    }
}
