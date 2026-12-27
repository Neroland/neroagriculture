package za.co.neroland.neroagriculture.kitchen;

/** The numbers behind a kitchen and a restaurant. */
public final class KitchenRules {
    /** Prep Counters beyond this many no longer speed a stove up. */
    public static final int MAX_HELPFUL_COUNTERS = 4;
    /** Dishes a Cookbook holds before its owner counts as a head chef. */
    public static final int HEAD_CHEF_DISHES = 12;
    /** One guest in this many leaves a Recipe Card. */
    public static final int CARD_CHANCE = 10;
    public static final int GOOD_VARIETY = 4;
    public static final int GREAT_VARIETY = 7;
    /** A packed meal's effects last this share of the fresh ones, in quarters. */
    public static final int PACKED_QUARTERS = 3;

    private KitchenRules() { }

    /** Cooking time with this many Prep Counters in the kitchen: a tenth less for each of the first four. */
    public static int cookTicks(int ticks, int counters) {
        int helpful = Math.max(0, Math.min(MAX_HELPFUL_COUNTERS, counters));
        return Math.max(1, ticks * (10 - helpful) / 10);
    }

    /** Emeralds a villager pays for a meal, by how many different dishes the counter offers. */
    public static int guestPay(int differentDishes) {
        if (differentDishes >= GREAT_VARIETY) return 3;
        return differentDishes >= GOOD_VARIETY ? 2 : 1;
    }

    /** A price after a press of a price button, kept between 0 and the most the server allows. */
    public static int price(int current, int change, int most) {
        long next = (long) current + change;
        return (int) Math.max(0L, Math.min(Math.max(0, most), next));
    }

    /** The day a guest's visit counts for. */
    public static long day(long gameTime) {
        return Math.floorDiv(gameTime, 24_000L);
    }

    public static int packedSeconds(int freshSeconds) {
        return freshSeconds * PACKED_QUARTERS / 4;
    }
}
