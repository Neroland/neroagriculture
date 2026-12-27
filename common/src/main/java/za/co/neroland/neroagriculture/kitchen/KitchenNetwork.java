package za.co.neroland.neroagriculture.kitchen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.registry.ModBlocks;

/**
 * A kitchen is every kitchen block that touches the next one. Never loads a chunk; {@code cut} says that it ends at one
 * that is not loaded.
 */
public record KitchenNetwork(List<PantryBlockEntity> pantries, int counters, boolean cut) {
    public static final TagKey<Block> KITCHEN = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, "kitchen"));
    public static final int MAX_BLOCKS = 64;
    public static final KitchenNetwork NONE = new KitchenNetwork(List.of(), 0, false);

    public static KitchenNetwork survey(ServerLevel level, BlockPos start) {
        List<PantryBlockEntity> pantries = new ArrayList<>();
        int counters = 0;
        boolean cut = false;
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        seen.add(start.immutable());
        next.add(start.immutable());
        while (!next.isEmpty()) {
            BlockPos pos = next.poll();
            for (Direction side : Direction.values()) {
                BlockPos beside = pos.relative(side);
                if (seen.size() >= MAX_BLOCKS || seen.contains(beside)) continue;
                if (!level.isLoaded(beside)) {
                    cut = true;
                    continue;
                }
                BlockState state = level.getBlockState(beside);
                if (!state.is(KITCHEN)) continue;
                seen.add(beside);
                next.add(beside);
                if (state.is(ModBlocks.PREP_COUNTER.get())) counters++;
                else if (level.getBlockEntity(beside) instanceof PantryBlockEntity pantry) pantries.add(pantry);
            }
        }
        return new KitchenNetwork(List.copyOf(pantries), counters, cut);
    }
}
