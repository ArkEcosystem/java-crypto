package org.arkecosystem.crypto.encoding;

import com.google.common.io.BaseEncoding;

public final class Hex {

    private Hex() {}

    public static String encode(byte[] value) {
        return BaseEncoding.base16().lowerCase().encode(value);
    }

    public static byte[] decode(String value) {
        return BaseEncoding.base16().lowerCase().decode(value);
    }
}
