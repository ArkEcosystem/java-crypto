package org.arkecosystem.crypto.signature;

import org.bitcoinj.crypto.ECKey;

public interface Signer {

    byte[] sign(byte[] message, ECKey key);
}
