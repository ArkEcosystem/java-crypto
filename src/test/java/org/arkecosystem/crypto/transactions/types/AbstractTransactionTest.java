package org.arkecosystem.crypto.transactions.types;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.arkecosystem.crypto.AbstractTest;
import org.arkecosystem.crypto.identities.Address;
import org.arkecosystem.crypto.transactions.builder.TransferBuilder;
import org.junit.jupiter.api.Test;

public class AbstractTransactionTest extends AbstractTest {

    private static final String RECIPIENT = "0x512F366D524157BcF734546eB29a6d687B762255";

    @Test
    public void it_should_keep_the_defaults_for_keys_missing_from_the_data() {
        EvmCall transaction = new EvmCall(new HashMap<>());

        assertEquals(0, transaction.nonce);
        assertEquals(0, transaction.gasPrice);
        assertEquals(0, transaction.gasLimit);
        assertEquals("0", transaction.value);
        assertNull(transaction.recipientAddress);
        assertNull(transaction.data);
        assertNull(transaction.vote);
    }

    @Test
    public void it_should_read_the_vote_from_the_data() {
        EvmCall transaction = new EvmCall(Collections.singletonMap("vote", RECIPIENT));

        assertEquals(RECIPIENT, transaction.vote);
    }

    @Test
    public void it_should_use_the_raw_data_as_the_payload() {
        EvmCall transaction = new EvmCall();

        assertEquals("", transaction.getPayload());

        transaction.data = "abcd";

        assertEquals("abcd", transaction.getPayload());
    }

    @Test
    public void it_should_throw_when_recovering_the_sender_without_a_valid_signature() {
        AbstractTransaction transaction = new EvmCall();

        RuntimeException missing = assertThrows(RuntimeException.class, transaction::recoverSender);
        assertEquals("Invalid signature", missing.getMessage());

        transaction.signature = "00";

        RuntimeException malformed =
                assertThrows(RuntimeException.class, transaction::recoverSender);
        assertEquals("Invalid signature", malformed.getMessage());
    }

    @Test
    public void it_should_recover_the_sender_when_verifying_without_a_public_key() {
        AbstractTransaction transaction = signedTransfer();
        String senderPublicKey = transaction.senderPublicKey;
        transaction.senderPublicKey = null;

        assertTrue(transaction.verify());
        assertEquals(senderPublicKey, transaction.senderPublicKey);
        assertEquals(Address.fromPassphrase(this.passphrase), transaction.senderAddress);
    }

    @Test
    public void it_should_not_verify_a_malformed_signature() {
        AbstractTransaction transaction = signedTransfer();
        transaction.signature = "00";

        assertFalse(transaction.verify());
    }

    @Test
    public void it_should_serialize_to_json() {
        TransferBuilder builder = new TransferBuilder().recipientAddress(RECIPIENT);

        Map<String, Object> json = new Gson().fromJson(builder.toJson(), Map.class);

        assertEquals(RECIPIENT, json.get("recipientAddress"));
        assertEquals("0", json.get("value"));
        assertEquals(builder.transaction.toJson(), builder.toJson());
    }

    @Test
    public void it_should_not_decode_a_missing_or_undecodable_payload() {
        AbstractTransaction transaction = new EvmCall();

        assertNull(transaction.decodePayload(null));
        assertNull(transaction.decodePayload(new HashMap<>()));
        assertNull(transaction.decodePayload(Collections.singletonMap("data", null)));
        assertNull(transaction.decodePayload(Collections.singletonMap("data", "")));
        assertNull(transaction.decodePayload(Collections.singletonMap("data", "deadbeef")));
    }

    private AbstractTransaction signedTransfer() {
        return new TransferBuilder().recipientAddress(RECIPIENT).sign(this.passphrase).transaction;
    }
}
