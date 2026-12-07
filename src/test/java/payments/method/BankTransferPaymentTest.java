package payments.method;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import payments.model.PaymentRequest;
import payments.model.PaymentResult;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BankTransferPaymentTest {

    private final BankTransferPayment method = new BankTransferPayment();

    private PaymentRequest request(String iban) {
        return new PaymentRequest(new BigDecimal("500.00"), "EUR",
                Map.of(PaymentRequest.IBAN, iban));
    }

    @ParameterizedTest
    @ValueSource(strings = {"DE89370400440532013000", "DE89 3704 0044 0532 0130 00", "de89370400440532013000"})
    void validIbanPasses(String iban) {
        assertTrue(method.validate(request(iban)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"DE89370400440532013001", "1234", "DE00", "", "DE8937040044053201300!"})
    void invalidIbanFails(String iban) {
        assertFalse(method.validate(request(iban)));
    }

    @Test
    void missingIbanFails() {
        PaymentRequest r = new PaymentRequest(new BigDecimal("10"), "EUR", Map.of());
        assertFalse(method.validate(r));
    }

    @Test
    void feeIsFixedRegardlessOfAmount() {
        assertEquals(new BigDecimal("1.00"), method.calculateFee(new BigDecimal("10.00")));
        assertEquals(new BigDecimal("1.00"), method.calculateFee(new BigDecimal("10000.00")));
    }

    @Test
    void successfulPayment() {
        PaymentResult result = method.pay(request("DE89370400440532013000"));
        assertTrue(result.success());
        assertEquals(new BigDecimal("501.00"), result.total());
    }
}
