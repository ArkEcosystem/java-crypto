package org.arkecosystem.crypto.transactions.types;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.arkecosystem.crypto.enums.ContractAbiType;
import org.arkecosystem.crypto.utils.TransactionEncoder;

public class Multipayment extends AbstractTransaction {

    public Multipayment() {
        super();
        this.multipaymentRecipients = new ArrayList<>();
        this.multipaymentAmounts = new ArrayList<>();
    }

    public Multipayment(Map<String, Object> data) {
        super(data);
        this.multipaymentRecipients = new ArrayList<>();
        this.multipaymentAmounts = new ArrayList<>();

        // The Multipayment ABI only has pay(address[],uint256[]), so a decoded payload always
        // holds the recipients and amounts
        List<Object> payload = decodePayload(data, ContractAbiType.MULTIPAYMENT);
        if (payload != null) {
            List<String> recipients = (List<String>) payload.get(0);
            List<String> amounts = (List<String>) payload.get(1);
            this.multipaymentRecipients.addAll(recipients);
            for (String amount : amounts) {
                this.multipaymentAmounts.add(new BigInteger(amount));
            }
        }
    }

    @Override
    public String getPayload() {
        if (this.multipaymentRecipients == null || this.multipaymentRecipients.isEmpty()) {
            return "";
        }

        return TransactionEncoder.multiPayment(
                this.multipaymentRecipients, this.multipaymentAmounts);
    }
}
