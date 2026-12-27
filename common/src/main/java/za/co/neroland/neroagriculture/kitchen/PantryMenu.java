package za.co.neroland.neroagriculture.kitchen;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.neroagriculture.registry.ModMenuTypes;

public final class PantryMenu extends KitchenMenu {
    public PantryMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(PantryBlockEntity.SIZE) {
            @Override public boolean canPlaceItem(int slot, ItemStack stack) {
                return KitchenItems.isFood(stack) || KitchenItems.isIngredient(stack);
            }
        });
    }

    public PantryMenu(int id, Inventory inventory, Container pantry) {
        super(ModMenuTypes.PANTRY.get(), id, inventory, pantry, PantryBlockEntity.SIZE);
        for (int slot = 0; slot < PantryBlockEntity.SIZE; slot++) {
            slot(slot, 8 + slot % 9 * 18, 22 + slot / 9 * 18, ALWAYS, ALWAYS);
        }
        inventory(inventory, 8, 92);
    }
}
