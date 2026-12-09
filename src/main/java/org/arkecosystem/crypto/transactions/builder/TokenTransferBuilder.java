package org.arkecosystem.crypto.transactions.builder;

import java.math.BigInteger;
import org.arkecosystem.crypto.transactions.types.AbstractTransaction;
import org.arkecosystem.crypto.transactions.types.EvmCall;
import org.arkecosystem.crypto.utils.TransactionEncoder;

public class TokenTransferBuilder extends AbstractTransactionBuilder<TokenTransferBuilder> {
    public TokenTransferBuilder contractAddress(String address) {
        this.transaction.recipientAddress = address;
        return this.instance();
    }

    public TokenTransferBuilder recipient(String address, BigInteger amount) {
        this.transaction.data =
                TransactionEncoder.tokenTransfer(address, amount).replaceFirst("^0x", "");

        return this.instance();
    }

    @Override
    protected AbstractTransaction getTransactionInstance() {
        return new EvmCall();
    }

    @Override
    protected TokenTransferBuilder instance() {
        return this;
    }
}
