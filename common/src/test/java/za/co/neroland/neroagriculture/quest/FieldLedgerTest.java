package za.co.neroland.neroagriculture.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class FieldLedgerTest {
    @Test void introductoryQuestsAreVisibleNonConsumingAndTranslated() {
        JsonObject chapter = resource("data/neroagriculture/neroquests/chapters/field_ledger.json");
        JsonObject translations = resource("assets/neroagriculture/lang/en_us.json");
        Set<String> listed = new HashSet<>();
        chapter.getAsJsonArray("quests").forEach(entry -> listed.add(entry.getAsJsonObject().get("quest").getAsString()));
        for (String name : new String[] {"starter_power", "first_extraction", "prospora_start", "study_sample", "living_resource"}) {
            assertTrue(listed.contains("neroagriculture:field_ledger/" + name));
            JsonObject quest = resource("data/neroagriculture/neroquests/quests/field_ledger/" + name + ".json");
            assertTrue(quest.getAsJsonArray("prerequisites").isEmpty());
            assertTrue(translations.has(quest.get("title").getAsString()));
            assertTrue(translations.has(quest.get("description").getAsString()));
            JsonObject objective = quest.getAsJsonArray("objectives").get(0).getAsJsonObject();
            assertEquals("neroquests:collect_item", objective.get("type").getAsString());
            assertEquals(quest.get("icon").getAsString(), objective.get("item").getAsString());
            assertFalse(objective.has("consume") && objective.get("consume").getAsBoolean());
        }
    }

    @Test void nutrientQuestPointsAtTheCraftableBioreactor() {
        JsonObject chapter = resource("data/neroagriculture/neroquests/chapters/field_ledger.json");
        JsonObject translations = resource("assets/neroagriculture/lang/en_us.json");
        Set<String> listed = new HashSet<>();
        chapter.getAsJsonArray("quests").forEach(entry -> listed.add(entry.getAsJsonObject().get("quest").getAsString()));
        assertTrue(listed.contains("neroagriculture:field_ledger/feeding_the_beds"));
        JsonObject quest = resource("data/neroagriculture/neroquests/quests/field_ledger/feeding_the_beds.json");
        assertTrue(translations.has(quest.get("title").getAsString()));
        assertTrue(translations.has(quest.get("description").getAsString()));
        JsonObject objective = quest.getAsJsonArray("objectives").get(0).getAsJsonObject();
        assertEquals("neroquests:craft_item", objective.get("type").getAsString());
        assertEquals("neroagriculture:oxygen_plant", objective.get("item").getAsString());
        // Minecraft before 1.21 reads recipes from the plural "recipes" folder; legacy cells ship that layout.
        JsonObject recipe = resourceEither("data/neroagriculture/recipe/oxygen_plant.json",
                "data/neroagriculture/recipes/oxygen_plant.json");
        JsonObject result = recipe.getAsJsonObject("result");
        // Before 1.20.5 a recipe result names its item under "item" rather than "id".
        assertEquals("neroagriculture:oxygen_plant", (result.has("id") ? result.get("id") : result.get("item")).getAsString());
        assertEquals("Bioreactor", translations.get("block.neroagriculture.oxygen_plant").getAsString());
        for (String key : new String[] {"tooltip.neroagriculture.guide.bioreactor", "tooltip.neroagriculture.guide.bioreactor.more",
                "tooltip.neroagriculture.guide.powered_grow_bed.more", "message.neroagriculture.bucket.not_enough_nutrient",
                "message.neroagriculture.bucket.tank_full"}) {
            assertTrue(translations.has(key), key);
        }
        String guide = za.co.neroland.neroagriculture.content.BlockGuidance.guideKey("oxygen_plant");
        assertEquals("tooltip.neroagriculture.guide.bioreactor", guide);
        assertTrue(za.co.neroland.neroagriculture.content.BlockGuidance.hasMore(guide));
    }

    /** Villager guests are a server setting, so a quest that waits for one must never stand in front of another. */
    @Test void kitchenQuestsNeedOnlyWhatEveryServerAllows() {
        JsonObject chapter = resource("data/neroagriculture/neroquests/chapters/field_ledger.json");
        JsonObject translations = resource("assets/neroagriculture/lang/en_us.json");
        Set<String> listed = new HashSet<>();
        chapter.getAsJsonArray("quests").forEach(entry -> listed.add(entry.getAsJsonObject().get("quest").getAsString()));
        for (String name : new String[] {"galley_fire", "house_cookbook", "first_service", "head_chef", "voyage_rations",
                "open_for_business"}) {
            assertTrue(listed.contains("neroagriculture:field_ledger/" + name), name);
            JsonObject quest = resource("data/neroagriculture/neroquests/quests/field_ledger/" + name + ".json");
            assertTrue(translations.has(quest.get("title").getAsString()), name);
            assertTrue(translations.has(quest.get("description").getAsString()), name);
        }
        for (String id : listed) {
            JsonObject quest = resource("data/neroagriculture/neroquests/quests/" + id.substring(id.indexOf(':') + 1) + ".json");
            quest.getAsJsonArray("prerequisites").forEach(needed -> {
                assertTrue(listed.contains(needed.getAsString()), id + " needs a quest that is not in the chapter");
                assertFalse(needed.getAsString().endsWith("/open_for_business"), id);
            });
        }
    }

    @Test void missingQuestDataFailsClearly() {
        assertThrows(IllegalStateException.class, () -> resource("missing/quest.json"));
    }

    private static JsonObject resourceEither(String path, String legacyPath) {
        return FieldLedgerTest.class.getClassLoader().getResource(path) != null ? resource(path) : resource(legacyPath);
    }

    private static JsonObject resource(String path) {
        var stream = FieldLedgerTest.class.getClassLoader().getResourceAsStream(path);
        if (stream == null) throw new IllegalStateException("Missing resource " + path);
        assertNotNull(stream);
        return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
    }
}
