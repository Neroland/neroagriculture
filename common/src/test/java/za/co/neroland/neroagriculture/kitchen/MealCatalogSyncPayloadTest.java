package za.co.neroland.neroagriculture.kitchen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;

import org.junit.jupiter.api.Test;

class MealCatalogSyncPayloadTest {
    @Test
    void theDishesArriveAsTheyWereSent() {
        MealCatalogSyncPayload payload = new MealCatalogSyncPayload(List.of(
                dish("stew", new MealIngredient(MealIngredient.Kind.SPECIES, Identifier.parse("test:sunfruit"), 2),
                        new MealIngredient(MealIngredient.Kind.TAG, Identifier.parse("c:crops"), 16)),
                dish("mash", new MealIngredient(MealIngredient.Kind.ITEM, Identifier.parse("minecraft:potato"), 1))));
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        MealCatalogSyncPayload.STREAM_CODEC.encode(buffer, payload);
        assertEquals(payload, MealCatalogSyncPayload.STREAM_CODEC.decode(buffer));
        assertEquals(0, buffer.readableBytes());
        buffer.release();
    }

    @Test
    void refusesMoreThanItCanSend() {
        MealIngredient potato = new MealIngredient(MealIngredient.Kind.ITEM, Identifier.parse("minecraft:potato"), 1);
        List<MealDefinition> many = new ArrayList<>();
        for (int i = 0; i <= MealCatalog.MAX_MEALS; i++) many.add(dish("dish_" + i, potato));
        assertThrows(IllegalArgumentException.class, () -> new MealCatalogSyncPayload(many));
        assertThrows(IllegalArgumentException.class, () -> dish("a".repeat(200), potato));
    }

    private static MealDefinition dish(String name, MealIngredient... lines) {
        Identifier id = Identifier.parse("test:" + name);
        return new MealDefinition(id, id, 4, 300, List.of(lines), "meal.test.hint");
    }
}
