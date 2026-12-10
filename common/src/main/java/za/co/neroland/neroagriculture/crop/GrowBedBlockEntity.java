package za.co.neroland.neroagriculture.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import za.co.neroland.neroagriculture.config.AgricultureConfig;
import za.co.neroland.neroagriculture.content.FragmentTier;
import za.co.neroland.neroagriculture.fertiliser.FertilisableBed;
import za.co.neroland.neroagriculture.fertiliser.FertiliserDose;
import za.co.neroland.neroagriculture.fertiliser.FertiliserType;
import za.co.neroland.neroagriculture.fluid.ModFluids;
import za.co.neroland.neroagriculture.machine.SideConfigMigration;
import za.co.neroland.neroagriculture.registry.ModBlockEntities;
import za.co.neroland.nerolandcore.fluid.FluidBuffer;
import za.co.neroland.nerolandcore.fluid.NeroFluidStorage;
import za.co.neroland.nerolandcore.machine.AbstractMachineBlockEntity;
import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.SideConfig;
import za.co.neroland.nerolandcore.sideconfig.SideMode;
import za.co.neroland.nerolandcore.sideconfig.SidePreset;

/** Persistent NF/nutrient storage exposed through Core's cross-loader capabilities. */
public final class GrowBedBlockEntity extends AbstractMachineBlockEntity
        implements FertilisableBed, WorldlyContainer, MenuProvider,
        za.co.neroland.neroagriculture.automation.AutomationOwner.Owned {
    public static final int SEED_SLOT = 0;
    public static final int OUTPUT_START = 1;
    public static final int SLOT_COUNT = 5;
    private static final int[] SLOTS = {0, 1, 2, 3, 4};
    /** Half a second between blocked-reason recomputes; the status line does not need per-tick precision. */
    private static final int REASON_REFRESH_TICKS = 10;
    private final FluidBuffer nutrient;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int plantTimer;
    private int blockedReason = za.co.neroland.neroagriculture.menu.GrowBedMenu.NO_CROP;
    private long blockedReasonTick = Long.MIN_VALUE;
    @org.jetbrains.annotations.Nullable private FertiliserDose speedDose;
    @org.jetbrains.annotations.Nullable private FertiliserDose yieldDose;
    /** Placing player (progression owner for the crop above); opt-out via {@code automation.track_owner}. */
    @org.jetbrains.annotations.Nullable private java.util.UUID owner;

    public GrowBedBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GROW_BED.get(), pos, state, AgricultureConfig.MACHINE_ENERGY_CAPACITY.get(),
                AgricultureConfig.MACHINE_ENERGY_RATE.get(), 0, stack -> null);
        this.nutrient = new FluidBuffer(AgricultureConfig.MACHINE_FLUID_CAPACITY.get(), this::setChanged);
        this.nutrientView = new za.co.neroland.neroagriculture.fluid.NutrientOnlyTank(this.nutrient);
        installSideConfig(SideConfig.builder()
                .channel(Channel.ITEM, za.co.neroland.nerolandcore.sideconfig.SlotGroup.of("input", SEED_SLOT),
                        za.co.neroland.nerolandcore.sideconfig.SlotGroup.of("output", 1, 2, 3, 4))
                .channel(Channel.ENERGY).channel(Channel.FLUID)
                .defaultPreset(SidePreset.PROCESSOR)
                // Nutrient goes in through every face, the bottom included, so a duct run underneath works.
                .preset(Channel.FLUID, SidePreset.ALL_INPUT)
                .allow(Channel.ENERGY, SideMode.OUTPUT, false).allow(Channel.ENERGY, SideMode.IO, false)
                .allow(Channel.FLUID, SideMode.OUTPUT, false).allow(Channel.FLUID, SideMode.IO, false).build())
                .withItems(() -> this).withFluid(this::getFluid);
    }

    // Gauge slots ship as permille fractions: ContainerData syncs shorts, and the configured energy
    // and fluid capacities can exceed 32,767 (see menu.GaugeData).
    private final ContainerData menuData = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> za.co.neroland.neroagriculture.menu.GaugeData.permille(
                        getEnergy().getAmount(), getEnergy().getCapacity());
                case 1 -> za.co.neroland.neroagriculture.menu.GaugeData.permille(
                        nutrient.getAmount(), nutrient.getCapacity());
                case 2 -> tier().ordinal();
                case 3 -> blockedReasonOrdinal();
                case 4 -> growthPermille();
                default -> 0;
            };
        }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return za.co.neroland.neroagriculture.menu.GrowBedMenu.DATA_COUNT; }
    };

    /**
     * Growth of the crop planted above the bed as a permille of its max age (0..{@code GaugeData.SCALE}),
     * or {@link za.co.neroland.neroagriculture.menu.GrowBedMenu#NO_CROP} when the bed is bare. A single
     * block-state read per poll — no caching needed (the chunk is already loaded while a menu is open).
     */
    private int growthPermille() {
        if (level == null) return za.co.neroland.neroagriculture.menu.GrowBedMenu.NO_CROP;
        BlockState above = level.getBlockState(worldPosition.above());
        if (above.getBlock() instanceof ResourceCropBlock) {
            return za.co.neroland.neroagriculture.menu.GaugeData.permille(
                    above.getValue(ResourceCropBlock.AGE), ResourceCropBlock.MAX_AGE);
        }
        if (above.getBlock() instanceof SpeciesCropBlock) {
            return za.co.neroland.neroagriculture.menu.GaugeData.permille(
                    above.getValue(SpeciesCropBlock.AGE), SpeciesCropBlock.MAX_AGE);
        }
        return za.co.neroland.neroagriculture.menu.GrowBedMenu.NO_CROP;
    }

    /**
     * Live growth blocker for the crop above this bed, cached because {@link ContainerData} is polled every
     * tick for every open menu while the reasoning itself walks the catalogue, climate and greenhouse index.
     * Nothing is computed unless a menu is actually open, so idle beds pay nothing at all.
     */
    private int blockedReasonOrdinal() {
        if (!(level instanceof ServerLevel serverLevel)) return blockedReason;
        long now = serverLevel.getGameTime();
        if (blockedReasonTick != Long.MIN_VALUE && now - blockedReasonTick < REASON_REFRESH_TICKS) {
            return blockedReason;
        }
        blockedReasonTick = now;
        var reason = ResourceCropBlock.plantedGrowthReason(serverLevel, worldPosition);
        if (reason == null && !items.get(SEED_SLOT).isEmpty()) {
            var variant = za.co.neroland.neroagriculture.registry.ModDataComponents.MATERIAL_VARIANT.get(items.get(SEED_SLOT));
            if (variant == null) {
                reason = GrowthRules.BlockedReason.UNKNOWN_MATERIAL;
            } else {
                var lookup = za.co.neroland.neroagriculture.catalog.MaterialCatalog.forServer(serverLevel.getServer())
                        .lookup(variant.material());
                var definition = lookup.material().map(material -> material.definition()).orElse(null);
                var player = za.co.neroland.neroagriculture.automation.AutomationOwner.gatePlayer(serverLevel, owner);
                boolean gateOpen = definition == null || ((definition.gate() == null || player != null
                        && za.co.neroland.nerolandcore.progression.ProgressionGates.isOpen(player, definition.gate()))
                        && za.co.neroland.neroagriculture.progression.SiblingOverlays.tierSatisfied(player, definition.tier()));
                boolean worldAllowed = definition == null || definition.worldRestriction() == null
                        || definition.worldRestriction().dimension().equals(serverLevel.dimension().identifier());
                reason = GrowBedInteraction.waitingReason(lookup.status(),
                        definition == null ? null : definition.tier(), tier(), gateOpen, worldAllowed);
            }
        }
        blockedReason = reason == null
                ? za.co.neroland.neroagriculture.menu.GrowBedMenu.NO_CROP : reason.ordinal();
        return blockedReason;
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new za.co.neroland.neroagriculture.menu.GrowBedMenu(id, inventory, this, za.co.neroland.neroagriculture.menu.GaugeData.withRaw(menuData,
                () -> getEnergy().getAmount(), () -> getEnergy().getCapacity(),
                nutrient::getAmount, nutrient::getCapacity), worldPosition);
    }

    /**
     * Once a second: auto-plant the slotted seed above this bed, and auto-harvest a mature crop into the
     * bed's own output slots (Botany-Pots style) so hoppers can automate the whole loop.
     */
    public static void tick(Level level, BlockPos pos, BlockState state, GrowBedBlockEntity bed) {
        AbstractMachineBlockEntity.tick(level, pos, state, bed);
        SideConfigMigration.tick(bed);
        if (!(level instanceof ServerLevel serverLevel) || ++bed.plantTimer < 20) return;
        bed.plantTimer = 0;
        bed.autoHarvest(serverLevel, pos);
        bed.autoPlant(serverLevel, pos);
    }

    private void autoPlant(ServerLevel level, BlockPos pos) {
        ItemStack seed = items.get(SEED_SLOT);
        if (seed.isEmpty() || !seed.is(za.co.neroland.neroagriculture.registry.ModItems.RESOURCE_SEED.get())) return;
        if (!level.getBlockState(pos.above()).canBeReplaced()) return;
        ServerPlayer player = za.co.neroland.neroagriculture.automation.AutomationOwner.gatePlayer(level, owner);
        if (za.co.neroland.neroagriculture.content.ResourceSeedItem.tryPlantAbove(level, player, pos, seed)) {
            setChanged();
        }
    }

    private void autoHarvest(ServerLevel level, BlockPos pos) {
        java.util.List<ItemStack> drops = ResourceCropBlock.harvestToStorage(level, pos.above());
        if (drops.isEmpty()) return;
        for (ItemStack drop : drops) {
            ItemStack remaining = insertOutput(drop);
            if (!remaining.isEmpty()) {
                net.minecraft.world.level.block.Block.popResource(level, pos.above(), remaining);
            }
        }
        setChanged();
    }

    private ItemStack insertOutput(ItemStack stack) {
        for (int slot = OUTPUT_START; slot < SLOT_COUNT && !stack.isEmpty(); slot++) {
            ItemStack existing = items.get(slot);
            if (existing.isEmpty()) {
                items.set(slot, stack);
                return ItemStack.EMPTY;
            }
            if (ItemStack.isSameItemSameComponents(existing, stack)) {
                int move = Math.min(stack.getCount(), existing.getMaxStackSize() - existing.getCount());
                existing.grow(move);
                stack.shrink(move);
            }
        }
        return stack;
    }

    // --- seed + output slots (WorldlyContainer) -----------------------------------------------
    @Override public int getContainerSize() { return SLOT_COUNT; }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack out = ContainerHelper.removeItem(items, slot, amount);
        if (!out.isEmpty()) setChanged();
        return out;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack) { items.set(slot, stack); setChanged(); }
    @Override public boolean stillValid(Player player) {
        return !isRemoved() && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5) <= 64.0;
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SEED_SLOT && stack.is(za.co.neroland.neroagriculture.registry.ModItems.RESOURCE_SEED.get());
    }
    @Override public int[] getSlotsForFace(Direction side) { return SLOTS.clone(); }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @org.jetbrains.annotations.Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot >= OUTPUT_START; }
    @Override public void clearContent() { items.clear(); setChanged(); }

    public FragmentTier tier() {
        return getBlockState().getBlock() instanceof GrowBedBlock bed ? bed.tier() : FragmentTier.FORGITE;
    }
    private final za.co.neroland.neroagriculture.fluid.NutrientOnlyTank nutrientView;

    /** What pipes, buckets and side config see: accepts Nutrient only. */
    public NeroFluidStorage getFluid() { return nutrientView; }
    public boolean hasGrowthResources() {
        int energyCost = AgricultureConfig.GROW_BED_ENERGY_COST.get();
        int fluidCost = AgricultureConfig.GROW_BED_NUTRIENT_COST.get();
        return GrowBedResources.has(energyBuffer(), nutrient, ModFluids.NUTRIENT.get(), energyCost, fluidCost);
    }
    public boolean consumeGrowthResources() {
        if (!GrowBedResources.consume(energyBuffer(), nutrient, ModFluids.NUTRIENT.get(),
                AgricultureConfig.GROW_BED_ENERGY_COST.get(), AgricultureConfig.GROW_BED_NUTRIENT_COST.get())) return false;
        setChanged();
        return true;
    }

    @Override public boolean applyFertiliser(FertiliserType type, int amount, long now, int durationTicks, int maxDose) {
        FertiliserDose current = type == FertiliserType.SPEED ? speedDose : yieldDose;
        FertiliserDose next = FertiliserDose.applied(current, type, amount, now, durationTicks, maxDose);
        if (type == FertiliserType.SPEED) speedDose = next; else yieldDose = next;
        setChanged();
        return true;
    }

    @Override public FertiliserDose activeDose(FertiliserType type, long now) {
        FertiliserDose dose = type == FertiliserType.SPEED ? speedDose : yieldDose;
        return dose != null && dose.active(now) ? dose : null;
    }

    // No setChanged() broadcast override: nothing reads this block entity client-side (the screen uses
    // ContainerData, crop tints read the crop's own BE), so per-dirty-mark sendBlockUpdated was pure
    // network spam. Vanilla dirty-marking alone is enough.

    @Override public @org.jetbrains.annotations.Nullable java.util.UUID automationOwner() { return owner; }
    @Override public void clearAutomationOwner() { owner = null; setChanged(); }
    public void setOwner(@org.jetbrains.annotations.Nullable java.util.UUID owner) {
        this.owner = za.co.neroland.neroagriculture.automation.AutomationOwner.trackingEnabled() ? owner : null;
        setChanged();
    }

    @Override public void setRemoved() {
        za.co.neroland.neroagriculture.automation.AutomationOwner.untrack(this);
        super.setRemoved();
    }
    @Override public void clearRemoved() {
        super.clearRemoved();
        za.co.neroland.neroagriculture.automation.AutomationOwner.track(this);
        if (owner != null && level instanceof ServerLevel serverLevel) {
            owner = za.co.neroland.neroagriculture.automation.ErasedOwners.filter(owner, serverLevel.getServer());
        }
    }

    /** Breaking/replacing the bed (any cause, creative and explosions included) drops the contents. */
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
    //?} else {
    /*@Override protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ValueOutput output = ValueOutput.of(tag, registries);
    *///?}
        //? if >=1.21.6 {
        ContainerHelper.saveAllItems(output, items);
        //?} else {
        /*ContainerHelper.saveAllItems(output.tag(), items, output.registries());
        *///?}
        output.putString("NutrientFluid", BuiltInRegistries.FLUID.getKey(nutrient.getRawFluid()).toString());
        output.putInt("NutrientAmount", nutrient.getRawAmount());
        saveDose(output, "Speed", speedDose);
        saveDose(output, "Yield", yieldDose);
        za.co.neroland.neroagriculture.automation.AutomationOwner.save(output, owner);
        SideConfigMigration.save(output);
        SideConfigMigration.saveFluidLayout(output);
    }

    private static void saveDose(ValueOutput output, String key, @org.jetbrains.annotations.Nullable FertiliserDose dose) {
        if (dose == null) return;
        output.putInt(key + "Dose", dose.amount());
        output.putLong(key + "Expiry", dose.expiryTick());
    }
    //? if >=1.21.6 {
    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
    //?} else {
    /*@Override protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ValueInput input = ValueInput.of(tag, registries);
    *///?}
        SideConfigMigration.load(this, input);
        SideConfigMigration.loadFluidLayout(this, input, SideMode.INPUT, false);
        //? if >=1.21.6 {
        ContainerHelper.loadAllItems(input, items);
        //?} else {
        /*ContainerHelper.loadAllItems(input.tag(), items, input.registries());
        *///?}
        Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(
                input.getStringOr("NutrientFluid", "minecraft:empty")));
        za.co.neroland.neroagriculture.fluid.NutrientOnlyTank.load(nutrient, fluid, input.getIntOr("NutrientAmount", 0));
        speedDose = loadDose(input, "Speed", FertiliserType.SPEED);
        yieldDose = loadDose(input, "Yield", FertiliserType.YIELD);
        owner = za.co.neroland.neroagriculture.automation.AutomationOwner.load(input);
    }

    @org.jetbrains.annotations.Nullable
    private static FertiliserDose loadDose(ValueInput input, String key, FertiliserType type) {
        int amount = input.getIntOr(key + "Dose", 0);
        if (amount <= 0) return null;
        return new FertiliserDose(type, amount, input.getLongOr(key + "Expiry", 0L));
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    //? if >=26.4 {
    /*@Override public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
    *///?} else {
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    //?}
        // Data minimisation: the owner UUID is server-only; clients never need it.
        CompoundTag tag = saveCustomOnly(registries);
        tag.remove("Owner");
        return tag;
    }
}
