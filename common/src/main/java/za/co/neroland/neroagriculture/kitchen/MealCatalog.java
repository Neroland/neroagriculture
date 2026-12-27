package za.co.neroland.neroagriculture.kitchen;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;

/**
 * Every dish of the running server, read from {@code data/<namespace>/neroagriculture/meals}. The last pack wins, a
 * broken file is skipped with a line in the log, and the order (by id) is the same on the server and its clients,
 * because the stove's screen names a dish by its place in it.
 */
public final class MealCatalog {
    /** A menu button is one byte, so a stove can offer no more dishes than this. */
    public static final int MAX_MEALS = 250;
    private static final String DIRECTORY = "neroagriculture/meals";
    private static final String SUFFIX = ".json";

    @Nullable private static MinecraftServer loadedFor;
    private static Map<Identifier, MealDefinition> current = Map.of();

    private MealCatalog() { }

    public static synchronized Map<Identifier, MealDefinition> forServer(@Nullable MinecraftServer server) {
        if (server != null && loadedFor != server) reload(server);
        return current;
    }

    /** The dishes as they were last read. */
    public static synchronized Map<Identifier, MealDefinition> current() { return current; }

    public static synchronized Map<Identifier, MealDefinition> reload(MinecraftServer server) {
        List<String> errors = new ArrayList<>();
        current = load(server.getResourceManager(), errors);
        loadedFor = server;
        for (String error : errors) NeroAgricultureCommon.LOGGER.warn("[NeroAgriculture] Meal: {}", error);
        NeroAgricultureCommon.LOGGER.info("[NeroAgriculture] Kitchen knows {} dishes.", current.size());
        return current;
    }

    public static synchronized void clear() {
        loadedFor = null;
        current = Map.of();
    }

    /** Puts the dishes in the order both sides agree on. */
    static Map<Identifier, MealDefinition> ordered(Iterable<MealDefinition> meals, List<String> errors) {
        List<MealDefinition> sorted = new ArrayList<>();
        meals.forEach(sorted::add);
        sorted.sort(Comparator.comparing(meal -> meal.id().toString()));
        if (sorted.size() > MAX_MEALS) {
            errors.add("only the first " + MAX_MEALS + " of " + sorted.size() + " dishes are used");
        }
        Map<Identifier, MealDefinition> result = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(MAX_MEALS, sorted.size()); i++) result.put(sorted.get(i).id(), sorted.get(i));
        return Collections.unmodifiableMap(result);
    }

    private static Map<Identifier, MealDefinition> load(ResourceManager resources, List<String> errors) {
        List<MealDefinition> meals = new ArrayList<>();
        try {
            for (Map.Entry<Identifier, Resource> file
                    : resources.listResources(DIRECTORY, id -> id.getPath().endsWith(SUFFIX)).entrySet()) {
                String path = file.getKey().getPath();
                Identifier id = Identifier.fromNamespaceAndPath(file.getKey().getNamespace(),
                        path.substring(DIRECTORY.length() + 1, path.length() - SUFFIX.length()));
                read(id, file.getValue(), meals, errors);
            }
        } catch (RuntimeException e) {
            errors.add("could not look for dishes: " + e.getMessage());
        }
        return ordered(meals, errors);
    }

    private static void read(Identifier id, Resource file, List<MealDefinition> meals, List<String> errors) {
        try (BufferedReader reader = file.openAsReader()) {
            JsonElement json = JsonParser.parseReader(reader);
            if (json == null || !json.isJsonObject()) {
                errors.add(id + ": a dish must be a JSON object");
                return;
            }
            MealDefinitionParser.Result parsed = MealDefinitionParser.parse(id, json.getAsJsonObject());
            MealDefinition meal = parsed.definition();
            if (meal == null) {
                errors.add(parsed.error());
            } else if (!BuiltInRegistries.ITEM.containsKey(meal.result()) || KitchenItems.result(meal, false).isEmpty()) {
                errors.add(id + ": there is no item " + meal.result());
            } else if (meal.serves() > KitchenItems.result(meal, false).getMaxStackSize()) {
                errors.add(id + ": more servings than one stack of " + meal.result() + " holds");
            } else {
                meals.add(meal);
            }
        } catch (java.io.IOException | RuntimeException e) {
            errors.add(id + ": could not be read: " + e.getMessage());
        }
    }
}
