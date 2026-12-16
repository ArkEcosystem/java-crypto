package org.arkecosystem.crypto.transactions.types;

import java.util.Map;
import org.arkecosystem.crypto.utils.TransactionEncoder;

public class ValidatorResignation extends AbstractTransaction {
    public ValidatorResignation() {
        super();
    }

    public ValidatorResignation(Map<String, Object> data) {
        super(data);
    }

    @Override
    public String getPayload() {
        return TransactionEncoder.validatorResignation();
    }
}
