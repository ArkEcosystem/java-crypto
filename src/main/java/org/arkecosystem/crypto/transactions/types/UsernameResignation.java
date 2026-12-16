package org.arkecosystem.crypto.transactions.types;

import java.util.Map;
import org.arkecosystem.crypto.utils.TransactionEncoder;

public class UsernameResignation extends AbstractTransaction {

    public UsernameResignation() {
        super();
    }

    public UsernameResignation(Map<String, Object> data) {
        super(data);
    }

    @Override
    public String getPayload() {
        return TransactionEncoder.usernameResignation();
    }
}
