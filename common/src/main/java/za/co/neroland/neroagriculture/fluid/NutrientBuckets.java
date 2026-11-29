package za.co.neroland.neroagriculture.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.neroagriculture.crop.GrowBedBlockEntity;
import za.co.neroland.neroagriculture.greenhouse.GreenhouseControllerBlockEntity;
import za.co.neroland.neroagriculture.lifesupport.BioreactorBlockEntity;
import za.co.neroland.neroagriculture.registry.ModItems;
import za.co.neroland.neroagriculture.terraforming.TerraformingControllerBlockEntity;
import za.co.neroland.neroagriculture.tower.CropTowerControllerBlockEntity;
import za.co.neroland.nerolandcore.fluid.NeroFluidStorage;

/**
 * Hand bucket transfer for Nutrient fluid, so a player can feed beds without a pipe mod: an empty bucket
 * draws a full bucket from the Bioreactor, and a Nutrient Bucket tips into a grow bed, greenhouse
 * controller, crop tower controller or terraforming controller. Whole buckets only, like vanilla
 * cauldrons; a tank that cannot take or give 1000 mB refuses with an action-bar hint.
 */
public final class NutrientBuckets {
    public static final int BUCKET_MB = 1000;

    private NutrientBuckets() { }

    /**
     * Handles a bucket used on one of the mod's nutrient tanks.
     *
     * @return the interaction result, or {@code null} when the held item and block are not a bucket
     *         transfer, so the caller keeps its normal behaviour (usually opening the GUI)
     */
    @Nullable
    public static InteractionResult use(ItemStack stack, Level level, BlockPos pos, Player player,
            InteractionHand hand) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof BioreactorBlockEntity reactor && stack.is(Items.BUCKET)) {
            return fillBucket(stack, level, pos, player, hand, reactor.getFluid());
        }
        NeroFluidStorage consumer = consumerTank(be);
        if (consumer != null && stack.is(ModItems.NUTRIENT_BUCKET.get())) {
            return emptyBucket(stack, level, pos, player, hand, consumer);
        }
        return null;
    }

    @Nullable
    private static NeroFluidStorage consumerTank(@Nullable BlockEntity be) {
        if (be instanceof GrowBedBlockEntity bed) return bed.getFluid();
        if (be instanceof GreenhouseControllerBlockEntity greenhouse) return greenhouse.getFluid();
        if (be instanceof CropTowerControllerBlockEntity tower) return tower.getFluid();
        if (be instanceof TerraformingControllerBlockEntity terraformer) return terraformer.getFluid();
        return null;
    }

    private static InteractionResult fillBucket(ItemStack stack, Level level, BlockPos pos, Player player,
            InteractionHand hand, NeroFluidStorage tank) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        boolean nutrient = tank.getFluid() == ModFluids.NUTRIENT.get();
        if (!nutrient || tank.drain(BUCKET_MB, true) < BUCKET_MB) {
            hint(player, "message.neroagriculture.bucket.not_enough_nutrient");
            return InteractionResult.FAIL;
        }
        tank.drain(BUCKET_MB, false);
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player,
                new ItemStack(ModItems.NUTRIENT_BUCKET.get())));
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult emptyBucket(ItemStack stack, Level level, BlockPos pos, Player player,
            InteractionHand hand, NeroFluidStorage tank) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        Fluid nutrient = ModFluids.NUTRIENT.get();
        if (tank.fill(nutrient, BUCKET_MB, true) < BUCKET_MB) {
            hint(player, "message.neroagriculture.bucket.tank_full");
            return InteractionResult.FAIL;
        }
        tank.fill(nutrient, BUCKET_MB, false);
        player.setItemInHand(hand, BucketItem.getEmptySuccessItem(stack, player));
        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    private static void hint(Player player, String key) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable(key), true);
        }
    }
}
