package za.co.neroland.neroagriculture.compat.nerospace;

import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerospace.api.NerospaceSuits;

import za.co.neroland.neroagriculture.config.AgricultureConfig;
import za.co.neroland.neroagriculture.platform.Services;

/**
 * A dish that eases breathing also puts a little air back into a sealed Nerospace suit. Every Nerospace type stays in
 * {@link Api}, which is never loaded without Nerospace (see {@link NerospaceEnvironmentBridge} for the reasons).
 */
public final class NerospaceSuitBridge {
    private static final int EVERY_TICKS = 40;
    private static final int AIR = 6;

    private static volatile Boolean present;

    private NerospaceSuitBridge() { }

    public static void easeBreathing(ServerPlayer player) {
        if (player.tickCount % EVERY_TICKS != 0 || !AgricultureConfig.NEROSPACE_SUITS.get()) return;
        Boolean installed = present;
        if (installed == null) {
            installed = Services.PLATFORM.getLoadedModIds().contains("nerospace");
            present = installed;
        }
        if (installed) Api.refill(player);
    }

    public static void reset() { present = null; }

    private static final class Api {
        private Api() { }

        static void refill(ServerPlayer player) {
            if (NerospaceSuits.isSealed(player)) NerospaceSuits.addOxygen(player, AIR, false);
        }
    }
}
