package za.co.neroland.neroagriculture.menu;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerolandcore.upgrade.HintedSlot;

/**
 * An upgrade-module slot: placement follows the machine's own {@code canPlaceItem}, and while empty the slot
 * explains on hover which modules this machine uses (Core {@link HintedSlot}). The hint is fixed text, built
 * per machine by the menu, so it is safe on a dedicated server.
 */
public final class ModuleSlot extends Slot implements HintedSlot {
    private final Supplier<List<Component>> hint;

    public ModuleSlot(Container container, int index, int x, int y, Supplier<List<Component>> hint) {
        //? if >=26.4 {
        super(container, index, x, y, Slot.Section.CONTAINER);
        //?} else {
        /*super(container, index, x, y);
        *///?}
        this.hint = hint;
    }

    @Override public boolean mayPlace(ItemStack stack) { return container.canPlaceItem(getContainerSlot(), stack); }

    @Override public List<Component> slotHint() { return hint.get(); }
}
