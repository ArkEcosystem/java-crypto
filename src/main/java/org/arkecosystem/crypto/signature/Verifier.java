package org.arkecosystem.crypto.signature;

import org.bitcoinj.crypto.ECKey;

public interface Verifier {

    boolean verify(byte[] hash, ECKey key, byte[] signature);
}
