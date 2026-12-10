package org.arkecosystem.crypto.transactions.deserializers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.arkecosystem.crypto.enums.TransactionTypeGroup;
import org.arkecosystem.crypto.transactions.Deserializer;
import org.arkecosystem.crypto.transactions.FixtureLoader;
import org.arkecosystem.crypto.transactions.types.Transaction;
import org.junit.jupiter.api.Test;

public class HtlcLockTest {
    @Test
    void passphrase() {
        Map<String, Object> fixture = FixtureLoader.load("transactions/v2-ecdsa/htlc-lock-sign");

        Map<String, Object> data = (Map<String, Object>) fixture.get("data");

        Transaction actual = new Deserializer(fixture.get("serialized").toString()).deserialize();

        assertEquals(((Double) data.get("version")).intValue(), actual.version);
        assertEquals(((Double) data.get("network")).intValue(), actual.network);
        assertEquals(TransactionTypeGroup.CORE.getValue(), actual.typeGroup);
        assertEquals(((Double) data.get("type")).intValue(), actual.type);
        assertEquals((Long.valueOf((String) data.get("nonce"))), actual.nonce);
        assertEquals(data.get("senderPublicKey").toString(), actual.senderPublicKey);
        assertEquals((Long.valueOf((String) data.get("fee"))), actual.fee);
        assertEquals(data.get("signature").toString(), actual.signature);
        assertEquals(data.get("id").toString(), actual.id);

        Map<String, Object> asset =
                (Map<String, Object>) ((Map<String, Object>) data.get("asset")).get("lock");

        assertEquals((asset.get("secretHash")), actual.asset.htlcLockAsset.secretHash);
        Map<String, Object> assetExpiration = ((Map<String, Object>) asset.get("expiration"));
        assertEquals(
                ((Double) assetExpiration.get("type")).intValue(),
                actual.asset.htlcLockAsset.expiration.type.getValue());
        assertEquals(
                ((Double) assetExpiration.get("value")).intValue(),
                actual.asset.htlcLockAsset.expiration.value);
        assertEquals((Long.valueOf((String) data.get("amount"))), actual.amount);
    }

    @Test
    void passphraseVendorField() {
        Map<String, Object> fixture =
                FixtureLoader.load("transactions/v2-ecdsa/htlc-lock-with-vendor-field-sign");

        Map<String, Object> data = (Map<String, Object>) fixture.get("data");

        Transaction actual = new Deserializer(fixture.get("serialized").toString()).deserialize();

        assertEquals(((Double) data.get("version")).intValue(), actual.version);
        assertEquals(((Double) data.get("network")).intValue(), actual.network);
        assertEquals(TransactionTypeGroup.CORE.getValue(), actual.typeGroup);
        assertEquals(((Double) data.get("type")).intValue(), actual.type);
        assertEquals((Long.valueOf((String) data.get("nonce"))), actual.nonce);
        assertEquals(data.get("senderPublicKey").toString(), actual.senderPublicKey);
        assertEquals((Long.valueOf((String) data.get("fee"))), actual.fee);
        assertEquals(data.get("signature").toString(), actual.signature);
        assertEquals(data.get("id").toString(), actual.id);

        Map<String, Object> asset =
                (Map<String, Object>) ((Map<String, Object>) data.get("asset")).get("lock");

        assertEquals((asset.get("secretHash")), actual.asset.htlcLockAsset.secretHash);
        Map<String, Object> assetExpiration = ((Map<String, Object>) asset.get("expiration"));
        assertEquals(
                ((Double) assetExpiration.get("type")).intValue(),
                actual.asset.htlcLockAsset.expiration.type.getValue());
        assertEquals(
                ((Double) assetExpiration.get("value")).intValue(),
                actual.asset.htlcLockAsset.expiration.value);
        assertEquals((Long.valueOf((String) data.get("amount"))), actual.amount);
        assertEquals(data.get("vendorField").toString(), actual.vendorField);
    }

    @Test
    void secondPassphrase() {
        Map<String, Object> fixture =
                FixtureLoader.load("transactions/v2-ecdsa/htlc-lock-secondSign");

        Map<String, Object> data = (Map<String, Object>) fixture.get("data");

        Transaction actual = new Deserializer(fixture.get("serialized").toString()).deserialize();

        assertEquals(((Double) data.get("version")).intValue(), actual.version);
        assertEquals(((Double) data.get("network")).intValue(), actual.network);
        assertEquals(TransactionTypeGroup.CORE.getValue(), actual.typeGroup);
        assertEquals(((Double) data.get("type")).intValue(), actual.type);
        assertEquals((Long.valueOf((String) data.get("nonce"))), actual.nonce);
        assertEquals(data.get("senderPublicKey").toString(), actual.senderPublicKey);
        assertEquals((Long.valueOf((String) data.get("fee"))), actual.fee);
        assertEquals(data.get("signature").toString(), actual.signature);
        assertEquals(data.get("id").toString(), actual.id);

        Map<String, Object> asset =
                (Map<String, Object>) ((Map<String, Object>) data.get("asset")).get("lock");

        assertEquals((asset.get("secretHash")), actual.asset.htlcLockAsset.secretHash);
        Map<String, Object> assetExpiration = ((Map<String, Object>) asset.get("expiration"));
        assertEquals(
                ((Double) assetExpiration.get("type")).intValue(),
                actual.asset.htlcLockAsset.expiration.type.getValue());
        assertEquals(
                ((Double) assetExpiration.get("value")).intValue(),
                actual.asset.htlcLockAsset.expiration.value);
        assertEquals((Long.valueOf((String) data.get("amount"))), actual.amount);
        assertEquals(data.get("secondSignature").toString(), actual.secondSignature);
    }

    @Test
    void secondPassphraseVendorField() {
        Map<String, Object> fixture =
                FixtureLoader.load("transactions/v2-ecdsa/htlc-lock-with-vendor-field-secondSign");

        Map<String, Object> data = (Map<String, Object>) fixture.get("data");

        Transaction actual = new Deserializer(fixture.get("serialized").toString()).deserialize();

        assertEquals(((Double) data.get("version")).intValue(), actual.version);
        assertEquals(((Double) data.get("network")).intValue(), actual.network);
        assertEquals(TransactionTypeGroup.CORE.getValue(), actual.typeGroup);
        assertEquals(((Double) data.get("type")).intValue(), actual.type);
        assertEquals((Long.valueOf((String) data.get("nonce"))), actual.nonce);
        assertEquals(data.get("senderPublicKey").toString(), actual.senderPublicKey);
        assertEquals((Long.valueOf((String) data.get("fee"))), actual.fee);
        assertEquals(data.get("signature").toString(), actual.signature);
        assertEquals(data.get("id").toString(), actual.id);

        Map<String, Object> asset =
                (Map<String, Object>) ((Map<String, Object>) data.get("asset")).get("lock");

        assertEquals((asset.get("secretHash")), actual.asset.htlcLockAsset.secretHash);
        Map<String, Object> assetExpiration = ((Map<String, Object>) asset.get("expiration"));
        assertEquals(
                ((Double) assetExpiration.get("type")).intValue(),
                actual.asset.htlcLockAsset.expiration.type.getValue());
        assertEquals(
                ((Double) assetExpiration.get("value")).intValue(),
                actual.asset.htlcLockAsset.expiration.value);
        assertEquals((Long.valueOf((String) data.get("amount"))), actual.amount);
        assertEquals(data.get("secondSignature").toString(), actual.secondSignature);
        assertEquals(data.get("vendorField").toString(), actual.vendorField);
    }
}
