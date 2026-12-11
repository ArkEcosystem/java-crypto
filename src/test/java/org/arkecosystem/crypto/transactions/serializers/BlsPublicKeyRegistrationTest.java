package org.arkecosystem.crypto.transactions.serializers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.arkecosystem.crypto.encoding.Hex;
import org.arkecosystem.crypto.transactions.Deserializer;
import org.arkecosystem.crypto.transactions.FixtureLoader;
import org.arkecosystem.crypto.transactions.Serializer;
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
    void reserializesTheCoreFixture(String file) {
        Map<String, Object> fixture = FixtureLoader.load(file);
        Transaction transaction =
                new Deserializer(fixture.get("serialized").toString()).deserialize();

        String actual = Hex.encode(Serializer.serialize(transaction));

        assertEquals(fixture.get("serialized").toString(), actual);
    }
}
