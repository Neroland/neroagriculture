package za.co.neroland.neroagriculture.fluid;

//? if >=26.4 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;

// A NeroAgriculture liquid on Minecraft 26.4, where a liquid is one fluid whose source and flowing forms are
// states (SOURCE + LEVEL) instead of two registered fluids. Both loaders build it from here with their old
// flow values; NeoForge adds its extended properties first. Never converts to a source.
public class AgricultureLiquidFluid extends FlowingFluid {

    private final FluidKind kind;
    private final int slopeFindDistance;
    private final int dropOff;
    private final int tickDelay;
    private final boolean dropOnDestroy;

    public AgricultureLiquidFluid(Fluid.Properties properties, FluidKind kind, int slopeFindDistance, int dropOff,
            int tickDelay, boolean dropOnDestroy) {
        super(properties);
        this.kind = kind;
        this.slopeFindDistance = slopeFindDistance;
        this.dropOff = dropOff;
        this.tickDelay = tickDelay;
        this.dropOnDestroy = dropOnDestroy;
    }

    // The shared properties: the kind's bucket item by id and water's explosion resistance.
    public static Fluid.Properties properties(FluidKind kind) {
        return Fluid.Properties.of()
                .bucketItem(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, kind.id() + "_bucket")))
                .explosionResistance(100.0F);
    }

    public final FluidKind kind() {
        return this.kind;
    }

    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        if (this.dropOnDestroy) {
            Block.dropResources(state, level, pos, state.hasBlockEntity() ? level.getBlockEntity(pos) : null);
        }
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return this.slopeFindDistance;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return this.dropOff;
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return this.tickDelay;
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other,
            Direction direction) {
        return direction == Direction.DOWN && other.getType() != this;
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        return this.kind.block().get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }
}
*///?}
