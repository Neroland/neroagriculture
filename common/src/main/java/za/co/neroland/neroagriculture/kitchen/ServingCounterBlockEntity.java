package za.co.neroland.neroagriculture.kitchen;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.economy.Business;
import za.co.neroland.nerolandcore.economy.Businesses;
import za.co.neroland.nerolandcore.economy.CoreCurrencies;
import za.co.neroland.nerolandcore.economy.CurrencyApi;
import za.co.neroland.nerolandcore.protection.ClaimChecks;
import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.automation.AutomationOwner;
import za.co.neroland.neroagriculture.automation.ErasedOwners;
import za.co.neroland.neroagriculture.config.AgricultureConfig;
import za.co.neroland.neroagriculture.menu.GaugeData;
import za.co.neroland.neroagriculture.network.AgricultureNetwork;
import za.co.neroland.neroagriculture.progression.AgricultureMilestones;
import za.co.neroland.neroagriculture.registry.ModBlockEntities;

/**
 * Sells dishes for its owner. Players pay in credits when a currency provider is there, villagers in emeralds that
 * collect in the till. It counts what was sold and never notes who bought it.
 */
public final class ServingCounterBlockEntity extends KitchenStorageBlockEntity implements AutomationOwner.Owned {
    public static final int DISHES = 9;
    public static final int TILL = 3;
    public static final int SIZE = DISHES + TILL;

    public static final int FLAG_MANAGE = 1;
    public static final int FLAG_CREDITS = 2;
    /** Flags, price, dishes sold (split pair). */
    public static final int DATA_COUNT = 2 + GaugeData.splitSlots(1);

    private static final int GUESTS_EVERY = 100;
    private static final int DEFAULT_PRICE = 10;

    /** What came of an attempt to buy a dish. */
    public enum Sale { SOLD, GONE, TOO_POOR, CLOSED }

    @Nullable private UUID owner;
    /** When the owner took the counter over, so that an earlier erasure does not take it away again. */
    private long ownedSince;
    /** The company the owner lets their customers pay, or null when they keep the money themselves. */
    @Nullable private UUID company;
    /** For show: gives its dishes away, belongs to nobody and counts nothing. */
    private boolean exhibit;
    private int price = DEFAULT_PRICE;
    private long sold;
    private long guestDay;
    private int guestsToday;
    private int untilGuests = GUESTS_EVERY;

