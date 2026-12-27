package za.co.neroland.neroagriculture.kitchen;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/** The dishes written in a Cookbook, or the one on a Recipe Card. It names no player. */
public record KnownMeals(List<Identifier> meals) {
    public static final int MAX_MEALS = 256;
    private static final int MAX_ID_LENGTH = 128;
    public static final KnownMeals EMPTY = new KnownMeals(List.of());

    public static final Codec<KnownMeals> CODEC = Identifier.CODEC.listOf().comapFlatMap(
            list -> list.size() > MAX_MEALS || list.stream().anyMatch(id -> id.toString().length() > MAX_ID_LENGTH)
                    ? DataResult.error(() -> "Too many dishes in a cookbook, or too long a name")
                    : DataResult.success(new KnownMeals(list)), KnownMeals::meals);

    public static final StreamCodec<RegistryFriendlyByteBuf, KnownMeals> STREAM_CODEC = StreamCodec.of(
            (buffer, value) -> {
                buffer.writeVarInt(value.meals().size());
                for (Identifier id : value.meals()) buffer.writeUtf(id.toString(), MAX_ID_LENGTH);
            },
            buffer -> {
                int count = buffer.readVarInt();
                if (count < 0 || count > MAX_MEALS) throw new IllegalArgumentException("Invalid dish count " + count);
                List<Identifier> meals = new ArrayList<>(count);
                for (int i = 0; i < count; i++) meals.add(Identifier.parse(buffer.readUtf(MAX_ID_LENGTH)));
                return new KnownMeals(meals);
            });

    public KnownMeals {
        meals = List.copyOf(new LinkedHashSet<>(meals));
    }

    public boolean knows(Identifier meal) { return meals.contains(meal); }

    /** This book with one more dish; the same book when it knows the dish or is full. */
    public KnownMeals with(Identifier meal) {
        if (knows(meal) || meals.size() >= MAX_MEALS || meal.toString().length() > MAX_ID_LENGTH) return this;
        List<Identifier> next = new ArrayList<>(meals);
        next.add(meal);
        return new KnownMeals(next);
    }

    /** Everything either book knows. */
    public KnownMeals merge(KnownMeals other) {
        KnownMeals merged = this;
        for (Identifier meal : other.meals()) merged = merged.with(meal);
        return merged;
    }
}
