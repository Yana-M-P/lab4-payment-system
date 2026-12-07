package payments.method;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import payments.model.PaymentRequest;
import payments.model.PaymentResult;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PayPalPaymentTest {

    private final PayPalPayment method = new PayPalPayment();

    private PaymentRequest request(String email) {
        return new PaymentRequest(new BigDecimal("200.00"), "USD",
                Map.of(PaymentRequest.PAYPAL_EMAIL, email));
    }

    @ParameterizedTest
    @ValueSource(strings = {"user@example.com", "first.last+tag@mail.co.uk"})
    void validEmailPasses(String email) {
        assertTrue(method.validate(request(email)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"userexample.com", "user@", "@example.com", "user@example", ""})
    void invalidEmailFails(String email) {
        assertFalse(method.validate(request(email)));
    }

    @Test
    void missingEmailFails() {
        PaymentRequest r = new PaymentRequest(new BigDecimal("10"), "USD", Map.of());
        assertFalse(method.validate(r));
    }

    @Test
    void feeIsThreePercent() {
        assertEquals(new BigDecimal("6.00"), method.calculateFee(new BigDecimal("200.00")));
    }

    @Test
    void successfulPayment() {
        PaymentResult result = method.pay(request("user@example.com"));
        assertTrue(result.success());
        assertEquals(new BigDecimal("206.00"), result.total());
    }
}