    public ServingCounterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SERVING_COUNTER.get(), pos, state, SIZE);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ServingCounterBlockEntity counter) {
        if (--counter.untilGuests > 0 || !(level instanceof ServerLevel server)) return;
        counter.untilGuests = GUESTS_EVERY;
        Guests.invite(server, counter);
    }

    // --- owner --------------------------------------------------------------------------------------------------

    @Override public @Nullable UUID automationOwner() { return owner; }
    @Override public void clearAutomationOwner() { setOwner(null); }

    public void setOwner(@Nullable UUID owner) {
        this.owner = AutomationOwner.trackingEnabled() ? owner : null;
        ownedSince = this.owner == null ? 0L : System.currentTimeMillis();
        company = null;
        setChanged();
    }

    /** Turns this into a counter for show, as in the gallery and the demo world. */
    public void setExhibit() {
        exhibit = true;
        setOwner(null);
        price = 0;
        setChanged();
    }

    /** The owner runs the counter. One without an owner belongs to the next player who may use this ground. */
    private boolean manages(Player player) {
        if (exhibit || player.isSpectator()) return false;
        if (!AutomationOwner.trackingEnabled()) return true;
        if (owner == null && player instanceof ServerPlayer claimer && level instanceof ServerLevel server
                && ClaimChecks.mayInteract(claimer, server, worldPosition)) {
            setOwner(claimer.getUUID());
        }
        return player.getUUID().equals(owner);
    }

    /** Whether this player may say who gets the money: only the owner, and only where there are companies. */
    private boolean choosesPayee(Player player) {
        return owner != null && owner.equals(player.getUUID()) && Businesses.available();
    }

    /** The owner's own account, then each of their companies in turn. */
    boolean nextPayee(ServerPlayer player) {
        if (!choosesPayee(player)) return false;
        setCompany(Businesses.next(owner, company));
        return true;
    }

    /** Whom a customer pays: the company the owner chose while they belong to it, and the owner otherwise. */
    @Nullable UUID payee() { return owner == null ? null : Businesses.payee(owner, company); }

    void setCompany(@Nullable UUID account) {
        company = account;
        setChanged();
    }

    /** What the owner's screen says about the money; empty for everybody else, who is never told. */
    @Nullable CounterPayeePayload payeeFor(int menuId, Player player) {
        return choosesPayee(player)
                ? new CounterPayeePayload(menuId, Businesses.chosen(owner, company).map(Business::name).orElse("")) : null;
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        boolean manage = manages(player);
        CounterPayeePayload payee = manage ? payeeFor(id, player) : null;
        if (payee != null && player instanceof ServerPlayer viewer) AgricultureNetwork.sendToPlayer(viewer, payee);
        ContainerData data = GaugeData.withRaw(new ContainerData() {
            @Override public int get(int index) {
                return index == 0 ? (manage ? FLAG_MANAGE : 0) | (CurrencyApi.hasRealProvider() ? FLAG_CREDITS : 0)
                        : price();
            }
            @Override public void set(int index, int value) { }
            @Override public int getCount() { return 2; }
        }, () -> sold);
        return new ServingCounterMenu(id, inventory, this, data, manage);
    }

    // --- selling ------------------------------------------------------------------------------------------------

    /** The price, never above what the server allows now. */
    public int price() { return KitchenRules.price(price, 0, AgricultureConfig.RESTAURANT_MAX_PRICE.get()); }

    void changePrice(int change) {
        price = KitchenRules.price(price, change, AgricultureConfig.RESTAURANT_MAX_PRICE.get());
        setChanged();
    }

    /** Sells one dish. The buyer pays the price they saw, or nothing is sold. */
    Sale sell(ServerPlayer buyer, int slot, int seenPrice) {
        int asked = price();
        if (seenPrice != asked || owner == null && !exhibit) return Sale.CLOSED;
        if (slot < 0 || slot >= DISHES || items.get(slot).isEmpty()) return Sale.GONE;
        if (asked > 0 && CurrencyApi.hasRealProvider() && !buyer.getUUID().equals(owner)
                && !CurrencyApi.transfer(buyer.getUUID(), payee(),
                        CoreCurrencies.CREDITS, asked, NeroAgricultureCommon.MOD_ID, "restaurant_meal")) {
            return Sale.TOO_POOR;
        }
        ItemStack dish = items.get(slot).split(1);
        served();
        //? if >=26.3 {
        if (!buyer.getInventory().add(dish)) buyer.drop(dish, false, net.minecraft.util.Prediction.SERVER_ONLY);
        //?} else {
        /*if (!buyer.getInventory().add(dish)) buyer.drop(dish, false);
        *///?}
        return Sale.SOLD;
    }

    private void served() {
        if (exhibit) {
            setChanged();
            return;
        }
        sold = Math.min(GaugeData.MAX_SPLIT, sold + 1);
        setChanged();
        if (level instanceof ServerLevel server) {
            AgricultureMilestones.recordFor(server.getServer(), owner, AgricultureMilestones.FIRST_MEAL_SERVED);
        }
    }

    /** Dishes sold since the counter was placed. */
    public long sold() { return sold; }

    /** Guests who ate here today. */
    public int guestsToday() {
        return level != null && KitchenRules.day(level.getGameTime()) == guestDay ? guestsToday : 0;
    }

    /** How many different meals stand on the counter. */
    public int differentDishes() {
        Set<Item> dishes = new HashSet<>();
        for (int slot = 0; slot < DISHES; slot++) {
            if (KitchenItems.isMeal(items.get(slot))) dishes.add(items.get(slot).getItem());
        }
        return dishes.size();
    }

    /** Whether another guest may eat here today. */
    boolean hasRoomForGuest(long day, int emeralds) {
        if (exhibit) return false;
        if (day != guestDay) {
            guestDay = day;
            guestsToday = 0;
        }
        if (guestsToday >= AgricultureConfig.RESTAURANT_GUESTS_PER_DAY.get()) return false;
        int room = 0;
        for (int slot = DISHES; slot < SIZE; slot++) {
            ItemStack till = items.get(slot);
            if (till.isEmpty()) return true;
            if (till.is(Items.EMERALD)) room += till.getMaxStackSize() - till.getCount();
        }
        return room >= emeralds;
    }

    /** A guest eats one of the meals and leaves emeralds in the till. */
    void serveGuest(ServerLevel server, int emeralds) {
        int start = server.getRandom().nextInt(DISHES);
        for (int i = 0; i < DISHES; i++) {
            int slot = (start + i) % DISHES;
            if (!KitchenItems.isMeal(items.get(slot))) continue;
            items.get(slot).shrink(1);
            break;
        }
        int left = emeralds;
        for (int slot = DISHES; slot < SIZE && left > 0; slot++) {
            ItemStack till = items.get(slot);
            if (till.isEmpty()) {
                items.set(slot, new ItemStack(Items.EMERALD, left));
                left = 0;
            } else if (till.is(Items.EMERALD)) {
                int part = Math.min(left, till.getMaxStackSize() - till.getCount());
                till.grow(part);
                left -= part;
            }
        }
        guestsToday++;
        served();
        AgricultureMilestones.recordFor(server.getServer(), owner, AgricultureMilestones.FIRST_GUEST);
    }

    // --- contents -----------------------------------------------------------------------------------------------

    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot < DISHES && (KitchenItems.isMeal(stack) || KitchenItems.isFood(stack));
    }

    /** Pipes may stock the counter. Nothing but its owner's hands empties the till. */
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return false; }

    @Override protected void saveMore(ValueOutput output) {
        AutomationOwner.save(output, owner);
        if (owner != null) {
            output.putLong("OwnedSince", ownedSince);
            if (company != null) output.putString("Company", company.toString());
        }
        if (exhibit) output.putBoolean("Exhibit", true);
        output.putInt("Price", price);
        output.putLong("Sold", sold);
        output.putLong("GuestDay", guestDay);
        output.putInt("GuestsToday", guestsToday);
    }

    @Override protected void loadMore(ValueInput input) {
        owner = AutomationOwner.load(input);
        ownedSince = input.getLongOr("OwnedSince", 0L);
        company = owner == null ? null : account(input.getStringOr("Company", ""));
        exhibit = input.getBooleanOr("Exhibit", false);
        price = Math.max(0, input.getIntOr("Price", DEFAULT_PRICE));
        sold = Math.max(0L, input.getLongOr("Sold", 0L));
        guestDay = input.getLongOr("GuestDay", 0L);
        guestsToday = Math.max(0, input.getIntOr("GuestsToday", 0));
    }

    private static @Nullable UUID account(String text) {
        try {
            return text.isEmpty() ? null : UUID.fromString(text);
        } catch (IllegalArgumentException broken) {
            return null;
        }
    }

    @Override public void setRemoved() { AutomationOwner.untrack(this); super.setRemoved(); }
    @Override public void clearRemoved() {
        super.clearRemoved();
        AutomationOwner.track(this);
        if (owner != null && level instanceof ServerLevel server) {
            owner = ErasedOwners.filter(owner, ownedSince, server.getServer());
            if (owner == null) company = null;
        }
    }
}
