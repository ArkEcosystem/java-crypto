package org.arkecosystem.crypto.signature;

import org.arkecosystem.crypto.Schnorr;
import org.bitcoinj.crypto.ECKey;

public class SchnorrSigner implements Signer {
    @Override
    public byte[] sign(byte[] message, ECKey privateKey) {
        return Schnorr.schnorrSign(message, privateKey.getPrivKey());
    }
}
