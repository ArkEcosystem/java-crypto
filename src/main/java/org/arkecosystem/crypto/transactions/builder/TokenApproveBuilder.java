package org.arkecosystem.crypto.transactions.builder;

import java.math.BigInteger;
import java.util.Arrays;
import org.arkecosystem.crypto.enums.AbiFunction;
import org.arkecosystem.crypto.enums.ContractAbiType;
import org.arkecosystem.crypto.transactions.types.AbstractTransaction;
import org.arkecosystem.crypto.transactions.types.EvmCall;
import org.arkecosystem.crypto.utils.TransactionEncoder;

public class TokenApproveBuilder extends AbstractTransactionBuilder<TokenApproveBuilder> {
    public TokenApproveBuilder contractAddress(String address) {
        this.transaction.recipientAddress = address;
        return this.instance();
    }

    public TokenApproveBuilder spender(String address, BigInteger amount) {
        String payload =
                TransactionEncoder.encode(
                        ContractAbiType.TOKEN, AbiFunction.APPROVE, Arrays.asList(address, amount));

        this.transaction.data = payload.replaceFirst("^0x", "");

        return this.instance();
    }

    @Override
    protected AbstractTransaction getTransactionInstance() {
        return new EvmCall();
    }

    @Override
    protected TokenApproveBuilder instance() {
        return this;
    }
}
