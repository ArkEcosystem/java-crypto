package org.arkecosystem.crypto.utils;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.arkecosystem.crypto.encoding.Hex;
import org.junit.jupiter.api.Test;

class RlpDecoderTest {

    @Test
    void it_should_decode_a_short_list() {
        List<byte[]> decoded = RlpDecoder.decode(Hex.decode("c88363617483646f67"));

        assertEquals(2, decoded.size());
        assertArrayEquals("cat".getBytes(), decoded.get(0));
        assertArrayEquals("dog".getBytes(), decoded.get(1));
    }
}
