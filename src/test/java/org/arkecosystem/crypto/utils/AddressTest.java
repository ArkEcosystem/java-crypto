package org.arkecosystem.crypto.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;
import org.arkecosystem.crypto.encoding.Hex;
import org.junit.jupiter.api.Test;

class AddressTest {

    private static final String ADDRESS = "0x512F366D524157BcF734546eB29a6d687B762255";

    @Test
    void it_should_validate_checksummed_addresses() {
        assertTrue(Address.validate(ADDRESS));
        assertFalse(Address.validate(ADDRESS.toLowerCase()));
        assertFalse(Address.validate("0x123"));
        assertFalse(Address.validate(null));
    }

    @Test
    void it_should_convert_to_a_lowercase_hex_string_without_prefix() {
        String expected = "512f366d524157bcf734546eb29a6d687b762255";

        assertEquals(expected, Address.toBufferHexString(ADDRESS));
        assertEquals(expected, Address.toBufferHexString(ADDRESS.substring(2)));
    }

    @Test
    void it_should_read_a_checksummed_address_from_a_byte_buffer() {
        ByteBuffer buffer = ByteBuffer.wrap(Hex.decode("512f366d524157bcf734546eb29a6d687b762255"));

        assertEquals(ADDRESS, Address.fromByteBuffer(buffer));
    }
}
