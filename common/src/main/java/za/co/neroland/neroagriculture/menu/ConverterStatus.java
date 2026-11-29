package za.co.neroland.neroagriculture.menu;

/**
 * Synced codes for the converter screens (Bioreactor, Biofuel Converter): why the machine is idle and
 * which fluid its tank is for. Pure Java, so the rules are unit-tested without a game.
 */
public final class ConverterStatus {
    private ConverterStatus() { }

    /** Data slot 4: why a converter is idle. Codes are stable; the screen maps them to text. */
    public static final int STATUS_RUNNING = 0;
    public static final int STATUS_NO_INPUT = 1;
    public static final int STATUS_TANK_FULL = 2;
    public static final int STATUS_WASTE_FULL = 3;
    public static final int STATUS_NO_POWER = 4;
    public static final int STATUS_WRONG_FLUID = 5;

    /** Data slot 5: which fluid the tank is for. */
    public static final int FLUID_NONE = 0;
    public static final int FLUID_NUTRIENT = 1;
    public static final int FLUID_BIOFUEL = 2;

    /**
     * The idle reason for a converter (Bioreactor, Biofuel Converter), checked in the order a player
     * should fix them. Pure, so it is unit-tested and shared by both machines.
     */
    public static int converterStatus(int inputCount, int inputPerCycle, boolean tankHoldsOtherFluid,
            int tankAmount, int outputPerCycle, int tankCapacity, boolean wasteFits, long energy, int energyPerTick) {
        if (tankHoldsOtherFluid) return STATUS_WRONG_FLUID;
        if (inputCount < inputPerCycle) return STATUS_NO_INPUT;
        if (tankAmount + outputPerCycle > tankCapacity) return STATUS_TANK_FULL;
        if (!wasteFits) return STATUS_WASTE_FULL;
        if (energy < energyPerTick) return STATUS_NO_POWER;
        return STATUS_RUNNING;
    }
}
