package za.co.neroland.neroagriculture.platform;

import net.minecraft.world.level.material.Fluid;

import za.co.neroland.neroagriculture.fluid.FluidKind;
//? if <26.4 {
/*import za.co.neroland.neroagriculture.fluid.ModFlowingFluid;
*///?}

/** Fabric fluid implementations: a plain {@link ModFlowingFluid} carrying its own {@link FluidKind}. */
public final class FabricFluidFactory implements FluidFactory {
    //? if >=26.4 {
    // 26.4: one fluid per liquid, with Fabric's old flow values (slope 2, drop-off 2, every 10 ticks).
    @Override public Fluid createSource(FluidKind kind) {
        return new za.co.neroland.neroagriculture.fluid.AgricultureLiquidFluid(
                za.co.neroland.neroagriculture.fluid.AgricultureLiquidFluid.properties(kind), kind, 2, 2, 10, false);
    }
    @Override public Fluid createFlowing(FluidKind kind) {
        throw new UnsupportedOperationException("26.4 has no separate flowing fluid");
    }
    //?} else {
    /*@Override public Fluid createSource(FluidKind kind) { return new ModFlowingFluid.Source(kind); }
    @Override public Fluid createFlowing(FluidKind kind) { return new ModFlowingFluid.Flowing(kind); }
    *///?}
}
