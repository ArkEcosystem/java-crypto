package org.arkecosystem.crypto.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.arkecosystem.crypto.configuration.Network;
import org.arkecosystem.crypto.networks.INetwork;
import org.junit.jupiter.api.Test;

class SlotTest {

    @Test
    void time() {
        assertEquals(true, Integer.class.isInstance(Slot.time()));
    }

    @Test
    void epoch() {
        assertEquals(1_490_101_200_000L, Slot.epoch());
    }

    @Test
    void it_should_return_zero_when_the_network_epoch_cannot_be_parsed() {
        INetwork previous = Network.get();
        Network.set(
                new INetwork() {
                    public int chainId() {
                        return previous.chainId();
                    }

                    public int version() {
                        return previous.version();
                    }

                    public int wif() {
                        return previous.wif();
                    }

                    public String epoch() {
                        return "not a date";
                    }
                });

        try {
            assertEquals(0, Slot.epoch());
        } finally {
            Network.set(previous);
        }
    }
}
