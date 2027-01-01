package za.co.neroland.neroagriculture.forge;

import java.util.EnumMap;

import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.fluid.StandardFluidView;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;
import za.co.neroland.nerolandcore.fluid.GatedFluidView;
import za.co.neroland.nerolandcore.fluid.NeroFluidStorage;
import za.co.neroland.nerolandcore.machine.AbstractMachineBlockEntity;
import za.co.neroland.nerolandcore.platform.ForgeEnergyLookup;
import za.co.neroland.nerolandcore.platform.ForgeFluidHandlers;
import za.co.neroland.nerolandcore.platform.ForgeFluidLookup;

/**
 * Forge capability exposure for EVERY NeroAgriculture machine (energy/fluid when the machine has that
 * channel; items when it is a worldly container) — so Core's battery push, hoppers and pipes reach all
 * machines, not just the fabrication machines and grow beds. The exposed energy/fluid handlers are thin
 * per-side views that resolve the machine's CURRENT side-config gate ({@code energyView(side)} /
 * {@code fluidView(side)}) on every operation — mirroring the per-query Fabric/NeoForge lookups — so a
 * disabled face no-ops and later side-config changes apply immediately, without needing a capability
 * invalidation callback from Core. {@link LazyOptional#empty()} is returned only for channels the
 * machine can never have.
 */
