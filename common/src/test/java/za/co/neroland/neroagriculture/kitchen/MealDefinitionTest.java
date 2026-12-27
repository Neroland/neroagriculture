package za.co.neroland.neroagriculture.kitchen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.google.gson.JsonParser;

import net.minecraft.resources.Identifier;

import org.junit.jupiter.api.Test;

class MealDefinitionTest {
    private static final Identifier ID = Identifier.parse("test:soup");

    @Test
    void readsADishAndFillsInWhatItLeavesOut() {
        MealDefinition soup = parse("{'result':'test:soup','ingredients':[{'item':'minecraft:potato','count':2},"
                + "{'tag':'c:crops'},{'species':'test:sunfruit'}]}").definition();
        assertNotNull(soup);
        assertEquals(1, soup.serves());
        assertEquals(200, soup.ticks());
        assertEquals("meal.test.soup.hint", soup.hintKey());
        assertEquals(List.of(2, 1, 1), soup.ingredients().stream().map(MealIngredient::count).toList());
    }

    @Test
    void aBrokenDishIsRefusedWithItsName() {
        String one = "{'item':'minecraft:potato'}";
        for (String json : List.of(
                "{'ingredients':[" + one + "]}",
                "{'result':'test:soup'}",
                "{'result':'test:soup','ingredients':[]}",
                "{'result':'Not An Id','ingredients':[" + one + "]}",
                "{'result':'test:soup','ingredients':[" + one + "," + one + "]}",
                "{'result':'test:soup','ingredients':[{'item':'a:b','tag':'a:b'}]}",
                "{'result':'test:soup','ingredients':[{'count':2}]}",
                "{'result':'test:soup','ingredients':[{'item':'a:b','count':17}]}",
                "{'result':'test:soup','time':1,'ingredients':[" + one + "]}",
                "{'result':'test:soup','serves':99,'ingredients':[" + one + "]}")) {
            MealDefinitionParser.Result result = parse(json);
            assertNull(result.definition(), json);
            assertTrue(result.error().startsWith("test:soup: "), json);
        }
    }

    @Test
    void aCookbookKnowsEachDishOnce() {
        KnownMeals book = KnownMeals.EMPTY.with(ID);
        assertTrue(book.knows(ID));
        assertSame(book, book.with(ID));
        assertEquals(2, book.merge(KnownMeals.EMPTY.with(ID).with(Identifier.parse("test:pie"))).meals().size());
    }

    @Test
    void aCookbookHasALastPage() {
        KnownMeals book = KnownMeals.EMPTY;
        for (int i = 0; i < KnownMeals.MAX_MEALS + 5; i++) book = book.with(Identifier.parse("test:dish_" + i));
        assertEquals(KnownMeals.MAX_MEALS, book.meals().size());
    }

    private static MealDefinitionParser.Result parse(String json) {
        return MealDefinitionParser.parse(ID, JsonParser.parseString(json.replace('\'', '"')).getAsJsonObject());
    }
}
