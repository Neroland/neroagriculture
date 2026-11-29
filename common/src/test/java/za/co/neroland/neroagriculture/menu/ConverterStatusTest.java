package za.co.neroland.neroagriculture.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class ConverterStatusTest {
    // Bioreactor defaults: 2 Biomass -> 400 mB per cycle, 8,000 mB tank, 8 NF per tick.
    private static int status(int biomass, boolean otherFluid, int tank, boolean wasteFits, long energy) {
        return ConverterStatus.converterStatus(biomass, 2, otherFluid, tank, 400, 8_000, wasteFits, energy, 8);
    }

    @Test void runsWhenEverythingIsInPlace() {
        assertEquals(ConverterStatus.STATUS_RUNNING, status(2, false, 0, true, 8));
        assertEquals(ConverterStatus.STATUS_RUNNING, status(64, false, 7_600, true, 10_000));
    }

    @Test void reportsTheFirstThingToFix() {
        assertEquals(ConverterStatus.STATUS_WRONG_FLUID, status(0, true, 8_000, false, 0));
        assertEquals(ConverterStatus.STATUS_NO_INPUT, status(1, false, 8_000, false, 0));
        assertEquals(ConverterStatus.STATUS_TANK_FULL, status(2, false, 7_601, false, 0));
        assertEquals(ConverterStatus.STATUS_WASTE_FULL, status(2, false, 0, false, 0));
        assertEquals(ConverterStatus.STATUS_NO_POWER, status(2, false, 0, true, 7));
    }

    @Test void everyStatusHasShortTranslatedText() {
        var stream = getClass().getClassLoader().getResourceAsStream("assets/neroagriculture/lang/en_us.json");
        JsonObject lang = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        for (String key : new String[] {"running", "no_input", "tank_full", "waste_full", "no_power", "wrong_fluid"}) {
            String full = "screen.neroagriculture.converter." + key;
            assertTrue(lang.has(full), full);
            // Drawn beside "Inventory" on a 176 px panel.
            assertTrue(lang.get(full).getAsString().length() <= 20, full);
        }
        assertTrue(lang.has("screen.neroagriculture.tank.nutrient"));
        assertTrue(lang.has("screen.neroagriculture.tank.biofuel"));
    }
}
