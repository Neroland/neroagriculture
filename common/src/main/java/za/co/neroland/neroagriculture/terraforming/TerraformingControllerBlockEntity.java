package za.co.neroland.neroagriculture.terraforming;

import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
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

import org.jetbrains.annotations.Nullable;

import za.co.neroland.neroagriculture.api.AgricultureApi;
import za.co.neroland.neroagriculture.automation.AutomationOwner;
import za.co.neroland.neroagriculture.automation.AutomationPolicy;
import za.co.neroland.neroagriculture.automation.ErasedOwners;
import za.co.neroland.neroagriculture.config.AgricultureConfig;
import za.co.neroland.neroagriculture.fluid.ModFluids;
import za.co.neroland.neroagriculture.machine.SideConfigMigration;
import za.co.neroland.neroagriculture.menu.StatusMenu;
import za.co.neroland.neroagriculture.registry.ModBlockEntities;
import za.co.neroland.neroagriculture.registry.ModItems;
import za.co.neroland.nerolandcore.event.ThresholdEvents;
import za.co.neroland.nerolandcore.fluid.FluidBuffer;
import za.co.neroland.nerolandcore.fluid.NeroFluidStorage;
import za.co.neroland.nerolandcore.machine.AbstractMachineBlockEntity;
import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.SideConfig;
import za.co.neroland.nerolandcore.sideconfig.SideMode;
import za.co.neroland.nerolandcore.sideconfig.SidePreset;

/**
 * Terraforming controller. A planted Terraforming Seed starts a rate-limited project that spends NF and
 * Nutrient to progress through staged transitions; on completion it registers a bounded region override that
 * makes the area habitable in Agriculture's environment model. It never mutates world blocks or forces
 * chunks, respects the claim/owner policy (fail-closed), and rolls back cleanly. Progress/completion/rollback
 * are published through the public {@link AgricultureApi} terraforming events.
 */
