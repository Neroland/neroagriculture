package za.co.neroland.neroagriculture.fluid;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.core.Direction;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.RelativeFace;
import za.co.neroland.nerolandcore.sideconfig.SideConfig;
import za.co.neroland.nerolandcore.sideconfig.SideMode;
import za.co.neroland.nerolandcore.sideconfig.SidePreset;

/** What the pipes of other mods may do on each face: the same as the side configuration says. */
class StandardFluidViewTest {
    @Test
    void aConsumerOnlyTakesFluidIn() {
        SideConfig config = SideConfig.builder().channel(Channel.FLUID).defaultPreset(SidePreset.PROCESSOR)
                .allow(Channel.FLUID, SideMode.OUTPUT, false).allow(Channel.FLUID, SideMode.IO, false).build();
        assertTrue(StandardFluidView.allows(config, Direction.NORTH, Direction.UP, true));
        assertTrue(StandardFluidView.allows(config, Direction.NORTH, null, true));
        assertFalse(StandardFluidView.allows(config, Direction.NORTH, null, false));
    }

    @Test
    void aProducerOnlyGivesFluidOut() {
        SideConfig config = SideConfig.builder().channel(Channel.FLUID).preset(Channel.FLUID, SidePreset.STORAGE)
                .allow(Channel.FLUID, SideMode.INPUT, false).allow(Channel.FLUID, SideMode.IO, false).build();
        for (Direction side : Direction.values()) {
            assertTrue(StandardFluidView.allows(config, Direction.NORTH, side, false), "out of " + side);
            assertFalse(StandardFluidView.allows(config, Direction.NORTH, side, true), "into " + side);
        }
    }

    @Test
    void aFaceSwitchedOffCountsAtOnce() {
        SideConfig config = SideConfig.builder().channel(Channel.FLUID).defaultPreset(SidePreset.PROCESSOR).build();
        for (RelativeFace face : RelativeFace.VALUES) config.setMode(Channel.FLUID, face, SideMode.DISABLED);
        for (Direction side : Direction.values()) {
            assertFalse(StandardFluidView.allows(config, Direction.SOUTH, side, true), "into " + side);
        }
        assertFalse(StandardFluidView.allows(config, Direction.SOUTH, null, true));
    }

    @Test
    void aMachineWithoutFluidHasNoView() {
        assertNull(StandardFluidView.of(null, Direction.UP));
    }
}
