package org.arkecosystem.crypto.utils;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigInteger;
import java.util.Arrays;
import org.arkecosystem.crypto.encoding.Hex;
import org.junit.jupiter.api.Test;

class RlpEncoderTest {

    @Test
    void it_should_encode_a_list_of_strings() {
        assertEquals("c88363617483646f67", RlpEncoder.encodeToHex(Arrays.asList("cat", "dog")));
    }

    @Test
    void it_should_encode_a_string_longer_than_55_bytes_with_a_length_prefix() {
        String value = "Lorem ipsum dolor sit amet, consectetur adipisicing elit";

        assertEquals("b838" + Hex.encode(value.getBytes()), RlpEncoder.encodeToHex(value));
    }

    @Test
    void it_should_encode_hex_strings_as_bytes() {
        assertEquals("82abcd", RlpEncoder.encodeToHex("0xabcd"));
        assertEquals("820abc", RlpEncoder.encodeToHex("0xabc"));
        assertEquals("80", RlpEncoder.encodeToHex("0x"));
    }

    @Test
    void it_should_encode_numbers_as_minimal_big_endian_bytes() {
        assertEquals("820400", RlpEncoder.encodeToHex(BigInteger.valueOf(1024)));
        assertEquals("820400", RlpEncoder.encodeToHex(1024));
        assertEquals("820400", RlpEncoder.encodeToHex(1024L));
        assertEquals("0f", RlpEncoder.encodeToHex(15));
        assertEquals("80", RlpEncoder.encodeToHex(0));
    }

    @Test
    void it_should_drop_the_sign_byte_from_numbers() {
        assertArrayEquals(new byte[] {(byte) 0xff}, RlpEncoder.toBeArray(BigInteger.valueOf(255)));
        assertEquals("81ff", RlpEncoder.encodeToHex(BigInteger.valueOf(255)));
    }

    @Test
    void it_should_prefix_a_single_byte_above_0x7f() {
        assertEquals("8180", RlpEncoder.encodeToHex(new byte[] {(byte) 0x80}));
    }

    @Test
    void it_should_encode_unsupported_values_as_empty_bytes() {
        assertEquals("80", RlpEncoder.encodeToHex(null));
    }
}
