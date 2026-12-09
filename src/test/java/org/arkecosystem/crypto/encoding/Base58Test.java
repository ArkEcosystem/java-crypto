package org.arkecosystem.crypto.encoding;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Base58Test {

    @Test
    void it_should_encode_and_decode_without_a_checksum() {
        byte[] value = "hello world".getBytes();

        assertEquals("StV1DL6CwTryKyV", Base58.encode(value));
        assertArrayEquals(value, Base58.decode("StV1DL6CwTryKyV"));
    }

    @Test
    void it_should_round_trip_with_a_checksum() {
        byte[] value = "hello world".getBytes();

        assertArrayEquals(value, Base58.decodeChecked(Base58.encodeChecked(value)));
    }
}
