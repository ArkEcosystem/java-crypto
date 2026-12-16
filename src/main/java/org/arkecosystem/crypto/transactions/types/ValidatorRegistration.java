package org.arkecosystem.crypto.transactions.types;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.arkecosystem.crypto.enums.AbiFunction;
import org.arkecosystem.crypto.enums.ContractAbiType;
import org.arkecosystem.crypto.utils.TransactionEncoder;

public class ValidatorRegistration extends AbstractTransaction {
    public ValidatorRegistration() {
        super();
    }

    public ValidatorRegistration(Map<String, Object> data) {
        super(data);

        List<Object> payload = decodePayload(data);
        if (payload != null && payload.size() >= 2) {
            this.validatorPublicKey = payload.get(0).toString().replaceFirst("^0x", "");
            this.validatorProof = payload.get(1).toString().replaceFirst("^0x", "");
        }
    }

    @Override
    public String getPayload() {
        if (this.validatorPublicKey == null
                || this.validatorPublicKey.isEmpty()
                || this.validatorProof == null
                || this.validatorProof.isEmpty()) {
            return "";
        }

        return TransactionEncoder.encode(
                ContractAbiType.CONSENSUS,
                AbiFunction.VALIDATOR_REGISTRATION,
                Arrays.asList("0x" + this.validatorPublicKey, "0x" + this.validatorProof));
    }
}