public final class ForgeCapabilities {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, "machine_caps");
    private ForgeCapabilities() { }
    public static void register() {
        //? if >=1.21.6 {
        AttachCapabilitiesEvent.BlockEntities.BUS.addListener(ForgeCapabilities::attach);
        //?} else {
        /*net.minecraftforge.common.MinecraftForge.EVENT_BUS.addGenericListener(
                net.minecraft.world.level.block.entity.BlockEntity.class, ForgeCapabilities::attach);
        *///?}
    }

    //? if >=1.21.6 {
    private static void attach(AttachCapabilitiesEvent.BlockEntities event) {
    //?} else {
    /*private static void attach(AttachCapabilitiesEvent<net.minecraft.world.level.block.entity.BlockEntity> event) {
    *///?}
        if (event.getObject() instanceof AbstractMachineBlockEntity machine
                && NeroAgricultureCommon.MOD_ID.equals(
                        net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(machine.getType()).getNamespace())) {
            MachineCaps caps = new MachineCaps(machine);
            event.addCapability(ID, caps);
            event.addListener(caps::invalidate);
        } else if (event.getObject() instanceof za.co.neroland.neroagriculture.kitchen.KitchenStorageBlockEntity storage) {
            StorageCaps caps = new StorageCaps(storage);
            event.addCapability(ID, caps);
            event.addListener(caps::invalidate);
        }
    }

    /** Kitchen storage: items through a side, and nothing without one. */
    private static final class StorageCaps implements ICapabilityProvider {
        private final WorldlyContainer storage;
        private final EnumMap<Direction, LazyOptional<IItemHandler>> sided = new EnumMap<>(Direction.class);

        StorageCaps(WorldlyContainer storage) { this.storage = storage; }

        @Override public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
            if (side == null || capability != net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) {
                return LazyOptional.empty();
            }
            return sided.computeIfAbsent(side,
                    direction -> LazyOptional.of(() -> new SidedInvWrapper(storage, direction))).cast();
        }

        void invalidate() { sided.values().forEach(LazyOptional::invalidate); }
    }

    /** True when the machine declares the channel at all (any face, or the ungated null-side view). */
    private static boolean hasEnergyChannel(AbstractMachineBlockEntity machine) {
        var config = machine.sideConfig();
        if (config == null) return false;
        if (config.energyView(null) != null) return true;
        for (Direction side : Direction.values()) {
            if (config.energyView(side) != null) return true;
        }
        return false;
    }

    private static boolean hasFluidChannel(AbstractMachineBlockEntity machine) {
        var config = machine.sideConfig();
        if (config == null) return false;
        if (config.fluidView(null) != null) return true;
        for (Direction side : Direction.values()) {
            if (config.fluidView(side) != null) return true;
        }
        return false;
    }

    /** Energy view that re-resolves the side-config gate per call; no-ops when the face is disabled. */
    private record SideEnergyView(AbstractMachineBlockEntity machine, @Nullable Direction side)
            implements NeroEnergyStorage {
        @Nullable private NeroEnergyStorage view() {
            var config = machine.sideConfig();
            return config == null ? null : config.energyView(side);
        }
        @Override public long getAmount() { NeroEnergyStorage view = view(); return view == null ? 0 : view.getAmount(); }
        @Override public long getCapacity() { NeroEnergyStorage view = view(); return view == null ? 0 : view.getCapacity(); }
        @Override public long insert(long maxAmount, boolean simulate) {
            NeroEnergyStorage view = view();
            return view == null ? 0 : view.insert(maxAmount, simulate);
        }
        @Override public long extract(long maxAmount, boolean simulate) {
            NeroEnergyStorage view = view();
            return view == null ? 0 : view.extract(maxAmount, simulate);
        }
    }

    /** Fluid view that re-resolves the side-config gate per call; no-ops when the face is disabled. */
    private record SideFluidView(AbstractMachineBlockEntity machine, @Nullable Direction side)
            implements NeroFluidStorage {
        @Nullable private NeroFluidStorage view() {
            var config = machine.sideConfig();
            return config == null ? null : config.fluidView(side);
        }
        @Override public Fluid getFluid() { NeroFluidStorage view = view(); return view == null ? Fluids.EMPTY : view.getFluid(); }
        @Override public long getAmount() { NeroFluidStorage view = view(); return view == null ? 0 : view.getAmount(); }
        @Override public long getCapacity() { NeroFluidStorage view = view(); return view == null ? 0 : view.getCapacity(); }
        @Override public long fill(Fluid fluid, long amount, boolean simulate) {
            NeroFluidStorage view = view();
            return view == null ? 0 : view.fill(fluid, amount, simulate);
        }
        @Override public long drain(long amount, boolean simulate) {
            NeroFluidStorage view = view();
            return view == null ? 0 : view.drain(amount, simulate);
        }
    }

    private static final class MachineCaps implements ICapabilityProvider {
        private final AbstractMachineBlockEntity machine;
        private final LazyOptional<NeroEnergyStorage> unsidedEnergy;
        private final LazyOptional<NeroFluidStorage> unsidedFluid;
        // Made when first asked for: the machine has no side configuration yet while capabilities are attached.
        @Nullable private LazyOptional<IFluidHandler> unsidedStandardFluid;
        private final LazyOptional<IItemHandler> unsided;
        private final EnumMap<Direction, LazyOptional<NeroEnergyStorage>> sidedEnergy = new EnumMap<>(Direction.class);
        private final EnumMap<Direction, LazyOptional<NeroFluidStorage>> sidedFluid = new EnumMap<>(Direction.class);
        private final EnumMap<Direction, LazyOptional<IFluidHandler>> sidedStandardFluid = new EnumMap<>(Direction.class);
        private final EnumMap<Direction, LazyOptional<IItemHandler>> sided = new EnumMap<>(Direction.class);

        MachineCaps(AbstractMachineBlockEntity machine) {
            this.machine = machine;
            this.unsidedEnergy = LazyOptional.of(() -> new SideEnergyView(machine, null));
            this.unsidedFluid = LazyOptional.of(() -> new SideFluidView(machine, null));
            this.unsided = machine instanceof WorldlyContainer container
                    ? LazyOptional.of(() -> new InvWrapper(container)) : LazyOptional.empty();
        }

        // The tank on Forge's own fluid storage, for the pipes of other mods. Its faces are asked on every transfer.
        private LazyOptional<IFluidHandler> standardFluid(@Nullable Direction side) {
            GatedFluidView view = StandardFluidView.of(machine.sideConfig(), side);
            return view == null ? LazyOptional.empty() : LazyOptional.of(() -> ForgeFluidHandlers.asFluidHandler(view));
        }

        @Override public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
            if (capability == ForgeEnergyLookup.ENERGY) {
                if (!hasEnergyChannel(machine)) return LazyOptional.empty();
                return (side == null ? unsidedEnergy : sidedEnergy.computeIfAbsent(side,
                        direction -> LazyOptional.of(() -> new SideEnergyView(machine, direction)))).cast();
            }
            if (capability == ForgeFluidLookup.FLUID) {
                if (!hasFluidChannel(machine)) return LazyOptional.empty();
                return (side == null ? unsidedFluid : sidedFluid.computeIfAbsent(side,
                        direction -> LazyOptional.of(() -> new SideFluidView(machine, direction)))).cast();
            }
            if (capability == net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER) {
                if (!hasFluidChannel(machine)) return LazyOptional.empty();
                if (side == null && unsidedStandardFluid == null) unsidedStandardFluid = standardFluid(null);
                return (side == null ? unsidedStandardFluid
                        : sidedStandardFluid.computeIfAbsent(side, this::standardFluid)).cast();
            }
            if (capability == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER
                    && machine instanceof WorldlyContainer container) {
                return (side == null ? unsided : sided.computeIfAbsent(side,
                        direction -> LazyOptional.of(() -> new SidedInvWrapper(container, direction)))).cast();
            }
            return LazyOptional.empty();
        }

        void invalidate() {
            unsidedEnergy.invalidate();
            unsidedFluid.invalidate();
            if (unsidedStandardFluid != null) unsidedStandardFluid.invalidate();
            unsided.invalidate();
            sidedEnergy.values().forEach(LazyOptional::invalidate);
            sidedFluid.values().forEach(LazyOptional::invalidate);
            sidedStandardFluid.values().forEach(LazyOptional::invalidate);
            sided.values().forEach(LazyOptional::invalidate);
        }
    }
}
