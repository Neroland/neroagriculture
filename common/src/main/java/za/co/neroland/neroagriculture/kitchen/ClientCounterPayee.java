package za.co.neroland.neroagriculture.kitchen;

import org.jetbrains.annotations.Nullable;

/** Who gets the money of the Serving Counter this player has open, when they own it. Memory only. */
public final class ClientCounterPayee {
    private static volatile @Nullable CounterPayeePayload last;

    private ClientCounterPayee() { }

    public static void accept(CounterPayeePayload payload) { last = payload; }
    public static void clear() { last = null; }

    /** The company's name, empty for the owner themselves, or null when there is nothing to choose. */
    public static @Nullable String company(int containerId) {
        CounterPayeePayload payload = last;
        return payload != null && payload.containerId() == containerId ? payload.company() : null;
    }
}
