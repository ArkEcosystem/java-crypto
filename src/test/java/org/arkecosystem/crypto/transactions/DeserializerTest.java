package org.arkecosystem.crypto.transactions;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.arkecosystem.crypto.AbstractTest;
import org.arkecosystem.crypto.configuration.Network;
import org.arkecosystem.crypto.encoding.Hex;
import org.arkecosystem.crypto.transactions.types.*;
import org.arkecosystem.crypto.utils.RlpEncoder;
import org.junit.jupiter.api.Test;

public class DeserializerTest extends AbstractTest {

    @Test
    public void it_should_deserialize_a_transfer_signed_with_a_passphrase() throws Exception {
        Map<String, Object> fixture = loadFixture("transfer");

        AbstractTransaction transaction = assertTransaction(fixture);

        assertEquals("100000000", transaction.value);

        assertTrue(transaction instanceof Transfer);
    }

    @Test
    public void it_should_deserialize_a_vote_signed_with_a_passphrase() throws Exception {
        Map<String, Object> fixture = loadFixture("vote");

        AbstractTransaction transaction = assertTransaction(fixture);

        assertTrue(transaction instanceof Vote);
    }

    @Test
    public void it_should_deserialize_a_unvote_signed_with_a_passphrase() throws Exception {
        Map<String, Object> fixture = loadFixture("unvote");

        AbstractTransaction transaction = assertTransaction(fixture);

        assertTrue(transaction instanceof Unvote);
    }

    @Test
    public void it_should_deserialize_a_validator_registration_signed_with_a_passphrase()
            throws Exception {
        Map<String, Object> fixture = loadFixture("validator-registration");

        AbstractTransaction transaction = assertTransaction(fixture);

        assertTrue(transaction instanceof ValidatorRegistration);
    }

    @Test
    public void it_should_deserialize_a_validator_resignation_signed_with_a_passphrase()
            throws Exception {
        Map<String, Object> fixture = loadFixture("validator-resignation");

        AbstractTransaction transaction = assertTransaction(fixture);

        assertTrue(transaction instanceof ValidatorResignation);
    }

    private AbstractTransaction assertTransaction(Map<String, Object> fixture) throws Exception {
        AbstractTransaction transaction =
                assertDeserialized(
                        fixture,
                        new String[] {
                            "id", "nonce", "gasPrice", "gasLimit",
                        });

        assertTrue(transaction.verify());

        return transaction;
    }

    private AbstractTransaction assertDeserialized(Map<String, Object> fixture, String[] keys)
            throws Exception {
        String serializedHex = (String) fixture.get("serialized");

        Deserializer deserializer = new Deserializer(serializedHex);
        AbstractTransaction transaction = deserializer.deserialize();

        byte[] reserializedBytes = transaction.serialize(false);
        String reserializedHex = Hex.encode(reserializedBytes);

        assertEquals(serializedHex, reserializedHex, "Serialized transaction does not match");

        Map<String, Object> expectedData = (Map<String, Object>) fixture.get("data");

        for (String key : keys) {
            Object expectedValue = expectedData.get(key);
            Object actualValue = getFieldValue(transaction, key);

            if (expectedValue != null) {
                if (expectedValue instanceof Number) {
                    assertEquals(
                            ((Number) expectedValue).longValue(),
                            ((Number) actualValue).longValue(),
                            "Field " + key + " does not match");
                } else {
                    assertEquals(
                            expectedValue.toString(),
                            actualValue.toString(),
                            "Field " + key + " does not match");
                }
            } else {
                assertNull(actualValue, "Field " + key + " should be null");
            }
        }

        return transaction;
    }

    private Object getFieldValue(AbstractTransaction transaction, String field) {
        switch (field) {
            case "id":
                return transaction.id;
            case "nonce":
                return transaction.nonce;
            case "gasPrice":
                return transaction.gasPrice;
            case "gasLimit":
                return transaction.gasLimit;
            case "signature":
                return transaction.signature;
            default:
                return null;
        }
    }

    @Test
    public void it_should_deserialize_a_validator_update_signed_with_a_passphrase()
            throws Exception {
        Map<String, Object> fixture = loadFixture("validator-update");

        AbstractTransaction transaction = assertTransaction(fixture);

        assertTrue(transaction instanceof ValidatorUpdate);
    }

    @Test
    public void it_should_deserialize_a_contract_call_without_a_recipient_or_data() {
        EvmCall evmCall = new EvmCall();
        evmCall.nonce = 1;
        evmCall.gasPrice = 5_000_000_000L;
        evmCall.gasLimit = 21_000;
        evmCall.sign(this.passphrase);

        AbstractTransaction transaction =
                new Deserializer(Hex.encode(evmCall.serialize())).deserialize();

        assertTrue(transaction instanceof EvmCall);
        assertEquals("", transaction.recipientAddress);
        assertEquals("", transaction.data);
        assertTrue(transaction.verify());
    }

    @Test
    public void it_should_deserialize_a_transaction_without_signature_fields() {
        List<Object> fields = Arrays.asList(1, 5_000_000_000L, 21_000, new byte[0], 0, new byte[0]);

        AbstractTransaction transaction =
                new Deserializer(RlpEncoder.encodeToHex(fields)).deserialize();

        assertNull(transaction.signature);
        assertNull(transaction.senderPublicKey);
        assertEquals(1, transaction.nonce);
        assertNotNull(transaction.id);
    }

    @Test
    public void it_should_deserialize_a_transaction_with_empty_signature_fields() {
        List<Object> fields =
                Arrays.asList(
                        1,
                        5_000_000_000L,
                        21_000,
                        new byte[0],
                        0,
                        new byte[0],
                        new byte[0],
                        new byte[0],
                        new byte[0]);

        AbstractTransaction transaction =
                new Deserializer(RlpEncoder.encodeToHex(fields)).deserialize();

        assertNull(transaction.signature);
    }

    @Test
    public void it_should_try_to_recover_a_signature_with_an_empty_r_value() {
        List<Object> fields =
                Arrays.asList(
                        1,
                        5_000_000_000L,
                        21_000,
                        new byte[0],
                        0,
                        new byte[0],
                        Network.get().chainId() * 2 + 35,
                        new byte[0],
                        new byte[] {1});

        Deserializer deserializer = new Deserializer(RlpEncoder.encodeToHex(fields));

        assertThrows(IllegalArgumentException.class, deserializer::deserialize);
    }
}
