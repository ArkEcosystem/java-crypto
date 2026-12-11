package org.arkecosystem.crypto.transactions.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.arkecosystem.crypto.configuration.Network;
import org.arkecosystem.crypto.encoding.Hex;
import org.arkecosystem.crypto.enums.CoreTransactionTypes;
import org.arkecosystem.crypto.enums.Fees;
import org.arkecosystem.crypto.identities.Address;
import org.arkecosystem.crypto.networks.Mainnet;
import org.arkecosystem.crypto.transactions.FixtureLoader;
import org.arkecosystem.crypto.transactions.Serializer;
import org.arkecosystem.crypto.transactions.types.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BlsPublicKeyRegistrationBuilderTest {
    private static final String PASSPHRASE = "this is a top secret passphrase";
    private static final String SECOND_PASSPHRASE = "this is a top secret second passphrase";
    private static final String NEW_BLS_PUBLIC_KEY =
            "87c4f4ed39e8246ac0c51ea780740a26afc60d5981d07b3aaa06d4fa4a787099f40dc7c3da327bcf03af63e08dba6ccc";
    private static final String OLD_BLS_PUBLIC_KEY =
            "a4ac111ac569b2e1c17bdd7735b8887d6fb2a610c48576c27202238610fea48ecdb534b4a878542f06079be5cce0ea3e";

    @BeforeEach
    void useTheFixtureNetwork() {
        // The Core fixtures were generated for mainnet, other tests may change the global network
        Network.set(new Mainnet());
    }

    @Test
    void buildsARegistrationMatchingTheCoreFixture() {
        Transaction actual =
                new BlsPublicKeyRegistrationBuilder()
                        .newBlsPublicKey(NEW_BLS_PUBLIC_KEY)
                        .nonce(1)
                        .sign(PASSPHRASE)
                        .transaction;

        assertTrue(actual.verify());
        assertEquals(CoreTransactionTypes.BLS_PUBLIC_KEY_REGISTRATION.getValue(), actual.type);
        assertEquals(Fees.BLS_PUBLIC_KEY_REGISTRATION.getValue(), actual.fee);
        assertEquals(Address.fromPassphrase(PASSPHRASE), actual.recipientId);
        assertMatchesFixture("transactions/v2-schnorr/bls-public-key-registration-sign", actual);

        HashMap asset = (HashMap) actual.toHashMap().get("asset");
        HashMap blsPublicKey = (HashMap) asset.get("blsPublicKey");
        assertEquals(NEW_BLS_PUBLIC_KEY, blsPublicKey.get("newBlsPublicKey"));
        assertFalse(blsPublicKey.containsKey("oldBlsPublicKey"));
    }

    @Test
    void buildsAKeyReplacementMatchingTheCoreFixture() {
        Transaction actual =
                new BlsPublicKeyRegistrationBuilder()
                        .oldBlsPublicKey(OLD_BLS_PUBLIC_KEY)
                        .newBlsPublicKey(NEW_BLS_PUBLIC_KEY)
                        .nonce(1)
                        .sign(PASSPHRASE)
                        .transaction;

        assertTrue(actual.verify());
        assertMatchesFixture(
                "transactions/v2-schnorr/bls-public-key-registration-with-old-key-sign", actual);

        HashMap asset = (HashMap) actual.toHashMap().get("asset");
        HashMap blsPublicKey = (HashMap) asset.get("blsPublicKey");
        assertEquals(OLD_BLS_PUBLIC_KEY, blsPublicKey.get("oldBlsPublicKey"));
        assertEquals(NEW_BLS_PUBLIC_KEY, blsPublicKey.get("newBlsPublicKey"));
    }

    @Test
    void buildsASecondSignedRegistrationMatchingTheCoreFixture() {
        Transaction actual =
                new BlsPublicKeyRegistrationBuilder()
                        .newBlsPublicKey(NEW_BLS_PUBLIC_KEY)
                        .nonce(1)
                        .sign(PASSPHRASE)
                        .secondSign(SECOND_PASSPHRASE)
                        .transaction;

        assertTrue(actual.verify());
        assertTrue(
                actual.secondVerify(
                        "03699e966b2525f9088a6941d8d94f7869964a000efe65783d78ac82e1199fe609"));
        assertMatchesFixture(
                "transactions/v2-schnorr/bls-public-key-registration-secondSign", actual);
    }

    @Test
    void normalizesPrefixedAndUppercaseKeys() {
        Transaction actual =
                new BlsPublicKeyRegistrationBuilder()
                        .oldBlsPublicKey("0x" + OLD_BLS_PUBLIC_KEY.toUpperCase())
                        .newBlsPublicKey("0X" + NEW_BLS_PUBLIC_KEY)
                        .transaction;

        assertEquals(OLD_BLS_PUBLIC_KEY, actual.asset.blsPublicKeyAsset.oldBlsPublicKey);
        assertEquals(NEW_BLS_PUBLIC_KEY, actual.asset.blsPublicKeyAsset.newBlsPublicKey);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                "0x",
                // 47 bytes
                "87c4f4ed39e8246ac0c51ea780740a26afc60d5981d07b3aaa06d4fa4a787099f40dc7c3da327bcf03af63e08dba6c",
                // 49 bytes
                "87c4f4ed39e8246ac0c51ea780740a26afc60d5981d07b3aaa06d4fa4a787099f40dc7c3da327bcf03af63e08dba6ccc00",
                // not hex
                "zzc4f4ed39e8246ac0c51ea780740a26afc60d5981d07b3aaa06d4fa4a787099f40dc7c3da327bcf03af63e08dba6ccc",
            })
    void rejectsInvalidKeys(String blsPublicKey) {
        BlsPublicKeyRegistrationBuilder builder = new BlsPublicKeyRegistrationBuilder();

        assertThrows(IllegalArgumentException.class, () -> builder.newBlsPublicKey(blsPublicKey));
        assertThrows(IllegalArgumentException.class, () -> builder.oldBlsPublicKey(blsPublicKey));
    }

    @Test
    void rejectsNullKeys() {
        BlsPublicKeyRegistrationBuilder builder = new BlsPublicKeyRegistrationBuilder();

        assertThrows(IllegalArgumentException.class, () -> builder.newBlsPublicKey(null));
        assertThrows(IllegalArgumentException.class, () -> builder.oldBlsPublicKey(null));
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_11)
    void buildsAKeyReplacementFromBlsPassphrases() {
        Transaction actual =
                new BlsPublicKeyRegistrationBuilder()
                        .oldBlsPassphrase(
                                "half fabric screen husband razor shock wise gold goddess grain fence doctor two exercise school garage bone early example basket scale street nephew fold")
                        .newBlsPassphrase(
                                "jealous flee math risk vacuum attack borrow merge suggest unique ankle amount section they secret symbol salon afford luxury mass adapt key impulse want")
                        .nonce(1)
                        .sign(PASSPHRASE)
                        .transaction;

        assertMatchesFixture(
                "transactions/v2-schnorr/bls-public-key-registration-with-old-key-sign", actual);
    }

    @Test
    void requiresANewKeyToSign() {
        BlsPublicKeyRegistrationBuilder builder =
                new BlsPublicKeyRegistrationBuilder().oldBlsPublicKey(OLD_BLS_PUBLIC_KEY);

        assertThrows(IllegalStateException.class, () -> builder.sign(PASSPHRASE));
    }

    private static void assertMatchesFixture(String file, Transaction actual) {
        Map<String, Object> fixture = FixtureLoader.load(file);
        Map<String, Object> data = (Map<String, Object>) fixture.get("data");

        assertEquals(
                fixture.get("serialized").toString(), Hex.encode(Serializer.serialize(actual)));
        assertEquals(data.get("id").toString(), actual.id);
    }
}
