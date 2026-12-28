package za.co.neroland.neroagriculture.kitchen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class KitchenRulesTest {
    @Test
    void fourPrepCountersHelpAndNoMore() {
        assertEquals(200, KitchenRules.cookTicks(200, 0));
        assertEquals(180, KitchenRules.cookTicks(200, 1));
        assertEquals(120, KitchenRules.cookTicks(200, 4));
        assertEquals(120, KitchenRules.cookTicks(200, 12));
        assertEquals(200, KitchenRules.cookTicks(200, -1));
        assertEquals(1, KitchenRules.cookTicks(1, 4));
    }

    @Test
    void guestsPayMoreForAWiderMenu() {
        assertEquals(1, KitchenRules.guestPay(1));
        assertEquals(1, KitchenRules.guestPay(KitchenRules.GOOD_VARIETY - 1));
        assertEquals(2, KitchenRules.guestPay(KitchenRules.GOOD_VARIETY));
        assertEquals(3, KitchenRules.guestPay(KitchenRules.GREAT_VARIETY));
    }

    @Test
    void aPriceStaysBetweenNothingAndTheMostTheServerAllows() {
        assertEquals(15, KitchenRules.price(10, 5, 100));
        assertEquals(0, KitchenRules.price(10, -100, 100));
        assertEquals(100, KitchenRules.price(90, 100, 100));
        assertEquals(100, KitchenRules.price(Integer.MAX_VALUE, 100, 100));
        assertEquals(0, KitchenRules.price(10, 1, 0));
    }

    @Test
    void daysChangeEvery24000Ticks() {
        assertEquals(0, KitchenRules.day(23_999));
        assertEquals(1, KitchenRules.day(24_000));
        assertEquals(-1, KitchenRules.day(-1));
    }

    @Test
    void aPackedMealWorksForThreeQuartersOfTheTime() {
        assertEquals(450, KitchenRules.packedSeconds(600));
    }
}
