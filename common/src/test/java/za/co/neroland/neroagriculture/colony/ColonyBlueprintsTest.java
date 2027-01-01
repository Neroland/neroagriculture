package za.co.neroland.neroagriculture.colony;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The buildings NeroAgriculture ships for NeroColonies. The Seed Nursery (0.12.0) lies under {@code data/neroagriculture/nerocolonies/}:
 * three blueprint levels of a small greenhouse where a colony's Farmers work, and the crops file that teaches them
 * to sow Prospora in the outer ring of a level-3 field. They are data only (NeroAgriculture never depends on
 * NeroColonies), so this test checks the contract NeroColonies applies when it loads them: only
 * {@code neroagriculture:}, {@code nerolandcore:} and {@code nerocolonies:} blocks (or air), only those namespaces
 * as materials, at least one material, never a Starter Works, {@code upgrade_to} only inside
 * {@code neroagriculture}; plus what the generator promises: a Farm Station on every level, more planters per
 * level, and a lower level's fittings on the same plot cells in the levels above. For the crops file: it names
 * exactly this chain, and its one crop is Prospora, a plain crop block without a block entity. The Mess Hall (0.19.0)
 * keeps the same mod-building rules and adds a morale file, two making files and, for the levels with a Galley Stove, a tending file.
 * {@code tools/gen_colony_blueprints.py --check} is the fuller structural check.
 */
class ColonyBlueprintsTest {

    private static final Set<String> ALLOWED = Set.of("neroagriculture", "nerolandcore", "nerocolonies");
    private static final Set<String> AIR = Set.of("minecraft:air", "minecraft:cave_air", "minecraft:void_air");
    private static final List<String> LEVELS = List.of("seed_nursery_1", "seed_nursery_2", "seed_nursery_3");
    private static final List<String> MESS_HALL = List.of("mess_hall_1", "mess_hall_2", "mess_hall_3");
    private static final String STOVE = "neroagriculture:galley_stove";
    private static final String GENERATOR = "neroagriculture:field_generator";
    private static final String COUNTER = "neroagriculture:prep_counter";
    private static final String FARM_STATION = "nerocolonies:farm_station";
    private static final String HYDRO_STATION = "nerocolonies:hydroponics_station";
    private static final String RACK = "neroagriculture:crop_tower_frame";
    private static final Set<String> PLANTERS = Set.of("neroagriculture:territe_fragment_block",
            "neroagriculture:colonite_fragment_block", "neroagriculture:orbite_fragment_block");
    private static final Set<String> FIXTURES = Set.of(FARM_STATION, HYDRO_STATION, RACK,
            "neroagriculture:territe_fragment_block", "neroagriculture:colonite_fragment_block",
            "neroagriculture:orbite_fragment_block", STOVE, GENERATOR, COUNTER);
    /** The only blocks from another namespace a Seed Nursery places (besides air). */
    private static final Set<String> FOREIGN = Set.of(FARM_STATION, HYDRO_STATION, "nerolandcore:void_crystal_block");

    /** Per level: Farm Stations, Hydroponics Stations, planters, racks (counted from the shipped files). */
    private static final int[][] COUNTS = {
        {1, 0, 3, 0},
        {1, 0, 8, 4},
        {1, 1, 15, 8},
    };

    private static Path resources() {
        Path dir = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        for (Path p = dir; p != null; p = p.getParent()) {
            Path candidate = p.resolve("common/src/main/resources");
            if (Files.isDirectory(candidate.resolve("data/neroagriculture"))) {
                return candidate;
            }
        }
        throw new IllegalStateException("resources not found above " + dir);
    }

