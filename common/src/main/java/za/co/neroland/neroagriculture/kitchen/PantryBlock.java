package za.co.neroland.neroagriculture.kitchen;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import za.co.neroland.nerolandcore.registry.BlockCodecs;

/** Food storage that every stove of the same kitchen cooks from. */
public final class PantryBlock extends KitchenBlock {
    public static final MapCodec<PantryBlock> CODEC = BlockCodecs.simple(PantryBlock::new);

    public PantryBlock(Properties properties) { super(properties); }

    protected MapCodec<PantryBlock> codec() { return CODEC; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new PantryBlockEntity(pos, state); }
}
