package org.arkecosystem.crypto.identities;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import org.arkecosystem.crypto.encoding.Hex;
import org.bouncycastle.crypto.digests.SHA512Digest;
import org.bouncycastle.crypto.generators.PKCS5S2ParametersGenerator;
import org.bouncycastle.crypto.params.KeyParameter;

public final class BlsPublicKey {
    // Word counts accepted by Mainsail's BLS key derivation (@scure/bip39)
    private static final List<Integer> MNEMONIC_WORD_COUNTS = Arrays.asList(12, 15, 18, 21, 24);

    private BlsPublicKey() {}

    /**
     * Derive the BLS public key that Mainsail derives for a validator passphrase: BIP39 seed,
     * EIP-2333 child key 0, compressed BLS12-381 G1 public key.
     *
     * <p>Requires Java 11+ and the optional {@code foundation.icon:blst-java} dependency.
     *
     * @throws IllegalArgumentException if the passphrase is not 12, 15, 18, 21 or 24 words
     * @throws UnsupportedOperationException if blst-java is missing or cannot be loaded
     */
    public static String fromPassphrase(String passphrase) {
        String normalized = Normalizer.normalize(passphrase, Normalizer.Form.NFKD);

        // Split on single spaces, keeping empty words, as Mainsail does
        if (!MNEMONIC_WORD_COUNTS.contains(normalized.split(" ", -1).length)) {
            throw new IllegalArgumentException(
                    "BLS passphrase must be a 12, 15, 18, 21 or 24 word mnemonic");
        }

        byte[] seed = toSeed(normalized);

        byte[] publicKey;
        try {
            // Only blst-java is touched here, so a LinkageError means it is missing or unusable
            publicKey = BlstKeyDerivation.publicKeyFromSeed(seed);
        } catch (LinkageError e) {
            throw new UnsupportedOperationException(
                    "Deriving a BLS public key requires Java 11+ and the"
                            + " foundation.icon:blst-java dependency",
                    e);
        }

        return Hex.encode(publicKey);
    }

    // BIP39 seed with an empty BIP39 passphrase
    private static byte[] toSeed(String normalizedMnemonic) {
        PKCS5S2ParametersGenerator generator = new PKCS5S2ParametersGenerator(new SHA512Digest());
        generator.init(
                normalizedMnemonic.getBytes(StandardCharsets.UTF_8),
                "mnemonic".getBytes(StandardCharsets.UTF_8),
                2048);

        return ((KeyParameter) generator.generateDerivedParameters(512)).getKey();
    }
}
