package za.co.neroland.neroagriculture.fluid;

// Minecraft 26.4 has one fluid per liquid; Fabric builds AgricultureLiquidFluid there instead.
//? if <26.4 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/^*
 * Fabric has no fluid-type abstraction of its own, so NeroAgriculture's fluids are plain
 * {@link FlowingFluid}s. Every identity question — source, flowing, bucket, liquid block — is
 * answered from the {@link FluidKind} the instance was built for, so biofuel resolves to biofuel
 * rather than to nutrient.
 ^/
public abstract class ModFlowingFluid extends FlowingFluid {
    private final FluidKind kind;

    protected ModFlowingFluid(FluidKind kind) {
        this.kind = kind;
    }

    public final FluidKind kind() {
        return this.kind;
    }

    @Override public Fluid getFlowing() { return this.kind.flowing().get(); }
    @Override public Fluid getSource() { return this.kind.source().get(); }
    @Override public Item getBucket() { return this.kind.bucket().get(); }
    @Override public boolean isSame(Fluid fluid) { return fluid == getSource() || fluid == getFlowing(); }
    //? if >=1.21.2 {
    @Override protected boolean canConvertToSource(ServerLevel level) { return false; }
    //?} else {
    /^@Override protected boolean canConvertToSource(net.minecraft.world.level.Level level) { return false; }
    ^///?}
    @Override protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) { }
    @Override protected int getSlopeFindDistance(LevelReader level) { return 2; }
    @Override protected int getDropOff(LevelReader level) { return 2; }
    @Override public int getTickDelay(LevelReader level) { return 10; }
    @Override protected float getExplosionResistance() { return 100.0F; }

    @Override
    public boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
        return direction == Direction.DOWN && !isSame(fluid);
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        return this.kind.block().get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }

    public static final class Source extends ModFlowingFluid {
        public Source(FluidKind kind) { super(kind); }
        @Override public int getAmount(FluidState state) { return 8; }
        @Override public boolean isSource(FluidState state) { return true; }
    }

    public static final class Flowing extends ModFlowingFluid {
        public Flowing(FluidKind kind) { super(kind); }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override public int getAmount(FluidState state) { return state.getValue(LEVEL); }
        @Override public boolean isSource(FluidState state) { return false; }
    }
}
*///?}
