package za.co.neroland.neroagriculture.kitchen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.machine.AbstractMachineBlockEntity;
import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.SideConfig;
import za.co.neroland.nerolandcore.sideconfig.SideMode;
import za.co.neroland.nerolandcore.sideconfig.SidePreset;
import za.co.neroland.nerolandcore.sideconfig.SlotGroup;
import za.co.neroland.neroagriculture.config.AgricultureConfig;
import za.co.neroland.neroagriculture.machine.SideConfigMigration;
import za.co.neroland.neroagriculture.menu.GaugeData;
import za.co.neroland.neroagriculture.registry.ModBlockEntities;
import za.co.neroland.neroagriculture.registry.ModItems;

/**
 * Cooks one batch after another. Left alone it cooks whatever its own ingredients make. With a dish picked from the
 * Cookbook it holds, it cooks that dish and also takes ingredients from the Pantries of its kitchen.
 */
public final class GalleyStoveBlockEntity extends AbstractMachineBlockEntity implements WorldlyContainer, MenuProvider {
    public static final int INGREDIENTS = 6;
    public static final int WRAPS = 6;
    public static final int BOOK = 7;
    public static final int OUTPUT = 8;
    public static final int SIZE = 9;

    public static final int STATUS_IDLE = 0;
    public static final int STATUS_COOKING = 1;
    public static final int STATUS_NO_POWER = 2;
    public static final int STATUS_OUTPUT_FULL = 3;
    public static final int STATUS_MISSING = 4;
    public static final int STATUS_NO_WRAPS = 5;
    public static final int STATUS_NO_DISH = 6;

    /** Progress, energy, status, picked dish + 1, dish on the stove + 1, Prep Counters. */
    public static final int DATA_COUNT = 6;

    private static final int CHECK_EVERY = 10;
    private static final int SURVEY_EVERY = 40;
    private static final int RESTART_TICKS = 40;
    private static final int[] SLOTS = {0, 1, 2, 3, 4, 5, WRAPS, OUTPUT};

    /** What the next batch is and what it takes from which stack. */
    private record Batch(MealDefinition meal, List<Source> sources, int[] taken, boolean packed) { }

    private record Source(Container container, int slot) {
        ItemStack stack() { return container.getItem(slot); }
    }

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    @Nullable private Identifier picked;
    @Nullable private Identifier cooking;
    private int progress;
    private int status = STATUS_IDLE;
    private KitchenNetwork kitchen = KitchenNetwork.NONE;
    @Nullable private Batch batch;
    private int untilCheck;
    private int untilSurvey;
    /** Out of power: cooking goes on once there is enough for a while, so a weak supply does not make the stove flicker. */
    private boolean starved;

