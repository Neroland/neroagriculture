package za.co.neroland.neroagriculture.kitchen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.content.SpeciesVariant;
import za.co.neroland.neroagriculture.registry.ModDataComponents;
import za.co.neroland.neroagriculture.registry.ModItems;

/** What a stack is worth to a kitchen. */
public final class KitchenItems {
    /** Every fresh and packed meal, other mods' dishes included when they join the tag. */
    public static final TagKey<Item> MEALS = tag("meals");
    public static final TagKey<Item> PACKED_MEALS = tag("packed_meals");

    private KitchenItems() { }

    private static TagKey<Item> tag(String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, path));
    }

    public static boolean matches(MealIngredient line, ItemStack stack) {
        if (stack.isEmpty()) return false;
        return switch (line.kind()) {
            case SPECIES -> {
                if (!stack.is(ModItems.ENGINEERED_FOOD.get()) && !stack.is(ModItems.ALIEN_PRODUCE.get())) yield false;
                SpeciesVariant variant = ModDataComponents.SPECIES_VARIANT.get(stack);
                yield variant != null && variant.species().equals(line.id());
            }
            case ITEM -> BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(line.id());
            case TAG -> stack.is(TagKey.create(Registries.ITEM, line.id()));
        };
    }

    /** Whether any dish of this server uses the stack. A client asks the dishes the server sent it. */
    public static boolean isIngredient(ItemStack stack) {
        java.util.Collection<MealDefinition> meals = MealCatalog.current().values();
        if (meals.isEmpty()) meals = ClientMealCatalog.meals();
        for (MealDefinition meal : meals) {
            for (MealIngredient line : meal.ingredients()) {
                if (matches(line, stack)) return true;
            }
        }
        return false;
    }

    public static boolean isFood(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.has(net.minecraft.core.component.DataComponents.FOOD);
        //?} else {
        /*return stack.isEdible();
        *///?}
    }

    public static boolean isMeal(ItemStack stack) {
        return stack.is(MEALS) || stack.is(PACKED_MEALS);
    }

    /** What a finished batch puts in the output slot; packed when it was cooked with Ration Wraps. */
    public static ItemStack result(MealDefinition meal, boolean packed) {
        Identifier id = meal.result();
        if (packed) {
            Item wrapped = ModItems.packed(id);
            if (wrapped != null) return new ItemStack(wrapped, meal.serves());
        }
        return new ItemStack(BuiltInRegistries.ITEM.getValue(id), meal.serves());
    }

    /** Whether a dish can be packed at all. */
    public static boolean canPack(MealDefinition meal) {
        return ModItems.packed(meal.result()) != null;
    }
}
