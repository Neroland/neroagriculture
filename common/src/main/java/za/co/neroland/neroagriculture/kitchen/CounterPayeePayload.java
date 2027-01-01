package za.co.neroland.neroagriculture.kitchen;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;

/**
 * Who gets the money of the Serving Counter its owner has open. Sent to that owner alone, never to a customer.
 *
 * @param company the company's name, or empty when the owner keeps the money themselves
 */
public record CounterPayeePayload(int containerId, String company) implements CustomPacketPayload {
    private static final int MAX_NAME_LENGTH = 64;
    //? if >=1.20.5 {
    public static final Type<CounterPayeePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
            NeroAgricultureCommon.MOD_ID, "counter_payee"));
    //?} else {
    /*public static final Type<CounterPayeePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
            NeroAgricultureCommon.MOD_ID, "counter_payee"), CounterPayeePayload.class);
    *///?}
    public static final StreamCodec<RegistryFriendlyByteBuf, CounterPayeePayload> STREAM_CODEC =
            StreamCodec.of(CounterPayeePayload::write, CounterPayeePayload::read);

    public CounterPayeePayload {
        if (company.length() > MAX_NAME_LENGTH) company = company.substring(0, MAX_NAME_LENGTH);
    }

    private static void write(RegistryFriendlyByteBuf buffer, CounterPayeePayload payload) {
        buffer.writeVarInt(payload.containerId);
        buffer.writeUtf(payload.company, MAX_NAME_LENGTH);
    }

    private static CounterPayeePayload read(RegistryFriendlyByteBuf buffer) {
        return new CounterPayeePayload(buffer.readVarInt(), buffer.readUtf(MAX_NAME_LENGTH));
    }

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
