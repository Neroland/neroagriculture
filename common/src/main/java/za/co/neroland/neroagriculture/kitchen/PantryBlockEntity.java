package za.co.neroland.neroagriculture.kitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import za.co.neroland.neroagriculture.registry.ModBlockEntities;

/** Holds anything edible and anything a dish needs. */
public final class PantryBlockEntity extends KitchenStorageBlockEntity {
    public static final int SIZE = 27;

    public PantryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PANTRY.get(), pos, state, SIZE);
    }

    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return KitchenItems.isFood(stack) || KitchenItems.isIngredient(stack);
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new PantryMenu(id, inventory, this);
    }
}
