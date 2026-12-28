package za.co.neroland.neroagriculture.kitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
//? if <1.20.5 {
/*import net.minecraft.world.InteractionHand;
*///?}
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.progression.AgricultureMilestones;

/**
 * A table laid for eight. All it knows is how many servings are left, so it travels on a moving ship or station like
 * any plain block.
 */
public final class CrewFeastBlock extends Block {
    public static final int MOST = 8;
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, MOST);
    private static final int NUTRITION = 8;
    private static final float SATURATION = 0.8F;
    private static final Meal.Effect WELL_FED = new Meal.Effect(
            Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, "well_fed"), 600, 0);
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 7.0, 15.0);

    public CrewFeastBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(SERVINGS, MOST));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SERVINGS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof ServerPlayer cook) {
            AgricultureMilestones.record(cook, AgricultureMilestones.FIRST_MEAL_SERVED);
        }
    }

    private static InteractionResult eat(BlockState state, Level level, BlockPos pos, Player player) {
        if (!player.canEat(false)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            player.getFoodData().eat(NUTRITION, SATURATION);
            MealEffects.apply(player, WELL_FED, false);
            int left = state.getValue(SERVINGS) - 1;
            if (left <= 0) level.removeBlock(pos, false);
            else level.setBlock(pos, state.setValue(SERVINGS, left), 3);
        }
        return InteractionResult.SUCCESS;
    }

    //? if >=1.20.5 {
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        return eat(state, level, pos, player);
    }
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hit) {
        return eat(state, level, pos, player);
    }
    *///?}
}
