package za.co.neroland.neroagriculture.greenhouse;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.registry.BlockCodecs;
import za.co.neroland.neroagriculture.progression.AgricultureMilestones;
import za.co.neroland.neroagriculture.registry.ModBlockEntities;

/** Controller for the sealed greenhouse multiblock. Right-click prints its status without opening a menu. */
public final class GreenhouseControllerBlock extends BaseEntityBlock {
    public static final MapCodec<GreenhouseControllerBlock> CODEC = BlockCodecs.simple(GreenhouseControllerBlock::new);

    public GreenhouseControllerBlock(Properties properties) {
        super(properties);
    }

    protected MapCodec<GreenhouseControllerBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new GreenhouseControllerBlockEntity(pos, state); }

    //? if >=1.20.5 {
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        if (!stack.isEmpty()) {
            return useItemOnLegacy(stack, state, level, pos, player, hand, hit);
        }
        return useWithoutItem(state, level, pos, player, hit);
    }

    private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
    *///?}
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof GreenhouseControllerBlockEntity controller) {
            // Opening a running greenhouse is the personal milestone; recorded on interaction so the
            // controller never has to store an owner. Gates nothing.
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && controller.isActive()) {
                AgricultureMilestones.record(serverPlayer, AgricultureMilestones.GREENHOUSE_KEEPER);
            }
            player.openMenu(controller);
        }
        return InteractionResult.SUCCESS;
    }

    //? if >=1.21.2 {
    @Override
    protected InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, Level level,
            BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
    //?} else {
    /*//? if >=1.20.5 {
@Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, Level level,
            BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        return za.co.neroland.neroagriculture.platform.InteractionCompat.itemResult(
                useItemOnLegacy(stack, state, level, pos, player, hand, hit));
    }
//?}

    // 1.21.1 splits item-use results into ItemInteractionResult; the shared logic stays in InteractionResult.
    private net.minecraft.world.InteractionResult useItemOnLegacy(net.minecraft.world.item.ItemStack stack, BlockState state, Level level,
            BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
    *///?}
        net.minecraft.world.InteractionResult bucket = za.co.neroland.neroagriculture.fluid.NutrientBuckets.use(
                stack, level, pos, player, hand);
        if (bucket != null) return bucket;
        return useWithoutItem(state, level, pos, player, hit);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.GREENHOUSE_CONTROLLER.get(),
                GreenhouseControllerBlockEntity::tick);
    }
}
