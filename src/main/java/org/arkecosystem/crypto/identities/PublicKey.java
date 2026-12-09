package org.arkecosystem.crypto.identities;

public final class PublicKey {

    private PublicKey() {}

    public static String fromPassphrase(String passphrase) {
        return PrivateKey.fromPassphrase(passphrase).getPublicKeyAsHex();
    }
}
