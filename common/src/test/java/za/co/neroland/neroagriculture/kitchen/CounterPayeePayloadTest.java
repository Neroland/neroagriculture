package za.co.neroland.neroagriculture.kitchen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class CounterPayeePayloadTest {
    @AfterEach
    void forget() { ClientCounterPayee.clear(); }

    @Test
    void theNameArrivesAsItWasSent() {
        CounterPayeePayload payload = new CounterPayeePayload(3, "Harvest Table");
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        CounterPayeePayload.STREAM_CODEC.encode(buffer, payload);
        assertEquals(payload, CounterPayeePayload.STREAM_CODEC.decode(buffer));
        assertEquals(0, buffer.readableBytes());
        buffer.release();
        assertEquals(64, new CounterPayeePayload(3, "a".repeat(200)).company().length());
    }

    @Test
    void onlyTheOpenCounterShowsIt() {
        ClientCounterPayee.accept(new CounterPayeePayload(3, ""));
        assertEquals("", ClientCounterPayee.company(3));
        assertNull(ClientCounterPayee.company(4));
        ClientCounterPayee.clear();
        assertNull(ClientCounterPayee.company(3));
    }
}
