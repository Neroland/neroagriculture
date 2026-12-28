package za.co.neroland.neroagriculture.kitchen;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import net.minecraft.resources.Identifier;

import org.junit.jupiter.api.Test;

import za.co.neroland.neroagriculture.kitchen.MealIngredient.Kind;

class MealMatcherTest {
    private static final MealIngredient POTATO = line(Kind.ITEM, "potato", 2);
    private static final MealIngredient VEGETABLES = line(Kind.TAG, "vegetables", 3);
    private static final MealDefinition STEW = dish("stew", VEGETABLES, POTATO);
    private static final MealDefinition MASH = dish("mash", POTATO);

    /** A stack for the test: what it is and how many there are. */
    private record Goods(String name, int count) { }

    @Test
    void theExactIngredientChoosesFirst() {
        // The stew lists "any vegetable" first, but the two potatoes must be left for the line that needs potatoes.
        assertArrayEquals(new int[] {2, 3}, plan(STEW, new Goods("potato", 2), new Goods("carrot", 5)));
        assertArrayEquals(new int[] {5, 0}, plan(STEW, new Goods("potato", 9), new Goods("carrot", 5)));
    }

    @Test
    void anIngredientMayComeFromSeveralStacks() {
        assertArrayEquals(new int[] {1, 1}, plan(MASH, new Goods("potato", 1), new Goods("potato", 4)));
    }

    @Test
    void nothingIsTakenWhenSomethingIsMissing() {
        assertNull(plan(STEW, new Goods("potato", 4)));
        assertNull(plan(MASH));
    }

    @Test
    void aDishIsFoundOnlyWhenNothingElseLiesBesideIt() {
        assertEquals(MASH, discover(new Goods("potato", 2)));
        assertNull(discover(new Goods("potato", 2), new Goods("stone", 1)));
        assertNull(discover(new Goods("potato", 1)));
        assertNull(discover());
        assertEquals(MASH, discover(new Goods("potato", 2), new Goods("stone", 0)));
    }

    @Test
    void theDishWithTheMostIngredientsWins() {
        assertEquals(STEW, discover(new Goods("potato", 5)));
        assertEquals(STEW, discover(new Goods("potato", 2), new Goods("carrot", 3)));
    }

    private static int[] plan(MealDefinition meal, Goods... goods) {
        return MealMatcher.plan(meal, List.of(goods), MealMatcherTest::fits, Goods::count);
    }

    private static MealDefinition discover(Goods... goods) {
        return MealMatcher.discover(List.of(MASH, STEW), List.of(goods), MealMatcherTest::fits, Goods::count);
    }

    private static boolean fits(MealIngredient line, Goods goods) {
        return line.equals(VEGETABLES) ? List.of("potato", "carrot").contains(goods.name())
                : line.id().getPath().equals(goods.name());
    }

    private static MealIngredient line(Kind kind, String name, int count) {
        return new MealIngredient(kind, Identifier.parse("test:" + name), count);
    }

    private static MealDefinition dish(String name, MealIngredient... lines) {
        Identifier id = Identifier.parse("test:" + name);
        return new MealDefinition(id, id, 1, 200, List.of(lines), "hint");
    }
}
