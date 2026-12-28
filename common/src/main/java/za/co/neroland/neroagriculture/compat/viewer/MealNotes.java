package za.co.neroland.neroagriculture.compat.viewer;

import java.util.List;
import java.util.stream.Stream;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.neroagriculture.registry.ModItems;

/**
 * What a recipe viewer says about cooked meals. Their recipes are not listed, because finding them is part of the
 * game; the note tells the player where to look instead.
 */
public final class MealNotes {

    private MealNotes() {
    }

    /** Every meal, plain and packed. */
    public static List<ItemStack> meals() {
        return Stream.concat(ModItems.MEALS.values().stream(), ModItems.PACKED_MEALS.values().stream())
                .map(entry -> new ItemStack(entry.get())).toList();
    }

    public static Component text() {
        return Component.translatable("viewer.neroagriculture.meals");
    }
}
