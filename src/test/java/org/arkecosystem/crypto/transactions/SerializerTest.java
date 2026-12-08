package org.arkecosystem.crypto.transactions;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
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
    public void it_should_serialize_vendor_field_hex_like_the_same_vendor_field() {
        Transfer withHex = transfer();
        withHex.vendorField = "";
        withHex.vendorFieldHex = Hex.encode("hello".getBytes(StandardCharsets.UTF_8));
        Transfer withText = transfer();
        withText.vendorField = "hello";

        byte[] bytes = Serializer.serialize(withHex, true, true, true);

        assertArrayEquals(Serializer.serialize(withText, true, true, true), bytes);
        assertEquals("hello", new Deserializer(Hex.encode(bytes)).deserialize().vendorField);
    }

    @Test
    public void it_should_serialize_a_non_ascii_vendor_field_as_utf8() {
        // 7 characters but 10 UTF-8 bytes
        String vendorField = "h\u00e9llo \u2713";
        Transfer transfer = transfer();
        transfer.vendorField = vendorField;

        byte[] bytes = Serializer.serialize(transfer, true, true, true);

        assertEquals(10, bytes[VENDOR_FIELD_OFFSET]);
        assertEquals(vendorField, new Deserializer(Hex.encode(bytes)).deserialize().vendorField);
    }

    @Test
    public void it_should_round_trip_a_vendor_field_longer_than_127_bytes() {
        StringBuilder vendorField = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            vendorField.append('a');
        }
        Transfer transfer = transfer();
        transfer.vendorField = vendorField.toString();

        Transfer deserialized =
                (Transfer)
                        new Deserializer(
                                        Hex.encode(
                                                Serializer.serialize(transfer, true, true, true)))
                                .deserialize();

        assertEquals(transfer.vendorField, deserialized.vendorField);
        assertEquals(transfer.recipientId, deserialized.recipientId);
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
        transfer.typeGroup = transfer.getTransactionTypeGroup();
        transfer.type = transfer.getTransactionType();
        transfer.recipientId = "D61mfSggzbvQgTUe6JhYKH2doHaqJ3Dyib";
        transfer.amount = 1;
        return transfer;
    }
}
