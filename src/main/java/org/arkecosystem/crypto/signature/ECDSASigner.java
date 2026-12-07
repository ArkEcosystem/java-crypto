package org.arkecosystem.crypto.signature;

import org.bitcoinj.base.Sha256Hash;
import org.bitcoinj.crypto.ECKey;

public class ECDSASigner implements Signer {
    @Override
    public byte[] sign(byte[] message, ECKey privateKey) {
        return privateKey.sign(Sha256Hash.wrap(message)).encodeToDER();
    }
}
