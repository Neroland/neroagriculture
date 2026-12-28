package za.co.neroland.neroagriculture.link;

import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import za.co.neroland.neroagriculture.kitchen.KitchenRules;

/**
 * What a Serving Counter tells its owner's companion client. Plain Java. It counts what was sold and says nothing about
 * who bought it, because the counter does not know.
 */
final class RestaurantFormat {

    /** A stack of dishes on the counter. */
    record Dish(String item, String name, int count) { }

    /**
     * One counter's numbers.
     *
     * @param price      what a player pays for each dish
     * @param credits    whether this server has a currency; without one players eat for free
     * @param guestsWelcome whether villagers come to eat on this server
     * @param different  different meals on the counter, which decides what a guest pays
     * @param emeralds   emeralds waiting in the till
     */
    record Counter(int price, boolean credits, long sold, boolean guestsWelcome, int guestsToday, int guestsPerDay,
            int different, int emeralds, List<Dish> dishes) { }

    private RestaurantFormat() { }

    /** Adds the numbers of {@code counter} to {@code row}. */
    static JsonObject fill(JsonObject row, Counter counter) {
        row.addProperty("price", counter.price());
        row.addProperty("credits", counter.credits());
        row.addProperty("sold", counter.sold());
        row.addProperty("guests_welcome", counter.guestsWelcome());
        row.addProperty("guests_today", counter.guestsToday());
        row.addProperty("guests_per_day", counter.guestsPerDay());
        row.addProperty("different_meals", counter.different());
        row.addProperty("emeralds_per_guest", counter.different() == 0 ? 0 : KitchenRules.guestPay(counter.different()));
        row.addProperty("till_emeralds", counter.emeralds());
        JsonArray dishes = new JsonArray();
        int left = 0;
        for (Dish dish : counter.dishes()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("item", dish.item());
            entry.addProperty("name", dish.name());
            entry.addProperty("count", dish.count());
            dishes.add(entry);
            left += dish.count();
        }
        row.add("dishes", dishes);
        row.addProperty("dishes_left", left);
        return row;
    }
}
