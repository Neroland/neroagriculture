package za.co.neroland.neroagriculture.fluid;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.fluid.FluidBuffer;
import za.co.neroland.nerolandcore.fluid.NeroFluidStorage;

/**
 * The view a Nutrient consumer (grow bed, greenhouse, crop tower, terraformer) exposes to pipes,
 * buckets and side config. Core's {@link FluidBuffer} takes any fluid while it is empty, so a pipe
 * that also carries water or Biofuel could fill a bed with a fluid it can never use and lock out
 * Nutrient for good. This view refuses everything except Nutrient.
 */
public final class NutrientOnlyTank implements NeroFluidStorage {
    private final FluidBuffer delegate;

    public NutrientOnlyTank(FluidBuffer delegate) {
        this.delegate = delegate;
    }

    public FluidBuffer buffer() { return delegate; }

    public static boolean isNutrient(@Nullable Fluid fluid) {
        //? if >=26.4 {
        return fluid != null && fluid != Fluids.EMPTY && fluid == ModFluids.NUTRIENT.get();
        //?} else {
        /*return fluid != null && fluid != Fluids.EMPTY && fluid.isSame(ModFluids.NUTRIENT.get());
        *///?}
    }

    @Override public Fluid getFluid() { return delegate.getFluid(); }
    @Override public long getAmount() { return delegate.getAmount(); }
    @Override public long getCapacity() { return delegate.getCapacity(); }

    @Override
    public long fill(Fluid fluid, long amount, boolean simulate) {
        return isNutrient(fluid) ? delegate.fill(ModFluids.NUTRIENT.get(), amount, simulate) : 0;
    }

    @Override
    public long drain(long amount, boolean simulate) {
        return delegate.drain(amount, simulate);
    }

    /**
     * Restores a saved tank, dropping any fluid other than Nutrient. Tanks saved before 0.11.1 could
     * hold one, and with fluid output disabled on these blocks nothing could ever empty it.
     */
    public static void load(FluidBuffer buffer, @Nullable Fluid fluid, int amount) {
        if (isNutrient(fluid) && amount > 0) {
            buffer.setRaw(ModFluids.NUTRIENT.get(), amount);
        } else {
            buffer.setRaw(Fluids.EMPTY, 0);
        }
    }
}
