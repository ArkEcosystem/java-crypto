package org.arkecosystem.crypto.identities;

import supranational.blst.P1;
import supranational.blst.SecretKey;

/**
 * Holds every reference to the optional blst-java dependency, so that it is only loaded when a BLS
 * key is derived and a missing library surfaces as a catchable {@link LinkageError}.
 */
final class BlstKeyDerivation {
    private BlstKeyDerivation() {}

    static byte[] publicKeyFromSeed(byte[] seed) {
        SecretKey master = new SecretKey();
        master.derive_master_eip2333(seed);

        SecretKey child = new SecretKey();
        child.derive_child_eip2333(master, 0L);

        return new P1(child).compress();
    }
}
