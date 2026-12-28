package za.co.neroland.neroagriculture.kitchen;

import java.util.function.BooleanSupplier;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** What the kitchen's menus share: their slots, the player's inventory below and shift-clicking between them. */
public abstract class KitchenMenu extends AbstractContainerMenu {
    protected static final BooleanSupplier ALWAYS = () -> true;

    protected final Container kitchen;

    protected KitchenMenu(MenuType<?> type, int id, Inventory inventory, Container kitchen, int size) {
        super(type, id);
        checkContainerSize(kitchen, size);
        this.kitchen = kitchen;
        kitchen.startOpen(inventory.player);
    }

    /** A slot that takes what the container takes, for as long as {@code open} says so. */
    protected void slot(int index, int x, int y, BooleanSupplier open, BooleanSupplier shown) {
        //? if >=26.4 {
        addSlot(new Slot(kitchen, index, x, y, Slot.Section.CONTAINER) {
        //?} else {
        /*addSlot(new Slot(kitchen, index, x, y) {
        *///?}
            @Override public boolean mayPlace(ItemStack stack) { return open.getAsBoolean() && kitchen.canPlaceItem(index, stack); }
            @Override public boolean mayPickup(Player player) { return open.getAsBoolean(); }
            @Override public boolean isActive() { return shown.getAsBoolean(); }
        });
    }

    protected void inventory(Inventory inventory, int x, int y) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                //? if >=26.4 {
                addSlot(new Slot(inventory, col + row * 9 + 9, x + col * 18, y + row * 18, Slot.Section.INVENTORY));
                //?} else {
                /*addSlot(new Slot(inventory, col + row * 9 + 9, x + col * 18, y + row * 18));
                *///?}
            }
        }
        for (int col = 0; col < 9; col++) {
            //? if >=26.4 {
            addSlot(new Slot(inventory, col, x + col * 18, y + 58, Slot.Section.HOTBAR));
            //?} else {
            /*addSlot(new Slot(inventory, col, x + col * 18, y + 58));
            *///?}
        }
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        int own = kitchen.getContainerSize();
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack current = slot.getItem();
        ItemStack copy = current.copy();
        if (index < own ? !moveItemStackTo(current, own, slots.size(), true) : !moveIntoKitchen(current, own)) {
            return ItemStack.EMPTY;
        }
        if (current.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, current);
        return copy;
    }

    /** Only into slots that take it: vanilla tops up a matching stack without asking the slot. */
    private boolean moveIntoKitchen(ItemStack stack, int own) {
        boolean moved = false;
        for (boolean topUp : new boolean[] {true, false}) {
            for (int i = 0; i < own && !stack.isEmpty(); i++) {
                Slot slot = slots.get(i);
                if (slot.hasItem() == topUp && slot.mayPlace(stack)) moved |= moveItemStackTo(stack, i, i + 1, false);
            }
        }
        return moved;
    }

    @Override public boolean stillValid(Player player) { return kitchen.stillValid(player); }

    @Override public void removed(Player player) {
        super.removed(player);
        kitchen.stopOpen(player);
    }
}
