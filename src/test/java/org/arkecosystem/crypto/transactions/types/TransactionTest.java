package org.arkecosystem.crypto.transactions.types;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.Gson;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.arkecosystem.crypto.identities.PublicKey;
import org.arkecosystem.crypto.transactions.Deserializer;
import org.arkecosystem.crypto.transactions.FixtureLoader;
import org.junit.jupiter.api.Test;

public class TransactionTest {

    @Test
    public void it_should_serialize_to_json() {
        Transaction transaction = load("transactions/v2-ecdsa/transfer-sign");

        Map<String, Object> json = new Gson().fromJson(transaction.toJson(), Map.class);

        assertEquals(transaction.id, json.get("id"));
        assertEquals(transaction.recipientId, json.get("recipientId"));
    }

    @Test
    public void it_should_leave_out_an_empty_vendor_field() {
        Transaction transaction = load("transactions/v2-ecdsa/transfer-sign");
        transaction.vendorField = "";

        assertFalse(transaction.toHashMap().containsKey("vendorField"));
    }

    @Test
    public void it_should_leave_out_an_empty_asset() {
        Transaction transaction =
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
                        return new HashMap<>();
                    }
                };

        assertFalse(transaction.toHashMap().containsKey("asset"));
    }

    @Test
    public void it_should_not_verify_a_multi_signature_without_signatures() {
        Transaction transaction = load("transactions/v2-schnorr/transfer-multiSign");
        transaction.signatures = new ArrayList<>();

        assertFalse(transaction.multiVerify(2, multiSignaturePublicKeys()));
    }

    @Test
    public void it_should_throw_for_a_duplicate_multi_signature_participant() {
        Transaction transaction = load("transactions/v2-schnorr/transfer-multiSign");
        String first = transaction.signatures.get(0);
        transaction.signatures = Arrays.asList(first, first);

        RuntimeException thrown =
                assertThrows(
                        RuntimeException.class,
                        () -> transaction.multiVerify(2, multiSignaturePublicKeys()));
        assertEquals("Duplicate participant in multi signature", thrown.getMessage());
    }

    private static Transaction load(String fixture) {
        return new Deserializer(FixtureLoader.load(fixture).get("serialized").toString())
                .deserialize();
    }

    private static List<String> multiSignaturePublicKeys() {
        return Arrays.asList(
                PublicKey.fromPassphrase("this is a top secret passphrase 1"),
                PublicKey.fromPassphrase("this is a top secret passphrase 2"),
                PublicKey.fromPassphrase("this is a top secret passphrase 3"));
    }
}
