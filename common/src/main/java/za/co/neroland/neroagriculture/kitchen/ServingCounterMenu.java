package za.co.neroland.neroagriculture.kitchen;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.neroagriculture.menu.GaugeData;
import za.co.neroland.neroagriculture.network.AgricultureNetwork;
import za.co.neroland.neroagriculture.registry.ModMenuTypes;

/** The Serving Counter's screen: its owner stocks it and sets the price, everybody else buys. */
public final class ServingCounterMenu extends KitchenMenu {
    /** Buttons 0 to 5 change the price by these amounts. */
    public static final int[] PRICE_STEPS = {-100, -10, -1, 1, 10, 100};
    /** Who gets the money: the owner, then each of their companies. */
    public static final int PAYEE = 6;
    /** Buttons from here on buy the dish in that slot. */
    public static final int BUY = 16;

    private final ContainerData data;
    private final boolean manage;
    private final int seenPrice;

    public ServingCounterMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(ServingCounterBlockEntity.SIZE) {
            @Override public boolean canPlaceItem(int slot, ItemStack stack) {
                return slot < ServingCounterBlockEntity.DISHES
                        && (KitchenItems.isMeal(stack) || KitchenItems.isFood(stack));
            }
        }, new SimpleContainerData(ServingCounterBlockEntity.DATA_COUNT), false);
    }

    public ServingCounterMenu(int id, Inventory inventory, Container counter, ContainerData data, boolean manage) {
        super(ModMenuTypes.SERVING_COUNTER.get(), id, inventory, counter, ServingCounterBlockEntity.SIZE);
        checkContainerDataCount(data, ServingCounterBlockEntity.DATA_COUNT);
        this.data = data;
        this.manage = manage;
        this.seenPrice = counter instanceof ServingCounterBlockEntity open ? open.price() : 0;
        for (int slot = 0; slot < ServingCounterBlockEntity.DISHES; slot++) {
            slot(slot, 8 + slot % 3 * 18, 24 + slot / 3 * 18, this::manages, ALWAYS);
        }
        for (int slot = 0; slot < ServingCounterBlockEntity.TILL; slot++) {
            slot(ServingCounterBlockEntity.DISHES + slot, 116 + slot * 18, 60, this::manages, this::manages);
        }
        inventory(inventory, 8, 98);
        addDataSlots(data);
    }

    public boolean manages() { return (data.get(0) & ServingCounterBlockEntity.FLAG_MANAGE) != 0; }
    /** Whether a currency provider is there; without one every dish is free for players. */
    public boolean credits() { return (data.get(0) & ServingCounterBlockEntity.FLAG_CREDITS) != 0; }
    public int price() { return data.get(1); }
    public long sold() { return GaugeData.join(data.get(2), data.get(3)); }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (!(kitchen instanceof ServingCounterBlockEntity counter) || !(player instanceof ServerPlayer buyer)) return false;
        if (manage && id == PAYEE) {
            if (!counter.nextPayee(buyer)) return false;
            CounterPayeePayload payee = counter.payeeFor(containerId, buyer);
            if (payee != null) AgricultureNetwork.sendToPlayer(buyer, payee);
            return true;
        }
        if (manage) {
            if (id < 0 || id >= PRICE_STEPS.length) return false;
            counter.changePrice(PRICE_STEPS[id]);
            return true;
        }
        ServingCounterBlockEntity.Sale sale = counter.sell(buyer, id - BUY, seenPrice);
        switch (sale) {
            case SOLD, GONE -> { }
            case TOO_POOR -> CookbookItem.say(buyer, Component.translatable("message.neroagriculture.counter.too_poor"));
            case CLOSED -> {
                // The price moved or the counter changed hands: the buyer looks again before paying.
                buyer.closeContainer();
                CookbookItem.say(buyer, Component.translatable("message.neroagriculture.counter.changed"));
            }
        }
        return sale == ServingCounterBlockEntity.Sale.SOLD;
    }
}
