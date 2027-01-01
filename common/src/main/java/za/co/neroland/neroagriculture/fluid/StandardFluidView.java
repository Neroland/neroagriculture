package za.co.neroland.neroagriculture.fluid;

import net.minecraft.core.Direction;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.fluid.GatedFluidView;
import za.co.neroland.nerolandcore.fluid.NeroFluidStorage;
import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.SideConfig;
import za.co.neroland.nerolandcore.sideconfig.SideConfigComponent;
import za.co.neroland.nerolandcore.sideconfig.SideMode;

/**
 * A machine's tank as it is offered to the loader's standard fluid storage, which the pipes of other
 * mods use. It pairs the raw tank with the permissions of the face, because a loader's transfer that is
 * called off is undone on the raw tank: see {@link GatedFluidView}. The permissions are read on every
 * transfer, so a changed face counts at once.
 */
public final class StandardFluidView {
    private StandardFluidView() { }

    /** The view through {@code side}, or null when the machine holds no fluid. */
    @Nullable
    public static GatedFluidView of(@Nullable SideConfigComponent config, @Nullable Direction side) {
        NeroFluidStorage tank = config == null ? null : config.fluidView(null);
        if (tank == null) return null;
        return new GatedFluidView(tank, () -> allows(config.config(), config.facing(), side, true),
                () -> allows(config.config(), config.facing(), side, false));
    }

    /** Whether the face lets fluid in or out. Without a face, one face that does is enough. */
    static boolean allows(SideConfig config, Direction facing, @Nullable Direction side, boolean insert) {
        if (side == null) {
            for (Direction face : Direction.values()) {
                if (allows(config, facing, face, insert)) return true;
            }
            return false;
        }
        SideMode mode = config.modeAbsolute(Channel.FLUID, facing, side);
        return insert ? mode.canInsert() : mode.canExtract();
    }
}
