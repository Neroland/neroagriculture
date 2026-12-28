package za.co.neroland.neroagriculture.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import com.google.gson.JsonObject;

import org.junit.jupiter.api.Test;

class RestaurantFormatTest {

    private static JsonObject counter(int different, List<RestaurantFormat.Dish> dishes) {
        return RestaurantFormat.fill(new JsonObject(),
                new RestaurantFormat.Counter(25, true, 140, true, 6, 24, different, 12, dishes));
    }

    @Test
    void addsUpTheDishesAndSaysWhatAGuestPays() {
        JsonObject row = counter(4, List.of(
                new RestaurantFormat.Dish("neroagriculture:field_stew", "Field Stew", 12),
                new RestaurantFormat.Dish("neroagriculture:field_stew", "Field Stew", 3)));
        assertEquals(15, row.get("dishes_left").getAsInt());
        assertEquals(2, row.getAsJsonArray("dishes").size());
        assertEquals(2, row.get("emeralds_per_guest").getAsInt());
        assertEquals(12, row.get("till_emeralds").getAsInt());
        assertEquals(140, row.get("sold").getAsLong());
    }

    @Test
    void anEmptyCounterEarnsNothing() {
        JsonObject row = counter(0, List.of());
        assertEquals(0, row.get("dishes_left").getAsInt());
        assertEquals(0, row.get("emeralds_per_guest").getAsInt());
        assertTrue(row.getAsJsonArray("dishes").isEmpty());
    }

    @Test
    void namesNoCustomer() {
        assertEquals(Set.of("price", "credits", "sold", "guests_welcome", "guests_today", "guests_per_day",
                "different_meals", "emeralds_per_guest", "till_emeralds", "dishes", "dishes_left"),
                counter(1, List.of()).keySet());
    }
}
