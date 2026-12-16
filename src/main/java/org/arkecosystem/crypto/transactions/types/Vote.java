package org.arkecosystem.crypto.transactions.types;

import java.util.List;
import java.util.Map;
import org.arkecosystem.crypto.utils.TransactionEncoder;

public class Vote extends AbstractTransaction {
    public Vote() {
        super();
    }

    public Vote(Map<String, Object> data) {
        super(data);

        List<Object> payload = decodePayload(data);

        if (payload != null && !payload.isEmpty()) {
            Object arg = payload.get(0);
            this.vote = arg.toString();
        }
    }

    @Override
    public String getPayload() {
        if (this.vote == null || this.vote.isEmpty()) {
            return "";
        }

        return TransactionEncoder.vote(this.vote);
    }
}