public final class TerraformingControllerBlockEntity extends AbstractMachineBlockEntity
        implements AutomationOwner.Owned, MenuProvider {
    private final FluidBuffer nutrient;
    private boolean seeded;
    private int progress;
    @Nullable private UUID owner;
    private TerraformingStage stage = TerraformingStage.DORMANT;
    private boolean restored;

    public TerraformingControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TERRAFORMING_CONTROLLER.get(), pos, state, AgricultureConfig.MACHINE_ENERGY_CAPACITY.get(),
                AgricultureConfig.MACHINE_ENERGY_RATE.get(), 0, stack -> null);
        this.nutrient = new FluidBuffer(AgricultureConfig.MACHINE_FLUID_CAPACITY.get(), this::setChanged);
        this.nutrientView = new za.co.neroland.neroagriculture.fluid.NutrientOnlyTank(this.nutrient);
        installSideConfig(SideConfig.builder().channel(Channel.ENERGY).channel(Channel.FLUID)
                .defaultPreset(SidePreset.PROCESSOR)
                // Nutrient goes in through every face, the bottom included, so a duct run underneath works.
                .preset(Channel.FLUID, SidePreset.ALL_INPUT)
                .allow(Channel.ENERGY, SideMode.OUTPUT, false).allow(Channel.FLUID, SideMode.OUTPUT, false)
                // IO would let a duct drain the tank; the bottom face clamped to IO before this.
                .allow(Channel.FLUID, SideMode.IO, false).build())
                .withFluid(this::getFluid);
    }

    private final za.co.neroland.neroagriculture.fluid.NutrientOnlyTank nutrientView;

    /** What pipes, buckets and side config see: accepts Nutrient only. */
    public NeroFluidStorage getFluid() { return nutrientView; }
    public TerraformingStage stage() { return stage; }
    public int progress() { return progress; }

    private final ContainerData menuData = new ContainerData() {
        @Override public int get(int index) {
            int total = AgricultureConfig.TERRAFORM_TOTAL_PROGRESS.get();
            return switch (index) {
                case StatusMenu.MACHINE_ID -> StatusMenu.ID_TERRAFORMING;
                // Permille fraction: ContainerData syncs shorts and the capacity can exceed 32,767.
                case StatusMenu.ENERGY -> za.co.neroland.neroagriculture.menu.GaugeData.permille(
                        getEnergy().getAmount(), getEnergy().getCapacity());
                case StatusMenu.V0 -> total <= 0 ? 100 : (int) (100L * progress / total);
                case StatusMenu.V1 -> stage.ordinal();
                default -> 0;
            };
        }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return StatusMenu.DATA_COUNT; }
    };

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new StatusMenu(id, inventory, za.co.neroland.neroagriculture.menu.GaugeData.withRaw(menuData,
                () -> getEnergy().getAmount(), () -> getEnergy().getCapacity()), worldPosition, this);
    }
    @Override public @Nullable UUID automationOwner() { return owner; }
    @Override public void clearAutomationOwner() { owner = null; setChanged(); }

    public static void tick(Level level, BlockPos pos, BlockState state, TerraformingControllerBlockEntity be) {
        AbstractMachineBlockEntity.tick(level, pos, state, be);
        SideConfigMigration.tick(be);
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!be.restored) {
            be.restored = true;
            be.restoreRegion(serverLevel);
        }
        be.advance(serverLevel);
    }

    private void advance(ServerLevel level) {
        int total = AgricultureConfig.TERRAFORM_TOTAL_PROGRESS.get();
        TerraformingStage previous = stage;
        stage = TerraformingStage.of(seeded, progress, total);
        if (!seeded || stage.complete() || !authorized(level)) {
            if (stage != previous) setChanged();
            return;
        }
        int energy = AgricultureConfig.TERRAFORM_ENERGY_PER_TICK.get();
        int nutrientCost = AgricultureConfig.TERRAFORM_NUTRIENT_PER_TICK.get();
        if (energy > 0 && !energyBuffer().has(energy)) return;
        if (nutrientCost > 0 && (nutrient.getFluid() != ModFluids.NUTRIENT.get() || nutrient.drain(nutrientCost, true) < nutrientCost)) return;
        if (energy > 0) energyBuffer().consume(energy);
        if (nutrientCost > 0) nutrient.drain(nutrientCost, false);
        int perTick = AgricultureConfig.TERRAFORM_PROGRESS_PER_TICK.get();
        if (droneAssisted(level)) perTick *= 2; // bounded optional assistance
        progress = Math.min(total, progress + Math.max(1, perTick));
        stage = TerraformingStage.of(seeded, progress, total);
        if (stage != previous) {
            fireEvent(level, (float) progress / total);
            publishLink(level, previous);
            if (stage.complete()) {
                TerraformingRegions.complete(level, worldPosition, AgricultureConfig.TERRAFORM_RADIUS.get());
                za.co.neroland.neroagriculture.progression.AgricultureMilestones.recordFor(level.getServer(), owner,
                        za.co.neroland.neroagriculture.progression.AgricultureMilestones.TERRAFORM_COMPLETE);
            }
        }
        setChanged();
    }

    /** Begin a project from a Terraforming Seed in hand; returns true if it started. */
    public boolean start(ServerLevel level, ServerPlayer player, ItemStack held) {
        if (seeded || !held.is(ModItems.TERRAFORMING_SEED.get())) return false;
        if (!AgricultureConfig.TERRAFORM_ENABLED.get()) return false;
        // Authorise against the candidate owner but only RECORD the UUID once authorisation succeeds,
        // so a denied attempt never persists the player's UUID on the block entity.
        UUID candidate = AutomationOwner.trackingEnabled() ? player.getUUID() : null;
        if (!AutomationPolicy.mayEdit(level, worldPosition, candidate)) return false;
        this.owner = candidate;
        seeded = true;
        progress = 0;
        stage = TerraformingStage.SEEDED;
        if (!player.getAbilities().instabuild) held.shrink(1);
        fireEvent(level, 0.0F);
        publishLink(level, TerraformingStage.DORMANT);
        setChanged();
        return true;
    }

    /** Cancel/roll back the project, removing any region override and restoring the baseline environment. */
    public boolean rollback(ServerLevel level, ServerPlayer player) {
        if (!seeded) return false;
        // Owner-only via interaction; breaking the controller also rolls back, so admins can always undo.
        if (owner != null && !owner.equals(player.getUUID())) return false;
        TerraformingStage previous = stage;
        seeded = false;
        progress = 0;
        stage = TerraformingStage.DORMANT;
        TerraformingRegions.rollback(level, worldPosition);
        fireEvent(level, 0.0F);
        publishLink(level, previous);
        setChanged();
        return true;
    }

    /**
     * Publishes this project's stage transition on the NeroLink {@code terraforming} topic. Owner-scoped
     * and a no-op when the controller has no recorded owner (tracking opted out, or the owner erased),
     * because there is then nobody the event belongs to.
     */
    private void publishLink(ServerLevel level, TerraformingStage previous) {
        if (previous == stage) return;
        za.co.neroland.neroagriculture.link.AgricultureLinkEvents.terraformingStageChanged(
                level, worldPosition, owner, previous, stage, progress);
    }

    private boolean authorized(ServerLevel level) {
        return AgricultureConfig.TERRAFORM_ENABLED.get() && AutomationPolicy.mayEdit(level, worldPosition, owner);
    }

    private boolean droneAssisted(ServerLevel level) {
        if (AgricultureApi.DRONES.isEmpty()) return false;
        ServerPlayer player = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        if (player == null) return false;
        AgricultureApi.DroneRequest request = new AgricultureApi.DroneRequest(player,
                Identifier.fromNamespaceAndPath("neroagriculture", "terraforming"), worldPosition.asLong(),
                AgricultureConfig.TERRAFORM_RADIUS.get());
        for (AgricultureApi.DroneAssistanceProvider provider : AgricultureApi.DRONES) {
            if (provider.assist(request)) return true;
        }
        return false;
    }

    /** Neroland Core {@link ThresholdEvents} channel mirrored on every stage change; see {@link #fireEvent}. */
    public static final Identifier STAGE_CHANNEL = Identifier.fromNamespaceAndPath("neroagriculture", "terraform_stage");

    /**
     * Publish a stage change. The mod's own {@link AgricultureApi} event carries the project id and
     * position for in-process consumers; the Core crossing on {@link #STAGE_CHANNEL} carries only the
     * <em>dimension id</em> as its scope (never the position, the project id or a player) so it is
     * safe for world-log listeners such as NeroQuests' {@code custom_event}. Value and threshold are
     * the {@link TerraformingStage} ordinal (SEEDED 1 .. COMPLETE 4); {@code rising} is false only for
     * a rollback to DORMANT (0).
     */
    private void fireEvent(ServerLevel level, float fraction) {
        AgricultureApi.fireTerraforming(new AgricultureApi.TerraformingEvent(
                Identifier.fromNamespaceAndPath("neroagriculture", "project/" + Long.toHexString(worldPosition.asLong())),
                level.dimension().identifier(), worldPosition.asLong(), Math.max(0.0F, Math.min(1.0F, fraction))));
        int ordinal = stage.ordinal();
        ThresholdEvents.fire("neroagriculture", new ThresholdEvents.ThresholdCrossing(STAGE_CHANNEL,
                level.dimension().identifier().toString(), ordinal, ordinal, stage != TerraformingStage.DORMANT));
    }

    public String status() {
        int total = AgricultureConfig.TERRAFORM_TOTAL_PROGRESS.get();
        int percent = total <= 0 ? 100 : (int) (100L * progress / total);
        return stage.name().toLowerCase() + " " + percent + "% radius=" + AgricultureConfig.TERRAFORM_RADIUS.get()
                + " owner=" + (owner == null ? "none" : "set") + (AgricultureConfig.TERRAFORM_ENABLED.get() ? "" : " (disabled)");
    }

    @Override public void setRemoved() {
        if (level instanceof ServerLevel serverLevel) TerraformingRegions.rollback(serverLevel, worldPosition);
        AutomationOwner.untrack(this);
        super.setRemoved();
    }
    @Override public void clearRemoved() {
        super.clearRemoved();
        AutomationOwner.track(this);
        if (owner != null && level instanceof ServerLevel serverLevel) {
            owner = ErasedOwners.filter(owner, serverLevel.getServer());
        }
    }

    //? if >=1.21.6 {
    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
    //?} else {
    /*@Override protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ValueOutput output = ValueOutput.of(tag, registries);
    *///?}
        output.putString("NutrientFluid", BuiltInRegistries.FLUID.getKey(nutrient.getRawFluid()).toString());
        output.putInt("NutrientAmount", nutrient.getRawAmount());
        output.putInt("Seeded", seeded ? 1 : 0);
        output.putInt("Progress", progress);
        AutomationOwner.save(output, owner);
        SideConfigMigration.save(output);
        SideConfigMigration.saveFluidLayout(output);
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
        Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(input.getStringOr("NutrientFluid", "minecraft:empty")));
        za.co.neroland.neroagriculture.fluid.NutrientOnlyTank.load(nutrient, fluid, input.getIntOr("NutrientAmount", 0));
        seeded = input.getBooleanOr("Seeded", false);
        progress = Math.max(0, input.getIntOr("Progress", 0));
        owner = AutomationOwner.load(input);
        stage = TerraformingStage.of(seeded, progress, AgricultureConfig.TERRAFORM_TOTAL_PROGRESS.get());
    }

    /** Re-register a completed region after load (called once the block entity has a level). */
    public void restoreRegion(ServerLevel level) {
        if (stage.complete()) TerraformingRegions.complete(level, worldPosition, AgricultureConfig.TERRAFORM_RADIUS.get());
    }
}
