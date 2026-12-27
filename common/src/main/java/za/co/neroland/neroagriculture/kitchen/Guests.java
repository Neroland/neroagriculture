package za.co.neroland.neroagriculture.kitchen;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.config.AgricultureConfig;

/**
 * Villagers who come to a restaurant. A hungry one near a stocked counter walks over, eats one meal a day and pays in
 * emeralds. Who ate is remembered for this session only, and it is never a player.
 */
public final class Guests {
    /** Creatures that may be guests: villagers, and the settlers of other mods that join the tag. */
    public static final TagKey<EntityType<?>> DINERS = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, "diners"));

    private static final int REACH = 12;
    private static final double AT_THE_COUNTER = 3.5;
    private static final int MOST_REMEMBERED = 2_048;
    private static final Map<UUID, Long> ATE_ON = new HashMap<>();

    private Guests() { }

    public static void reset() { ATE_ON.clear(); }

    private static boolean eats(Mob mob) {
        //? if >=26.1 {
        return mob.typeHolder().is(DINERS);
        //?} else {
        /*return mob.getType().is(DINERS);
        *///?}
    }

    static void invite(ServerLevel level, ServingCounterBlockEntity counter) {
        if (!AgricultureConfig.RESTAURANT_VILLAGER_GUESTS.get()) return;
        int dishes = counter.differentDishes();
        long day = KitchenRules.day(level.getGameTime());
        int pay = KitchenRules.guestPay(dishes);
        if (dishes == 0 || !counter.hasRoomForGuest(day, pay)) return;
        BlockPos pos = counter.getBlockPos();
        List<Mob> hungry = level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(REACH, 4, REACH),
                mob -> eats(mob) && mob.isAlive() && !mob.isBaby() && !mob.isSleeping()
                        && !Long.valueOf(day).equals(ATE_ON.get(mob.getUUID())));
        Mob guest = hungry.stream().min(Comparator.comparingDouble(mob -> distance(mob, pos))).orElse(null);
        if (guest == null) return;
        if (distance(guest, pos) > AT_THE_COUNTER * AT_THE_COUNTER) {
            walk(guest, pos);
            return;
        }
        if (ATE_ON.size() >= MOST_REMEMBERED) ATE_ON.values().removeIf(ate -> ate != day);
        ATE_ON.put(guest.getUUID(), day);
        counter.serveGuest(level, pay);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, guest.getX(), guest.getY() + 1.4, guest.getZ(), 6,
                0.4, 0.4, 0.4, 0.0);
        level.playSound(null, pos, SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.8F, 1.0F);
        if (level.getRandom().nextInt(KitchenRules.CARD_CHANCE) == 0) leaveCard(level, pos);
    }

    private static double distance(Mob mob, BlockPos pos) {
        return mob.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    }

    private static void walk(Mob guest, BlockPos pos) {
        if (guest.getBrain().checkMemory(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED)) {
            guest.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(pos, 0.6F, 2));
        } else {
            guest.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.8);
        }
    }

    /** A happy guest now and then writes down a dish from home. */
    private static void leaveCard(ServerLevel level, BlockPos pos) {
        List<Identifier> dishes = List.copyOf(MealCatalog.forServer(level.getServer()).keySet());
        if (dishes.isEmpty()) return;
        Block.popResource(level, pos.above(), RecipeCardItem.of(dishes.get(level.getRandom().nextInt(dishes.size()))));
    }
}
