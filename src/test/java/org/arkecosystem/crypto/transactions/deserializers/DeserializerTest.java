package org.arkecosystem.crypto.transactions.deserializers;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.arkecosystem.crypto.encoding.Hex;
import org.arkecosystem.crypto.transactions.Deserializer;
import org.arkecosystem.crypto.transactions.FixtureLoader;
import org.arkecosystem.crypto.transactions.Serializer;
import org.arkecosystem.crypto.transactions.types.Transaction;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DeserializerTest {
    @Test
    void checkNewTransactionType() {
        Map<String, Object> fixture = FixtureLoader.load("transactions/v2-ecdsa/transfer-sign");

        Deserializer deserializer = new Deserializer(fixture.get("serialized").toString());
        deserializer.setNewTransactionType(
                new Transaction() {
                    @Override
                    public byte[] serialize() {
                        return new byte[0];
                    }

                    @Override
                    public void deserialize(ByteBuffer buffer) {}

                    @Override
                    public int getTransactionType() {
                        return 1;
                    }

                    @Override
                    public int getTransactionTypeGroup() {
                        return 2;
                    }

                    @Override
                    public HashMap<String, Object> assetToHashMap() {
                        return null;
                    }
                });

        assertTrue(deserializer.hasTransactionType(2, 1));
        assertFalse(deserializer.hasTransactionType(2, 2));
        assertFalse(deserializer.hasTransactionType(3, 1));
    }

    @Test
    void checkNewTransactionToCoreGroup() {
        Map<String, Object> fixture = FixtureLoader.load("transactions/v2-ecdsa/transfer-sign");

        Deserializer deserializer = new Deserializer(fixture.get("serialized").toString());
        deserializer.setNewTransactionType(
                new Transaction() {
                    @Override
                    public byte[] serialize() {
                        return new byte[0];
                    }

                    @Override
                    public void deserialize(ByteBuffer buffer) {}

                    @Override
                    public int getTransactionType() {
                        return 11;
                    }

                    @Override
                    public int getTransactionTypeGroup() {
                        return 1;
                    }

                    @Override
                    public HashMap<String, Object> assetToHashMap() {
                        return null;
                    }
                });
        assertTrue(deserializer.hasTransactionType(1, 11));
    }

    @Test
    void duplicateParticipantInMultiSignature() {
        String serialized =
                "ff0217010000000000010000000000000003fb92a2c3efaa177d8a51fc0cdf41905098d8b2cd900cbac94617492827e5f01580969800000000000000c2eb0b0000000000000000170995750207ecaf0ccf251c1265b92ad84f55366200c01c44bf33bea20a74d5acc12c5d6aafe82240f3571121382b77c871f4b33d6da2b62fdc6ca2cc6bc583abb2a69e7975be29e8d80a59c52bcff8d54514cf999e00c01c44bf33bea20a74d5acc12c5d6aafe82240f3571121382b77c871f4b33d6da2b62fdc6ca2cc6bc583abb2a69e7975be29e8d80a59c52bcff8d54514cf999e0292c299b739f0cb5e36133d85f51fff2fcc7745e8af4d0778908560c0874e3f2303e0436eabce1c09d88efab0004e61c5d6e47768aa8d2ab0cb9f14d523a38308";

        Exception thrown =
                Assertions.assertThrows(
                        RuntimeException.class,
                        () -> {
                            Deserializer deserializer = new Deserializer(serialized);
                            deserializer.deserialize();
                        });
        assertEquals("Duplicate participant in multi signature", thrown.getMessage());
    }

    @Test
    void it_should_read_a_signature_second_signature_and_multi_signature() {
        // Laid out like a multi signature registration with a second signature
        byte[] signatures = new byte[64 + 64 + 65];
        Arrays.fill(signatures, 0, 64, (byte) 1);
        Arrays.fill(signatures, 64, 128, (byte) 2);

        Transaction transaction =
                new Deserializer(unsignedTransfer() + Hex.encode(signatures)).deserialize();

        assertEquals(repeat("01", 64), transaction.signature);
        assertEquals(repeat("02", 64), transaction.secondSignature);
        assertEquals(1, transaction.signatures.size());
    }

    @Test
    void it_should_throw_when_the_schnorr_signatures_do_not_fill_the_buffer() {
        // 4160 is a multiple of 64 and 65, so two 64-byte signatures are read first,
        // leaving 4032 bytes which cannot be split into 65-byte multi signatures
        Deserializer deserializer =
                new Deserializer(unsignedTransfer() + Hex.encode(new byte[4160]));

        RuntimeException thrown = assertThrows(RuntimeException.class, deserializer::deserialize);
        assertEquals("signature buffer not exhausted", thrown.getMessage());
    }

    private static String unsignedTransfer() {
        Map<String, Object> fixture = FixtureLoader.load("transactions/v2-schnorr/transfer-sign");
        Transaction transaction =
                new Deserializer(fixture.get("serialized").toString()).deserialize();

        return Hex.encode(Serializer.serialize(transaction, true, true, true));
    }

    private static String repeat(String value, int times) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < times; i++) {
            builder.append(value);
        }
        return builder.toString();
    }
}
