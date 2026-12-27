package za.co.neroland.neroagriculture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/**
 * The shipped breeding, cycle and meal files sit where the catalogs look for them:
 * {@code data/<namespace>/neroagriculture/<breeding|cycles|meals>/}. A file one folder up is never read, without an error.
 */
class DatapackFoldersTest {

    @Test
    void breedingCycleAndMealFilesAreInTheFoldersTheCatalogsRead() throws IOException {
        List<Path> files = shipped();
        assertTrue(files.stream().anyMatch(p -> kind(p).equals("breeding")), "no breeding files found");
        assertTrue(files.stream().anyMatch(p -> kind(p).equals("cycles")), "no cycle files found");
        assertTrue(files.stream().anyMatch(p -> kind(p).equals("meals")), "no meal files found");
        for (Path file : files) {
            assertEquals(4, file.getNameCount(), file + " is not in data/<namespace>/neroagriculture/" + kind(file));
            assertEquals(NeroAgricultureCommon.MOD_ID, file.getName(1).toString(), file + " would never be read");
        }
    }

    @Test
    void aCycleFileNamesADimensionByItsNamespaceAndPath() throws IOException {
        Path end = data().resolve("minecraft/neroagriculture/cycles/the_end.json");
        JsonObject json = JsonParser.parseString(Files.readString(end)).getAsJsonObject();
        assertTrue(json.get("period").getAsLong() > 0);
        assertTrue(json.getAsJsonArray("phases").size() > 0);
    }

    /** Every breeding, cycle and meal file, relative to the data folder. */
    private static List<Path> shipped() throws IOException {
        Path data = data();
        try (Stream<Path> walk = Files.walk(data)) {
            return walk.filter(p -> p.toString().endsWith(".json")).map(data::relativize)
                    .filter(p -> p.getNameCount() > 1
                            && List.of("breeding", "cycles", "meals").contains(kind(p)))
                    .toList();
        }
    }

    private static String kind(Path file) {
        return file.getName(file.getNameCount() - 2).toString();
    }

    private static Path data() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            Path data = dir.resolve("common/src/main/resources/data");
            if (Files.isDirectory(data)) {
                return data;
            }
        }
        throw new AssertionError("common/src/main/resources/data not found");
    }
}
