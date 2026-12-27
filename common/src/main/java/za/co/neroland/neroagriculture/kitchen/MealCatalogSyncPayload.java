package za.co.neroland.neroagriculture.kitchen;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;

/** The server's dishes, for the Cookbook and the stove's screen. It carries recipes and no player. */
public record MealCatalogSyncPayload(List<MealDefinition> meals) implements CustomPacketPayload {
    private static final int MAX_ID_LENGTH = MealIngredient.MAX_ID_LENGTH;
    //? if >=1.20.5 {
    public static final Type<MealCatalogSyncPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
            NeroAgricultureCommon.MOD_ID, "meal_catalog"));
    //?} else {
    /*public static final Type<MealCatalogSyncPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
            NeroAgricultureCommon.MOD_ID, "meal_catalog"), MealCatalogSyncPayload.class);
    *///?}
    public static final StreamCodec<RegistryFriendlyByteBuf, MealCatalogSyncPayload> STREAM_CODEC =
            StreamCodec.of(MealCatalogSyncPayload::write, MealCatalogSyncPayload::read);

    public MealCatalogSyncPayload {
        meals = List.copyOf(meals);
        if (meals.size() > MealCatalog.MAX_MEALS) throw new IllegalArgumentException("Too many dishes");
    }

    public static MealCatalogSyncPayload from(Collection<MealDefinition> meals) {
        return new MealCatalogSyncPayload(List.copyOf(meals));
    }

    private static void write(RegistryFriendlyByteBuf buffer, MealCatalogSyncPayload payload) {
        buffer.writeVarInt(payload.meals.size());
        for (MealDefinition meal : payload.meals) {
            buffer.writeUtf(meal.id().toString(), MAX_ID_LENGTH);
            buffer.writeUtf(meal.result().toString(), MAX_ID_LENGTH);
            buffer.writeVarInt(meal.serves());
            buffer.writeVarInt(meal.ticks());
            buffer.writeUtf(meal.hintKey(), MealDefinition.MAX_KEY_LENGTH);
            buffer.writeVarInt(meal.ingredients().size());
            for (MealIngredient line : meal.ingredients()) {
                buffer.writeEnum(line.kind());
                buffer.writeUtf(line.id().toString(), MAX_ID_LENGTH);
                buffer.writeVarInt(line.count());
            }
        }
    }

    private static MealCatalogSyncPayload read(RegistryFriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count < 0 || count > MealCatalog.MAX_MEALS) throw new IllegalArgumentException("Invalid dish count " + count);
        List<MealDefinition> meals = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            Identifier id = Identifier.parse(buffer.readUtf(MAX_ID_LENGTH));
            Identifier result = Identifier.parse(buffer.readUtf(MAX_ID_LENGTH));
            int serves = buffer.readVarInt();
            int ticks = buffer.readVarInt();
            String hint = buffer.readUtf(MealDefinition.MAX_KEY_LENGTH);
            int lines = buffer.readVarInt();
            if (lines < 0 || lines > MealDefinition.MAX_INGREDIENTS) {
                throw new IllegalArgumentException("Invalid ingredient count " + lines);
            }
            List<MealIngredient> ingredients = new ArrayList<>(lines);
            for (int line = 0; line < lines; line++) {
                ingredients.add(new MealIngredient(buffer.readEnum(MealIngredient.Kind.class),
                        Identifier.parse(buffer.readUtf(MAX_ID_LENGTH)), buffer.readVarInt()));
            }
            meals.add(new MealDefinition(id, result, serves, ticks, ingredients, hint));
        }
        return new MealCatalogSyncPayload(meals);
    }

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