    private final ContainerData menuData = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> GaugeData.permille(progress, batch == null ? 1 : cookTicks(batch.meal()));
                case 1 -> GaugeData.permille(getEnergy().getAmount(), getEnergy().getCapacity());
                case 2 -> status;
                case 3 -> indexOf(picked) + 1;
                case 4 -> batch == null ? 0 : indexOf(batch.meal().id()) + 1;
                case 5 -> kitchen.counters();
                default -> 0;
            };
        }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return DATA_COUNT; }
    };

    public GalleyStoveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GALLEY_STOVE.get(), pos, state, AgricultureConfig.MACHINE_ENERGY_CAPACITY.get(),
                AgricultureConfig.MACHINE_ENERGY_RATE.get(), 0, stack -> null);
        installSideConfig(SideConfig.builder()
                .channel(Channel.ITEM, SlotGroup.of("input", 0, 1, 2, 3, 4, 5, WRAPS), SlotGroup.of("output", OUTPUT))
                .channel(Channel.ENERGY)
                .defaultPreset(SidePreset.PROCESSOR)
                .allow(Channel.ENERGY, SideMode.OUTPUT, false).build())
                .withItems(() -> this);
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new GalleyStoveMenu(id, inventory, this, GaugeData.withRaw(menuData,
                () -> getEnergy().getAmount(), () -> getEnergy().getCapacity()));
    }

    // --- cooking -------------------------------------------------------------------------------------------------

    public static void tick(Level level, BlockPos pos, BlockState state, GalleyStoveBlockEntity stove) {
        AbstractMachineBlockEntity.tick(level, pos, state, stove);
        SideConfigMigration.tick(stove);
        if (level instanceof ServerLevel server) stove.cook(server);
    }

    private void cook(ServerLevel level) {
        if (--untilSurvey <= 0) {
            kitchen = KitchenNetwork.survey(level, worldPosition);
            untilSurvey = SURVEY_EVERY;
        }
        if (--untilCheck <= 0) check(level);
        if (batch != null) {
            int energy = AgricultureConfig.KITCHEN_ENERGY_PER_TICK.get();
            long wanted = starved ? Math.min(getEnergy().getCapacity(), (long) energy * RESTART_TICKS) : energy;
            starved = getEnergy().getAmount() < wanted || getEnergy().extract(energy, true) < energy;
            if (starved) {
                status = STATUS_NO_POWER;
            } else {
                getEnergy().extract(energy, false);
                status = STATUS_COOKING;
                progress++;
                setChanged();
                if (progress >= cookTicks(batch.meal())) finish(level);
            }
        }
        boolean lit = status == STATUS_COOKING;
        BlockState state = getBlockState();
        if (state.getValue(BlockStateProperties.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(BlockStateProperties.LIT, lit), 3);
        }
    }

    private int cookTicks(MealDefinition meal) {
        return KitchenRules.cookTicks(meal.ticks(), kitchen.counters());
    }

    /** Looks again at what can be cooked. A different dish starts from the beginning. */
    private void check(ServerLevel level) {
        untilCheck = CHECK_EVERY;
        batch = plan(MealCatalog.forServer(level.getServer()));
        Identifier dish = batch == null ? null : batch.meal().id();
        // Part of the kitchen may still be loading: the dish goes on when it is there.
        if (dish == null && cooking != null && kitchen.cut()) return;
        if (dish == null || !dish.equals(cooking)) progress = 0;
        cooking = dish;
    }

    @Nullable
    private Batch plan(Map<Identifier, MealDefinition> meals) {
        if (picked != null && !CookbookItem.known(items.get(BOOK)).knows(picked)) picked = null;
        MealDefinition wanted = picked == null ? null : meals.get(picked);
        List<Source> sources = sources(wanted != null);
        List<ItemStack> stacks = sources.stream().map(Source::stack).toList();
        MealDefinition meal = wanted != null ? wanted
                : MealMatcher.discover(meals.values(), stacks, KitchenItems::matches, ItemStack::getCount);
        if (meal == null) {
            status = stacks.stream().allMatch(ItemStack::isEmpty) ? STATUS_IDLE : STATUS_NO_DISH;
            return null;
        }
        int[] taken = MealMatcher.plan(meal, stacks, KitchenItems::matches, ItemStack::getCount);
        if (taken == null) {
            status = STATUS_MISSING;
            return null;
        }
        boolean packed = !items.get(WRAPS).isEmpty() && KitchenItems.canPack(meal);
        if (packed && items.get(WRAPS).getCount() < meal.serves()) {
            status = STATUS_NO_WRAPS;
            return null;
        }
        if (!fits(KitchenItems.result(meal, packed))) {
            status = STATUS_OUTPUT_FULL;
            return null;
        }
        return new Batch(meal, sources, taken, packed);
    }

    private List<Source> sources(boolean pantries) {
        List<Source> sources = new ArrayList<>();
        for (int slot = 0; slot < INGREDIENTS; slot++) sources.add(new Source(this, slot));
        if (pantries) {
            for (PantryBlockEntity pantry : kitchen.pantries()) {
                if (pantry.isRemoved()) continue;
                for (int slot = 0; slot < pantry.getContainerSize(); slot++) sources.add(new Source(pantry, slot));
            }
        }
        return sources;
    }

    private boolean fits(ItemStack made) {
        ItemStack out = items.get(OUTPUT);
        return out.isEmpty() || ItemStack.isSameItemSameComponents(out, made)
                && out.getCount() + made.getCount() <= out.getMaxStackSize();
    }

    private void finish(ServerLevel level) {
        // Somebody may have taken an ingredient since the last look, so the batch is worked out afresh.
        Identifier dish = cooking;
        check(level);
        if (batch == null || !batch.meal().id().equals(dish)) return;
        Batch done = batch;
        progress = 0;
        for (int i = 0; i < done.taken().length; i++) {
            if (done.taken()[i] > 0) {
                Source source = done.sources().get(i);
                source.container().removeItem(source.slot(), done.taken()[i]);
            }
        }
        if (done.packed()) items.get(WRAPS).shrink(done.meal().serves());
        ItemStack made = KitchenItems.result(done.meal(), done.packed());
        if (items.get(OUTPUT).isEmpty()) items.set(OUTPUT, made);
        else items.get(OUTPUT).grow(made.getCount());
        if (items.get(BOOK).is(ModItems.COOKBOOK.get())) {
            CookbookItem.teach(items.get(BOOK), KnownMeals.EMPTY.with(done.meal().id()));
        }
        setChanged();
        check(level);
    }

    // --- the Cookbook --------------------------------------------------------------------------------------------

    private static int indexOf(@Nullable Identifier dish) {
        if (dish == null) return -1;
        int index = 0;
        for (Identifier id : MealCatalog.current().keySet()) {
            if (id.equals(dish)) return index;
            index++;
        }
        return -1;
    }

    /** Picks the dish at this place in the list of dishes, or none for -1. Only a dish the book here knows. */
    boolean pick(int index) {
        Identifier dish = null;
        if (index >= 0) {
            dish = MealCatalog.current().keySet().stream().skip(index).findFirst().orElse(null);
            if (dish == null || !CookbookItem.known(items.get(BOOK)).knows(dish)) return false;
        }
        picked = dish;
        untilCheck = 0;
        setChanged();
        return true;
    }

    /** The same, by the dish itself. */
    public boolean pick(Identifier dish) {
        int index = java.util.List.copyOf(MealCatalog.current().keySet()).indexOf(dish);
        return index >= 0 && pick(index);
    }

    @Nullable public Identifier picked() { return picked; }
    public int status() { return status; }

    // --- contents -----------------------------------------------------------------------------------------------

    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack out = ContainerHelper.removeItem(items, slot, amount);
        if (!out.isEmpty()) {
            untilCheck = 0;
            setChanged();
        }
        return out;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        untilCheck = 0;
        return ContainerHelper.takeItem(items, slot);
    }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        untilCheck = 0;
        setChanged();
    }
    @Override public boolean stillValid(Player player) {
        return !isRemoved() && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5) <= 64.0;
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case WRAPS -> stack.is(ModItems.RATION_WRAP.get());
            case BOOK -> stack.is(ModItems.COOKBOOK.get());
            case OUTPUT -> false;
            default -> KitchenItems.isIngredient(stack);
        };
    }
    @Override public int[] getSlotsForFace(Direction side) { return SLOTS.clone(); }

    /** A pipe keeps each ingredient in one slot, so one crop cannot fill the whole stove. */
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        if (slot == BOOK || !canPlaceItem(slot, stack)) return false;
        for (int other = 0; slot < INGREDIENTS && other < INGREDIENTS; other++) {
            if (other != slot && ItemStack.isSameItemSameComponents(items.get(other), stack)) return false;
        }
        return true;
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot == OUTPUT; }
    @Override public void clearContent() { items.clear(); setChanged(); }

    /** Breaking or replacing the stove, whatever the cause, drops the contents. */
    //? if >=1.21.5 {
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
    //?} else {
    /*// Before 1.21.5 there is no block-entity removal hook; the block's onRemove calls this.
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
    *///?}
        if (this.level instanceof ServerLevel) net.minecraft.world.Containers.dropContents(this.level, pos, this);
    }

    //? if >=1.21.6 {
    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    //?} else {
    /*@Override protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ValueOutput output = ValueOutput.of(tag, registries);
        ContainerHelper.saveAllItems(output.tag(), items, output.registries());
    *///?}
        output.putInt("Progress", progress);
        output.putString("Dish", picked == null ? "" : picked.toString());
        output.putString("Cooking", cooking == null ? "" : cooking.toString());
        SideConfigMigration.save(output);
    }

    //? if >=1.21.6 {
    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        SideConfigMigration.load(this, input);
        ContainerHelper.loadAllItems(input, items);
    //?} else {
    /*@Override protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ValueInput input = ValueInput.of(tag, registries);
        SideConfigMigration.load(this, input);
        ContainerHelper.loadAllItems(input.tag(), items, input.registries());
    *///?}
        progress = Math.max(0, input.getIntOr("Progress", 0));
        picked = dish(input.getStringOr("Dish", ""));
        cooking = dish(input.getStringOr("Cooking", ""));
    }

    @Nullable private static Identifier dish(String saved) {
        return saved.isEmpty() ? null : Identifier.tryParse(saved);
    }
}
