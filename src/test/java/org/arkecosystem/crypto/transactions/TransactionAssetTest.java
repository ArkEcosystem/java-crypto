package org.arkecosystem.crypto.transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class TransactionAssetTest {

    @Test
    public void it_should_only_include_the_evm_call_by_default() {
        Map<String, Object> evmCall = new HashMap<>();
        evmCall.put("gasLimit", 1000000L);
        evmCall.put("payload", "");

        Map<String, Object> expected = new HashMap<>();
        expected.put("evmCall", evmCall);

        assertEquals(expected, new TransactionAsset().toHashMap());
    }

    @Test
    public void it_should_include_the_vote_and_validator_public_key_when_set() {
        TransactionAsset asset = new TransactionAsset();
        asset.vote = "vote";
        asset.validatorPublicKey = "public-key";

        Map<String, Object> map = asset.toHashMap();

        assertEquals("vote", map.get("vote"));
        assertEquals("public-key", map.get("validatorPublicKey"));
    }

    @Test
    public void it_should_skip_null_values() {
        TransactionAsset asset = new TransactionAsset();
        asset.evmCall = null;
        asset.vote = null;
        asset.validatorPublicKey = null;

        assertEquals(new HashMap<>(), asset.toHashMap());
    }
}
