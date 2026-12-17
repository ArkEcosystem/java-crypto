package org.arkecosystem.crypto.transactions.builder;

import java.util.Locale;
import java.util.regex.Pattern;
import org.arkecosystem.crypto.enums.Fees;
import org.arkecosystem.crypto.identities.Address;
import org.arkecosystem.crypto.identities.BlsPublicKey;
import org.arkecosystem.crypto.transactions.types.BlsPublicKeyRegistration;
import org.arkecosystem.crypto.transactions.types.Transaction;

public class BlsPublicKeyRegistrationBuilder
        extends AbstractTransactionBuilder<BlsPublicKeyRegistrationBuilder> {
    // A compressed BLS12-381 G1 public key: 48 bytes as hex
    private static final Pattern BLS_PUBLIC_KEY = Pattern.compile("^[0-9a-f]{96}$");

    public BlsPublicKeyRegistrationBuilder() {
        super();
        this.transaction.fee = Fees.BLS_PUBLIC_KEY_REGISTRATION.getValue();
    }

    public BlsPublicKeyRegistrationBuilder newBlsPublicKey(String newBlsPublicKey) {
        this.transaction.asset.blsPublicKeyAsset.newBlsPublicKey = normalize(newBlsPublicKey);
        return this;
    }

    /** The currently registered BLS public key, required when replacing it. */
    public BlsPublicKeyRegistrationBuilder oldBlsPublicKey(String oldBlsPublicKey) {
        this.transaction.asset.blsPublicKeyAsset.oldBlsPublicKey = normalize(oldBlsPublicKey);
        return this;
    }

    /**
     * Register the BLS public key derived from a validator passphrase.
     *
     * @see BlsPublicKey#fromPassphrase(String)
     */
    public BlsPublicKeyRegistrationBuilder newBlsPassphrase(String passphrase) {
        return newBlsPublicKey(BlsPublicKey.fromPassphrase(passphrase));
    }

    /**
     * Replace the BLS public key derived from the previous validator passphrase.
     *
     * @see BlsPublicKey#fromPassphrase(String)
     */
    public BlsPublicKeyRegistrationBuilder oldBlsPassphrase(String passphrase) {
        return oldBlsPublicKey(BlsPublicKey.fromPassphrase(passphrase));
    }

    @Override
    public BlsPublicKeyRegistrationBuilder sign(String passphrase) {
        this.transaction.recipientId = Address.fromPassphrase(passphrase, this.transaction.network);

        super.sign(passphrase);

        return this;
    }

    @Override
    public Transaction getTransactionInstance() {
        return new BlsPublicKeyRegistration();
    }

    @Override
    public BlsPublicKeyRegistrationBuilder instance() {
        return this;
    }

    private static String normalize(String blsPublicKey) {
        if (blsPublicKey == null) {
            throw new IllegalArgumentException("BLS public key must not be null");
        }

        String normalized = blsPublicKey.toLowerCase(Locale.ROOT);
        if (normalized.startsWith("0x")) {
            normalized = normalized.substring(2);
        }

        if (!BLS_PUBLIC_KEY.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "BLS public key must be 96 hex characters. Got " + blsPublicKey + ".");
        }

        return normalized;
    }
}
