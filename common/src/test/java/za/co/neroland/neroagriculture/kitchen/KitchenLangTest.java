package za.co.neroland.neroagriculture.kitchen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/** Every text the kitchen shows has its English line, so no player ever reads a raw key. */
class KitchenLangTest {
    private static final Pattern KEY = Pattern.compile(
            "\"((?:screen|tooltip|message|item|block|effect)\\.neroagriculture\\.[a-z0-9_.]+)\"");
    private static final List<String> SCREENS = List.of("CookbookScreen", "DishList", "GalleyStoveScreen", "KitchenLook",
            "KitchenScreen", "PantryScreen", "ServingCounterScreen");

    @Test
    void everyKeyInTheKitchenCodeIsTranslated() throws IOException {
        Path code = main().resolve("java/za/co/neroland/neroagriculture");
        List<Path> files = new ArrayList<>();
        try (Stream<Path> kitchen = Files.list(code.resolve("kitchen"))) {
            kitchen.filter(file -> file.toString().endsWith(".java")).forEach(files::add);
        }
        for (String screen : SCREENS) files.add(code.resolve("client/" + screen + ".java"));
        JsonObject lang = lang();
        Set<String> missing = new TreeSet<>();
        int found = 0;
        for (Path file : files) {
            Matcher keys = KEY.matcher(Files.readString(file));
            while (keys.find()) {
                found++;
                // A literal that ends in a dot is the start of a key; the next test spells those out.
                String key = keys.group(1);
                if (!key.endsWith(".") && !lang.has(key)) missing.add(key);
            }
        }
        assertTrue(found > 30, "only " + found + " keys found: did the kitchen code move?");
        assertEquals(Set.of(), missing);
    }

    @Test
    void theKeysPutTogetherInCodeAreTranslated() throws IOException {
        JsonObject lang = lang();
        for (String status : List.of("cooking", "no_power", "output_full", "missing", "no_wraps", "no_dish", "idle")) {
            String text = lang.get("screen.neroagriculture.stove.status." + status).getAsString();
            assertTrue(text.length() <= 28, "too wide for the stove: " + text);
        }
        for (String slot : List.of("wrap", "book")) assertTrue(lang.has("screen.neroagriculture.stove.slot." + slot), slot);
        for (String block : List.of("galley_stove", "pantry", "prep_counter", "serving_counter", "crew_feast")) {
            assertTrue(lang.has("block.neroagriculture." + block), block);
        }
        for (String item : List.of("cookbook", "recipe_card", "ration_wrap")) {
            assertTrue(lang.has("item.neroagriculture." + item), item);
        }
        assertTrue(lang.has("effect.neroagriculture.well_fed"));
    }

    private static JsonObject lang() throws IOException {
        return JsonParser.parseString(Files.readString(main().resolve("resources/assets/neroagriculture/lang/en_us.json")))
                .getAsJsonObject();
    }

    private static Path main() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            Path main = dir.resolve("common/src/main");
            if (Files.isDirectory(main.resolve("java/za/co/neroland/neroagriculture/kitchen"))) return main;
        }
        throw new AssertionError("common/src/main not found");
    }
}
