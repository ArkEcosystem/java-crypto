package org.arkecosystem.crypto.utils;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.arkecosystem.crypto.AbstractTest;
import org.arkecosystem.crypto.encoding.Hex;
import org.arkecosystem.crypto.transactions.builder.TransferBuilder;
import org.junit.jupiter.api.Test;

class TransactionUtilsTest extends AbstractTest {

    @Test
    void it_should_get_the_id_from_the_signed_hash() {
        Map<String, Object> transaction =
                new TransferBuilder()
                        .recipientAddress("0x512F366D524157BcF734546eB29a6d687B762255")
                        .sign(this.passphrase)
                        .transaction
                        .toHashMap();

        assertEquals(
                Hex.encode(TransactionUtils.toHash(transaction, false)),
                TransactionUtils.getId(transaction));
    }

    @Test
    void it_should_left_pad_odd_length_hex_values() {
        Map<String, Object> transaction = unsignedTransaction();
        transaction.put("recipientAddress", "0xabc");
        transaction.put("data", "def");

        List<byte[]> fields = RlpDecoder.decode(TransactionUtils.toBuffer(transaction, true));

        assertArrayEquals(Hex.decode("0abc"), fields.get(3));
        assertArrayEquals(Hex.decode("0def"), fields.get(5));
    }

    @Test
    void it_should_encode_a_zero_signature_component_as_empty_bytes() {
        Map<String, Object> transaction = unsignedTransaction();
        transaction.put("signature", "00".repeat(32) + "01".repeat(32) + "00");

        List<byte[]> fields = RlpDecoder.decode(TransactionUtils.toBuffer(transaction, false));

        assertArrayEquals(new byte[0], fields.get(7));
        assertArrayEquals(Hex.decode("01".repeat(32)), fields.get(8));
    }

    private static Map<String, Object> unsignedTransaction() {
        Map<String, Object> transaction = new HashMap<>();
        transaction.put("nonce", 1);
        transaction.put("gasPrice", 5_000_000_000L);
        transaction.put("gasLimit", 21_000);
        transaction.put("value", "0");
        return transaction;
    }
}
