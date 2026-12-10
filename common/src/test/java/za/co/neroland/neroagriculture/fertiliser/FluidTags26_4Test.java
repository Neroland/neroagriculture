package za.co.neroland.neroagriculture.fertiliser;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * Minecraft 26.4 folds flowing fluids into their source fluid, so a fluid tag that still names a {@code flowing_} id
 * fails to load. The 26.4 overlay must replace every such tag.
 */
class FluidTags26_4Test {

    private static final List<String> TREES_26_4 = List.of("resources", "resources-26.1.2", "resources-26.3", "resources-26.4");

    private static Path main() {
        for (Path p = Path.of(System.getProperty("user.dir")).toAbsolutePath(); p != null; p = p.getParent()) {
            Path c = p.resolve("common/src/main");
            if (Files.isDirectory(c)) {
                return c;
            }
        }
        return null;
    }

    /** The fluid tags a 26.4 build ships: later overlays replace earlier files of the same path. */
    private static Map<String, Path> effectiveFluidTags() throws IOException {
        Path main = main();
        Assumptions.assumeTrue(main != null, "common sources not found");
        Map<String, Path> out = new TreeMap<>();
        for (String tree : TREES_26_4) {
            Path data = main.resolve(tree).resolve("data");
            if (!Files.isDirectory(data)) {
                continue;
            }
            try (Stream<Path> files = Files.walk(data)) {
                files.filter(p -> p.toString().endsWith(".json"))
                        .filter(p -> data.relativize(p).toString().replace('\\', '/').contains("/tags/fluid/"))
                        .forEach(p -> out.put(data.relativize(p).toString().replace('\\', '/'), p));
            }
        }
        return out;
    }

    @Test
    void fluidTagsNameNoFlowingFluid() throws IOException {
        Map<String, Path> tags = effectiveFluidTags();
        assertTrue(tags.containsKey("c/tags/fluid/biofuel.json"), "biofuel tag missing");
        assertTrue(tags.containsKey("neroagriculture/tags/fluid/nutrients.json"), "nutrients tag missing");
        for (Map.Entry<String, Path> tag : tags.entrySet()) {
            for (JsonElement value : JsonParser.parseString(Files.readString(tag.getValue(), StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonArray("values")) {
                String id = value.isJsonObject() ? value.getAsJsonObject().get("id").getAsString() : value.getAsString();
                assertFalse(id.contains(":flowing_"), tag.getKey() + " names " + id);
            }
        }
    }

    @Test
    void baseTagsStillListFlowingFluidsForOlderVersions() throws IOException {
        Path main = main();
        Assumptions.assumeTrue(main != null, "common sources not found");
        String biofuel = Files.readString(main.resolve("resources/data/c/tags/fluid/biofuel.json"), StandardCharsets.UTF_8);
        assertTrue(biofuel.contains("neroagriculture:flowing_biofuel"), "pre-26.4 tag lost its flowing fluid");
    }
}
