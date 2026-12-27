package za.co.neroland.neroagriculture.kitchen;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.neroagriculture.menu.GaugeData;
import za.co.neroland.neroagriculture.registry.ModItems;
import za.co.neroland.neroagriculture.registry.ModMenuTypes;

/** The Galley Stove's screen. A button press picks a dish: 0 for none, else the dish's place in the list plus one. */
public final class GalleyStoveMenu extends KitchenMenu {
    public static final int SYNCED_COUNT = GalleyStoveBlockEntity.DATA_COUNT + GaugeData.splitSlots(2);

    private final ContainerData data;

    public GalleyStoveMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(GalleyStoveBlockEntity.SIZE) {
            @Override public boolean canPlaceItem(int slot, ItemStack stack) {
                return switch (slot) {
                    case GalleyStoveBlockEntity.WRAPS -> stack.is(ModItems.RATION_WRAP.get());
                    case GalleyStoveBlockEntity.BOOK -> stack.is(ModItems.COOKBOOK.get());
                    case GalleyStoveBlockEntity.OUTPUT -> false;
                    default -> KitchenItems.isIngredient(stack);
                };
            }
        }, new SimpleContainerData(SYNCED_COUNT));
    }

    public GalleyStoveMenu(int id, Inventory inventory, Container stove, ContainerData data) {
        super(ModMenuTypes.GALLEY_STOVE.get(), id, inventory, stove, GalleyStoveBlockEntity.SIZE);
        checkContainerDataCount(data, SYNCED_COUNT);
        this.data = data;
        for (int slot = 0; slot < GalleyStoveBlockEntity.INGREDIENTS; slot++) {
            slot(slot, 8 + slot % 3 * 18, 34 + slot / 3 * 18, ALWAYS, ALWAYS);
        }
        slot(GalleyStoveBlockEntity.WRAPS, 74, 52, ALWAYS, ALWAYS);
        slot(GalleyStoveBlockEntity.BOOK, 152, 52, ALWAYS, ALWAYS);
        slot(GalleyStoveBlockEntity.OUTPUT, 116, 43, ALWAYS, ALWAYS);
        inventory(inventory, 8, 98);
        addDataSlots(data);
    }

    /** Progress as a share of {@link GaugeData#SCALE}. */
    public int progress() { return data.get(0); }
    public int energy() { return data.get(1); }
    public int status() { return data.get(2); }
    /** The picked dish's place in the synced list, or -1. */
    public int picked() { return data.get(3) - 1; }
    public int cooking() { return data.get(4) - 1; }
    public int counters() { return data.get(5); }
    public long energyStored() {
        return GaugeData.join(data.get(GalleyStoveBlockEntity.DATA_COUNT), data.get(GalleyStoveBlockEntity.DATA_COUNT + 1));
    }
    public long energyCapacity() {
        return GaugeData.join(data.get(GalleyStoveBlockEntity.DATA_COUNT + 2), data.get(GalleyStoveBlockEntity.DATA_COUNT + 3));
    }

    /** What the Cookbook in the stove knows. */
    public KnownMeals known() { return CookbookItem.known(kitchen.getItem(GalleyStoveBlockEntity.BOOK)); }

    @Override public boolean clickMenuButton(Player player, int id) {
        // The button number travels as one byte, and a full list has more dishes than half of that.
        return kitchen instanceof GalleyStoveBlockEntity stove && stove.pick((id & 0xFF) - 1);
    }

    @Override public void removed(Player player) {
        super.removed(player);
        if (player instanceof ServerPlayer cook) {
            CookbookItem.checkHeadChef(cook, kitchen.getItem(GalleyStoveBlockEntity.BOOK));
        }
    }
}
