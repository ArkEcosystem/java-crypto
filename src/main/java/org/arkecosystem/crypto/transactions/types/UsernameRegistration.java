package org.arkecosystem.crypto.transactions.types;

import java.util.List;
import java.util.Map;
import org.arkecosystem.crypto.enums.ContractAbiType;
import org.arkecosystem.crypto.utils.TransactionEncoder;

public class UsernameRegistration extends AbstractTransaction {

    public UsernameRegistration() {
        super();
    }

    public UsernameRegistration(Map<String, Object> data) {
        super(data);

        List<Object> payload = decodePayload(data, ContractAbiType.USERNAMES);
        if (payload != null && !payload.isEmpty()) {
            this.username = payload.get(0).toString();
        }
    }

    @Override
    public String getPayload() {
        if (this.username == null || this.username.isEmpty()) {
            return "";
        }

        return TransactionEncoder.usernameRegistration(this.username);
    }
}