    private static JsonObject read(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static Map<String, JsonObject> blueprints() throws IOException {
        Path folder = resources().resolve("data/neroagriculture/nerocolonies/blueprints");
        Map<String, JsonObject> out = new TreeMap<>();
        List<Path> files;
        try (Stream<Path> list = Files.list(folder)) {
            files = new ArrayList<>(list.filter(p -> p.toString().endsWith(".json")).toList());
        }
        for (Path file : files) {
            String name = file.getFileName().toString();
            out.put(name.substring(0, name.length() - 5), read(file));
        }
        return out;
    }

    private static String blockId(String state) {
        int bracket = state.indexOf('[');
        String id = (bracket < 0 ? state : state.substring(0, bracket)).trim();
        return id.contains(":") ? id : "minecraft:" + id;
    }

    private static String namespace(String id) {
        return id.substring(0, id.indexOf(':'));
    }

    private static int width(JsonObject blueprint) {
        return blueprint.getAsJsonArray("layers").get(0).getAsJsonArray().get(0).getAsString().length();
    }

    private static int depth(JsonObject blueprint) {
        return blueprint.getAsJsonArray("layers").get(0).getAsJsonArray().size();
    }

    /** Every placed cell as "x,y,z" to its full state. */
    private static Map<String, String> grid(JsonObject blueprint) {
        JsonObject palette = blueprint.getAsJsonObject("palette");
        JsonArray layers = blueprint.getAsJsonArray("layers");
        Map<String, String> out = new HashMap<>();
        for (int y = 0; y < layers.size(); y++) {
            JsonArray rows = layers.get(y).getAsJsonArray();
            for (int z = 0; z < rows.size(); z++) {
                String row = rows.get(z).getAsString();
                for (int x = 0; x < row.length(); x++) {
                    String key = String.valueOf(row.charAt(x));
                    if (palette.has(key)) {
                        out.put(x + "," + y + "," + z, palette.get(key).getAsString());
                    }
                }
            }
        }
        return out;
    }

    /** Every fitted cell as "state@x,y,z" in plot cells: centred on X, flush with the plot's south edge. */
    private static Set<String> fittedCells(JsonObject blueprint, int plotWidth, int plotDepth) {
        int x0 = (plotWidth - width(blueprint)) / 2;
        int z0 = plotDepth - depth(blueprint);
        Set<String> out = new HashSet<>();
        for (Map.Entry<String, String> cell : grid(blueprint).entrySet()) {
            if (FIXTURES.contains(blockId(cell.getValue()))) {
                String[] c = cell.getKey().split(",");
                out.add(cell.getValue() + "@" + (Integer.parseInt(c[0]) + x0) + "," + c[1] + ","
                        + (Integer.parseInt(c[2]) + z0));
            }
        }
        return out;
    }

    private static int count(JsonObject blueprint, Set<String> blocks) {
        int n = 0;
        for (String state : grid(blueprint).values()) {
            if (blocks.contains(blockId(state))) {
                n++;
            }
        }
        return n;
    }

    @Test
    @DisplayName("three Seed Nursery levels, each keeping NeroColonies' mod-building rules and opening the Farmer")
    void pure() throws IOException {
        Map<String, JsonObject> all = blueprints();
        Set<String> shipped = new TreeSet<>(LEVELS);
        shipped.addAll(MESS_HALL);
        assertEquals(shipped, all.keySet());
        for (String id : LEVELS) {
            JsonObject json = all.get(id);
            String stage = json.get("stage").getAsString();
            assertTrue("settled".equals(stage) || "growing".equals(stage), id + " stage " + stage);
            assertEquals("farm", json.get("category").getAsString(), id + " category");
            JsonArray unlocks = json.getAsJsonArray("unlocks");
            assertNotNull(unlocks, id + " unlocks");
            assertEquals(1, unlocks.size(), id + " unlocks");
            assertEquals("nerocolonies:farmer", unlocks.get(0).getAsString(), id + " unlocks");
            for (Map.Entry<String, JsonElement> palette : json.getAsJsonObject("palette").entrySet()) {
                assertEquals(1, palette.getKey().length(), id + " palette key " + palette.getKey());
                String block = blockId(palette.getValue().getAsString());
                assertTrue(AIR.contains(block) || ALLOWED.contains(namespace(block)), id + " places " + block);
                assertTrue(AIR.contains(block) || "neroagriculture".equals(namespace(block)) || FOREIGN.contains(block),
                        id + " places an unexpected block " + block);
            }
            JsonArray materials = json.getAsJsonArray("materials");
            assertTrue(materials != null && materials.size() > 0, id + " lists no materials");
            for (JsonElement material : materials) {
                JsonObject m = material.getAsJsonObject();
                assertTrue(m.has("item") && !m.has("tag"), id + " material " + m);
                assertTrue(ALLOWED.contains(namespace(m.get("item").getAsString())), id + " material " + m);
                assertTrue(m.get("count").getAsInt() > 0, id + " material " + m);
            }
            int level = LEVELS.indexOf(id) + 1;
            assertEquals(level, json.get("level").getAsInt(), id + " level");
            if (level < LEVELS.size()) {
                assertEquals("neroagriculture:" + LEVELS.get(level), json.get("upgrade_to").getAsString(), id);
            } else {
                assertFalse(json.has("upgrade_to"), id + " is the top level");
            }
        }
    }

    @Test
    @DisplayName("three Mess Hall levels: only allowed blocks, the Cook, a place to eat and meet, fittings that stay")
    void messHall() throws IOException {
        Map<String, JsonObject> all = blueprints();
        List<String> stages = List.of("settled", "growing", "thriving");
        Set<String> placeable = Set.of("neroagriculture:greenhouse_frame", "neroagriculture:greenhouse_glass",
                "nerolandcore:void_crystal_block", COUNTER, STOVE, GENERATOR);
        JsonObject top = all.get(MESS_HALL.get(2));
        for (int i = 0; i < MESS_HALL.size(); i++) {
            String id = MESS_HALL.get(i);
            JsonObject json = all.get(id);
            assertEquals(stages.get(i), json.get("stage").getAsString(), id);
            assertEquals(i + 1, json.get("level").getAsInt(), id);
            assertEquals("civic", json.get("category").getAsString(), id);
            assertEquals("[\"nerocolonies:cook\"]", json.getAsJsonArray("unlocks").toString(), id);
            assertEquals("[\"eat\",\"social\"]", json.getAsJsonArray("roles").toString(), id);
            assertFalse(json.has("colony_types"), id + " is for every colony type");
            Map<String, String> grid = grid(json);
            for (String state : grid.values()) {
                assertTrue(AIR.contains(blockId(state)) || placeable.contains(blockId(state)), id + " places " + state);
            }
            for (JsonElement material : json.getAsJsonArray("materials")) {
                assertTrue(placeable.contains(material.getAsJsonObject().get("item").getAsString()), id + " " + material);
            }
            int machines = i == 0 ? 0 : 1;
            assertEquals(machines, count(json, Set.of(STOVE)), id + " stoves");
            assertEquals(machines, count(json, Set.of(GENERATOR)), id + " generators");
            assertTrue(machines == 0 || touch(grid), id + ": the generator feeds only what it touches");
            if (i < 2) {
                assertEquals("neroagriculture:" + MESS_HALL.get(i + 1), json.get("upgrade_to").getAsString(), id);
                JsonObject next = all.get(MESS_HALL.get(i + 1));
                assertTrue(count(next, Set.of(COUNTER)) > count(json, Set.of(COUNTER)), id + " counters");
                assertTrue(fittedCells(next, width(top), depth(top)).containsAll(
                        fittedCells(json, width(top), depth(top))), id + "'s fittings move on an upgrade");
            } else {
                assertFalse(json.has("upgrade_to"), id + " is the top level");
            }
        }
    }

    /** Whether the hall's one stove and one generator are neighbours. */
    private static boolean touch(Map<String, String> grid) {
        String[] stove = {};
        String[] generator = {};
        for (Map.Entry<String, String> cell : grid.entrySet()) {
            if (blockId(cell.getValue()).equals(STOVE)) stove = cell.getKey().split(",");
            if (blockId(cell.getValue()).equals(GENERATOR)) generator = cell.getKey().split(",");
        }
        int distance = 0;
        for (int axis = 0; axis < 3; axis++) {
            distance += Math.abs(Integer.parseInt(stove[axis]) - Integer.parseInt(generator[axis]));
        }
        return distance == 1;
    }

    @Test
    @DisplayName("the Mess Hall's stove is tended with a dish it can cook, and each level lifts morale more")
    void messHallTendingAndMorale() throws IOException {
        Path folder = resources().resolve("data/neroagriculture/nerocolonies");
        JsonObject tending = read(folder.resolve("tending/mess_hall.json"));
        assertEquals("[\"neroagriculture:mess_hall_2\",\"neroagriculture:mess_hall_3\"]",
                tending.getAsJsonArray("buildings").toString(), "only levels with a stove can be tended");
        JsonObject stove = tending.getAsJsonArray("machines").get(0).getAsJsonObject();
        assertEquals(STOVE, stove.get("block").getAsString());
        JsonObject generator = tending.getAsJsonArray("machines").get(1).getAsJsonObject();
        assertEquals(GENERATOR, generator.get("block").getAsString());
        assertFalse(generator.has("power"), "a hall that shares its power would be given none by the colony");
        Set<String> brought = new TreeSet<>();
        stove.getAsJsonArray("inputs").forEach(line -> brought.add(line.getAsJsonObject().get("item").getAsString()));
        Set<String> needed = new TreeSet<>();
        JsonObject stew = read(resources().resolve("data/neroagriculture/neroagriculture/meals/field_stew.json"));
        stew.getAsJsonArray("ingredients").forEach(line -> needed.add(line.getAsJsonObject().get("item").getAsString()));
        assertEquals(needed, brought, "an extra or a missing ingredient would stop the stove");
        assertEquals(stew.get("result").getAsString(),
                stove.getAsJsonArray("outputs").get(0).getAsJsonObject().get("item").getAsString());

        JsonArray morale = read(folder.resolve("morale/mess_hall.json")).getAsJsonArray("buildings");
        assertEquals(MESS_HALL.size(), morale.size());
        for (int i = 0; i < MESS_HALL.size(); i++) {
            JsonObject line = morale.get(i).getAsJsonObject();
            assertEquals("neroagriculture:" + MESS_HALL.get(i), line.get("building").getAsString());
            assertEquals(i + 2, line.get("bonus").getAsInt());
        }
    }

    @Test
    @DisplayName("what the Mess Hall takes orders for has a recipe, and the stove's dishes cost what they cost there")
    void messHallMaking() throws IOException {
        Path folder = resources().resolve("data/neroagriculture/nerocolonies/making");
        JsonObject hand = read(folder.resolve("mess_hall.json"));
        assertEquals(MESS_HALL.size(), hand.getAsJsonArray("buildings").size());
        assertEquals("nerocolonies:cook", hand.get("trade").getAsString());
        for (JsonElement craft : hand.getAsJsonArray("crafts")) {
            String item = craft.getAsString();
            if (item.startsWith("neroagriculture:")) {
                JsonObject recipe = read(resources().resolve("data/neroagriculture/recipe/"
                        + item.substring(item.indexOf(':') + 1) + ".json"));
                assertTrue(recipe.get("type").getAsString().startsWith("minecraft:crafting_"), item);
                assertEquals(item, recipe.getAsJsonObject("result").get("id").getAsString());
            }
        }

        JsonObject stove = read(folder.resolve("mess_hall_stove.json"));
        assertEquals("[\"neroagriculture:mess_hall_2\",\"neroagriculture:mess_hall_3\"]",
                stove.getAsJsonArray("buildings").toString(), "only levels with a stove cook dishes");
        assertEquals("nerocolonies:cook", stove.get("trade").getAsString());
        assertFalse(stove.getAsJsonArray("makes").isEmpty());
        for (JsonElement element : stove.getAsJsonArray("makes")) {
            JsonObject make = element.getAsJsonObject();
            JsonObject output = make.getAsJsonObject("output");
            String dish = output.get("item").getAsString();
            JsonObject meal = read(resources().resolve("data/neroagriculture/neroagriculture/meals/"
                    + dish.substring(dish.indexOf(':') + 1) + ".json"));
            assertEquals(meal.get("serves").getAsInt(), output.get("count").getAsInt(), dish);
            assertEquals(meal.get("time").getAsInt() * 12, make.get("energy").getAsInt(), dish + " energy");
            assertEquals(ingredients(meal.getAsJsonArray("ingredients")), ingredients(make.getAsJsonArray("inputs")), dish);
        }
    }

    /** Each line as {@code id x count}; a line of a dish that names a species or a tag fails here. */
    private static Set<String> ingredients(JsonArray lines) {
        Set<String> out = new TreeSet<>();
        for (JsonElement element : lines) {
            JsonObject line = element.getAsJsonObject();
            out.add(line.get("item").getAsString() + " x " + (line.has("count") ? line.get("count").getAsInt() : 1));
        }
        return out;
    }

    @Test
    @DisplayName("every level has a full floor, fits NeroColonies' default limits, never shrinks and has a name")
    void shapeAndNames() throws IOException {
        JsonObject lang = read(resources().resolve("assets/neroagriculture/lang/en_us.json"));
        Map<String, JsonObject> all = blueprints();
        assertShapeAndNames(LEVELS, all, lang);
        assertShapeAndNames(MESS_HALL, all, lang);
    }

    private static void assertShapeAndNames(List<String> chain, Map<String, JsonObject> all, JsonObject lang) {
        int width = 0;
        int depth = 0;
        int bill = 0;
        for (String id : chain) {
            JsonObject json = all.get(id);
            assertNotNull(json, id);
            String name = json.get("name").getAsString();
            assertEquals("blueprint.neroagriculture." + id, name);
            assertTrue(lang.has(name), "en_us has no " + name);
            JsonObject palette = json.getAsJsonObject("palette");
            JsonArray layers = json.getAsJsonArray("layers");
            assertTrue(layers.size() <= 40, id + " is " + layers.size() + " high");
            JsonArray floor = layers.get(0).getAsJsonArray();
            assertTrue(floor.size() <= 32, id + " is " + floor.size() + " deep");
            for (JsonElement row : floor) {
                String cells = row.getAsString();
                assertTrue(cells.length() <= 32, id + " is " + cells.length() + " wide");
                for (char c : cells.toCharArray()) {
                    String key = String.valueOf(c);
                    assertTrue(palette.has(key) && !AIR.contains(blockId(palette.get(key).getAsString())),
                            id + " has a hole in its floor");
                }
            }
            assertTrue(width(json) >= width && depth(json) >= depth, id + " shrinks");
            width = width(json);
            depth = depth(json);
            int total = 0;
            for (JsonElement material : json.getAsJsonArray("materials")) {
                total += material.getAsJsonObject().get("count").getAsInt();
            }
            assertTrue(total > bill, id + "'s bill does not rise");
            bill = total;
        }
    }

    @Test
    @DisplayName("each level keeps one Farm Station, adds planters and keeps the fittings below in place")
    void fittingsGrowAndStay() throws IOException {
        Map<String, JsonObject> all = blueprints();
        JsonObject top = all.get(LEVELS.get(LEVELS.size() - 1));
        int plotWidth = width(top);
        int plotDepth = depth(top);
        for (int i = 0; i < LEVELS.size(); i++) {
            JsonObject level = all.get(LEVELS.get(i));
            String id = LEVELS.get(i);
            assertEquals(COUNTS[i][0], count(level, Set.of(FARM_STATION)), id + " Farm Stations");
            assertEquals(COUNTS[i][1], count(level, Set.of(HYDRO_STATION)), id + " Hydroponics Stations");
            assertEquals(COUNTS[i][2], count(level, PLANTERS), id + " planters");
            assertEquals(COUNTS[i][3], count(level, Set.of(RACK)), id + " racks");
            if (i > 0) {
                JsonObject below = all.get(LEVELS.get(i - 1));
                assertTrue(count(level, PLANTERS) > count(below, PLANTERS), id + " adds no planter");
            }
            for (int j = i + 1; j < LEVELS.size(); j++) {
                Set<String> lower = fittedCells(level, plotWidth, plotDepth);
                Set<String> upper = fittedCells(all.get(LEVELS.get(j)), plotWidth, plotDepth);
                assertTrue(upper.containsAll(lower), id + "'s fittings move in " + LEVELS.get(j));
            }
        }
    }

    @Test
    @DisplayName("the crops file names the Seed Nursery chain and teaches Prospora, a plain crop, from field level 3")
    void cropsFile() throws IOException {
        Path file = resources().resolve("data/neroagriculture/nerocolonies/crops/seed_nursery.json");
        assertTrue(Files.isRegularFile(file), "the Seed Nursery crops file is missing");
        JsonObject crops = read(file);
        JsonArray buildings = crops.getAsJsonArray("buildings");
        List<String> named = new ArrayList<>();
        for (JsonElement building : buildings) {
            named.add(building.getAsString());
        }
        assertEquals(List.of("neroagriculture:seed_nursery_1", "neroagriculture:seed_nursery_2",
                "neroagriculture:seed_nursery_3"), named);
        JsonArray list = crops.getAsJsonArray("crops");
        assertEquals(1, list.size(), "the Seed Nursery teaches one crop");
        JsonObject prospora = list.get(0).getAsJsonObject();
        assertEquals("neroagriculture:prospora_seed", prospora.get("seed").getAsString());
        assertEquals("neroagriculture:prospora_crop", prospora.get("crop").getAsString());
        int minField = prospora.has("min_field_level") ? prospora.get("min_field_level").getAsInt() : 3;
        assertEquals(3, minField, "Prospora grows only in a full-size field");
        int keep = prospora.get("keep").getAsInt();
        assertTrue(keep >= 1 && keep <= 256, "keep " + keep);
        // Prospora is a vanilla-style crop: a blockstate, no block item of its own, a seed item, and a loot table
        // that gives its seed back (so a colony's Prospora keeps itself going).
        assertTrue(Files.isRegularFile(resources().resolve("assets/neroagriculture/blockstates/prospora_crop.json")));
        assertTrue(Files.isRegularFile(resources().resolve("assets/neroagriculture/items/prospora_seed.json")));
        String loot = Files.readString(resources().resolve(
                "data/neroagriculture/loot_table/blocks/prospora_crop.json"), StandardCharsets.UTF_8);
        assertTrue(loot.contains("neroagriculture:prospora_seed"), "Prospora drops its seed");
    }
}
