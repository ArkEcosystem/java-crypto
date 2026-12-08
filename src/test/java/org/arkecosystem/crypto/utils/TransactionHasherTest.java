package org.arkecosystem.crypto.utils;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.util.Map;
import org.arkecosystem.crypto.AbstractTest;
import org.arkecosystem.crypto.transactions.builder.TransferBuilder;
import org.junit.jupiter.api.Test;

class TransactionHasherTest extends AbstractTest {

    @Test
    void it_should_hash_like_transaction_utils() {
        Map<String, Object> transaction =
                new TransferBuilder()
                        .recipientAddress("0x512F366D524157BcF734546eB29a6d687B762255")
                        .sign(this.passphrase)
                        .transaction
                        .toHashMap();

        assertArrayEquals(
                TransactionUtils.toHash(transaction, false),
                TransactionHasher.toHash(transaction, false));
        assertArrayEquals(
                TransactionUtils.toHash(transaction, true),
                TransactionHasher.toHash(transaction, true));
    }
}
