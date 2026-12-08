package org.arkecosystem.crypto.transactions.types;

import java.util.Map;
import org.arkecosystem.crypto.utils.TransactionEncoder;

public class Unvote extends AbstractTransaction {

    public Unvote() {
        super();
    }

    public Unvote(Map<String, Object> data) {
        super(data);
    }

    @Override
    public String getPayload() {
        return TransactionEncoder.unvote();
    }
}
