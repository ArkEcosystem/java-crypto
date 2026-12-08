package org.arkecosystem.crypto.transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.arkecosystem.crypto.configuration.Network;
import org.arkecosystem.crypto.encoding.Hex;
import org.arkecosystem.crypto.networks.Devnet;
import org.arkecosystem.crypto.transactions.types.Transfer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SerializerTest {

    // 0xff, version, network, typeGroup, type, nonce, senderPublicKey and fee
    private static final int VENDOR_FIELD_OFFSET = 58;

    @BeforeEach
    public void setUp() {
        Network.set(new Devnet());
    }

    @Test
    public void it_should_default_the_version_and_network() {
        byte[] bytes = Serializer.serialize(transfer(), true, true, true);

        assertEquals(0x01, bytes[1]);
        assertEquals(new Devnet().version(), bytes[2]);
    }

    @Test
    public void it_should_serialize_the_vendor_field_hex_when_there_is_no_vendor_field() {
        Transfer transfer = transfer();
        transfer.vendorField = "";
        transfer.vendorFieldHex = "abcd";

        byte[] bytes = Serializer.serialize(transfer, true, true, true);

        assertEquals(2, bytes[VENDOR_FIELD_OFFSET]);
        assertEquals(
                "abcd",
                Hex.encode(
                        new byte[] {
                            bytes[VENDOR_FIELD_OFFSET + 1], bytes[VENDOR_FIELD_OFFSET + 2]
                        }));
    }

    @Test
    public void it_should_serialize_an_empty_vendor_field_without_vendor_field_hex() {
        Transfer transfer = transfer();
        transfer.vendorFieldHex = "";

        byte[] bytes = Serializer.serialize(transfer, true, true, true);

        assertEquals(0, bytes[VENDOR_FIELD_OFFSET]);
    }

    private static Transfer transfer() {
        Transfer transfer = new Transfer();
        transfer.recipientId = "D61mfSggzbvQgTUe6JhYKH2doHaqJ3Dyib";
        transfer.amount = 1;
        return transfer;
    }
}
