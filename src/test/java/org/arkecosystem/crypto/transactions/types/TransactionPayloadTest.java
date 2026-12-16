package org.arkecosystem.crypto.transactions.types;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import org.arkecosystem.crypto.AbstractTest;
import org.arkecosystem.crypto.identities.Address;
import org.arkecosystem.crypto.utils.ProofOfPossession;
import org.arkecosystem.crypto.utils.TransactionEncoder;
import org.junit.jupiter.api.Test;

public class TransactionPayloadTest extends AbstractTest {

    private static final String VALIDATOR_PASSPHRASE =
            "gold favorite math anchor detect march purpose such sausage crucial reform novel"
                    + " connect misery update episode invite salute barely garbage exclude winner"
                    + " visa cruise";

    @Test
    public void it_should_not_read_a_vote_from_a_payload_without_arguments() {
        assertNull(new Vote(data(TransactionEncoder.unvote())).vote);
        assertNull(new Vote(new HashMap<>()).vote);
    }

    @Test
    public void it_should_have_an_empty_vote_payload_without_a_vote() {
        Vote vote = new Vote();
        vote.vote = "";

        assertEquals("", vote.getPayload());
    }

    @Test
    public void it_should_not_read_a_username_from_a_payload_without_arguments() {
        assertNull(
                new UsernameRegistration(data(TransactionEncoder.usernameResignation())).username);
        assertNull(new UsernameRegistration(new HashMap<>()).username);
    }

    @Test
    public void it_should_have_an_empty_username_registration_payload_without_a_username() {
        UsernameRegistration registration = new UsernameRegistration();
        registration.username = "";

        assertEquals("", registration.getPayload());
    }

    @Test
    public void it_should_read_the_validator_keys_from_a_validator_payload() {
        String registrant = Address.fromPassphrase(this.passphrase);
        String publicKey = ProofOfPossession.deriveBlsPublicKey(VALIDATOR_PASSPHRASE);

        ValidatorRegistration registration =
                new ValidatorRegistration(
                        data(
                                TransactionEncoder.validatorRegistration(
                                        VALIDATOR_PASSPHRASE, registrant)));
        ValidatorUpdate update =
                new ValidatorUpdate(
                        data(TransactionEncoder.validatorUpdate(VALIDATOR_PASSPHRASE, registrant)));

        assertEquals(publicKey, registration.validatorPublicKey);
        assertEquals(publicKey, update.validatorPublicKey);
        assertEquals(192, update.validatorProof.length());
    }

    @Test
    public void it_should_not_read_validator_keys_from_other_payloads() {
        String vote = TransactionEncoder.vote(Address.fromPassphrase(this.passphrase));

        assertNull(new ValidatorRegistration(data(vote)).validatorPublicKey);
        assertNull(new ValidatorUpdate(data(vote)).validatorPublicKey);
        assertNull(new ValidatorRegistration(new HashMap<>()).validatorPublicKey);
        assertNull(new ValidatorUpdate(new HashMap<>()).validatorPublicKey);
    }

    @Test
    public void it_should_have_an_empty_validator_payload_without_both_keys() {
        assertEmptyValidatorPayloads(ValidatorRegistration::new);
        assertEmptyValidatorPayloads(ValidatorUpdate::new);
    }

    @Test
    public void it_should_have_no_recipients_without_a_multipayment_payload() {
        Multipayment multipayment = new Multipayment(new HashMap<>());

        assertTrue(multipayment.multipaymentRecipients.isEmpty());
        assertTrue(multipayment.multipaymentAmounts.isEmpty());
    }

    @Test
    public void it_should_have_an_empty_multipayment_payload_without_recipients() {
        Multipayment multipayment = new Multipayment();
        multipayment.multipaymentRecipients = null;

        assertEquals("", multipayment.getPayload());
    }

    private static void assertEmptyValidatorPayloads(Supplier<AbstractTransaction> factory) {
        Function<String[], String> payload =
                keys -> {
                    AbstractTransaction transaction = factory.get();
                    transaction.validatorPublicKey = keys[0];
                    transaction.validatorProof = keys[1];
                    return transaction.getPayload();
                };

        assertEquals("", payload.apply(new String[] {null, "ab"}));
        assertEquals("", payload.apply(new String[] {"", "ab"}));
        assertEquals("", payload.apply(new String[] {"ab", null}));
        assertEquals("", payload.apply(new String[] {"ab", ""}));
    }

    private static Map<String, Object> data(String payload) {
        return Collections.singletonMap("data", payload);
    }
}
