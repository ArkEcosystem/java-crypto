package org.arkecosystem.crypto.transactions.deserializers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.arkecosystem.crypto.enums.TransactionTypeGroup;
import org.arkecosystem.crypto.transactions.Deserializer;
import org.arkecosystem.crypto.transactions.FixtureLoader;
import org.arkecosystem.crypto.transactions.types.Transaction;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BlsPublicKeyRegistrationTest {
    @ParameterizedTest
    @ValueSource(
            strings = {
                "transactions/v2-schnorr/bls-public-key-registration-sign",
                "transactions/v2-schnorr/bls-public-key-registration-with-old-key-sign",
                "transactions/v2-schnorr/bls-public-key-registration-secondSign",
                "transactions/v2-schnorr/bls-public-key-registration-multiSign",
            })
    void deserializesTheCoreFixture(String file) {
        Map<String, Object> fixture = FixtureLoader.load(file);

        Map<String, Object> data = (Map<String, Object>) fixture.get("data");

        Transaction actual = new Deserializer(fixture.get("serialized").toString()).deserialize();

        assertEquals(((Double) data.get("version")).intValue(), actual.version);
        assertEquals(((Double) data.get("network")).intValue(), actual.network);
        assertEquals(TransactionTypeGroup.CORE.getValue(), actual.typeGroup);
        assertEquals(((Double) data.get("type")).intValue(), actual.type);
        assertEquals((Long.valueOf((String) data.get("nonce"))), actual.nonce);
        assertEquals(data.get("senderPublicKey").toString(), actual.senderPublicKey);
        assertEquals((Long.valueOf((String) data.get("fee"))), actual.fee);
        assertEquals(data.get("signature"), actual.signature);
        assertEquals(data.get("secondSignature"), actual.secondSignature);
        assertEquals(data.get("signatures"), actual.signatures);
        assertEquals(data.get("id").toString(), actual.id);

        Map<String, Object> asset = (Map<String, Object>) data.get("asset");
        Map<String, Object> blsPublicKey = (Map<String, Object>) asset.get("blsPublicKey");
        assertEquals(
                blsPublicKey.get("newBlsPublicKey"),
                actual.asset.blsPublicKeyAsset.newBlsPublicKey);
        assertEquals(
                blsPublicKey.get("oldBlsPublicKey"),
                actual.asset.blsPublicKeyAsset.oldBlsPublicKey);
        assertEquals(blsPublicKey, actual.assetToHashMap().get("blsPublicKey"));
    }
}
