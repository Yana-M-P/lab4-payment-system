package payments.method;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import payments.model.PaymentRequest;
import payments.model.PaymentResult;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CreditCardPaymentTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-06T00:00:00Z"), ZoneOffset.UTC);
    private final CreditCardPayment method = new CreditCardPayment(clock);

    private PaymentRequest request(String number, String expiry, String cvv) {
        return new PaymentRequest(new BigDecimal("100.00"), "EUR", Map.of(
                PaymentRequest.CARD_NUMBER, number,
                PaymentRequest.CARD_EXPIRY, expiry,
                PaymentRequest.CARD_CVV, cvv));
    }

    @Test
    void validCardPasses() {
        assertTrue(method.validate(request("4111111111111111", "12/30", "123")));
    }

    @Test
    void numberWithSpacesPasses() {
        assertTrue(method.validate(request("4111 1111 1111 1111", "12/30", "123")));
    }

    @Test
    void failsLuhn() {
        assertFalse(method.validate(request("4111111111111112", "12/30", "123")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abcd", "123", "4111-1111-1111-1111", ""})
    void malformedNumberFails(String number) {
        assertFalse(method.validate(request(number, "12/30", "123")));
    }

    @Test
    void expiredCardFails() {
        assertFalse(method.validate(request("4111111111111111", "11/26", "123")));
    }

    @Test
    void cardExpiringThisMonthPasses() {
        assertTrue(method.validate(request("4111111111111111", "12/26", "123")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"13/30", "1/30", "12-30", "12/2030", ""})
    void malformedExpiryFails(String expiry) {
        assertFalse(method.validate(request("4111111111111111", expiry, "123")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12", "12345", "abc", ""})
    void invalidCvvFails(String cvv) {
        assertFalse(method.validate(request("4111111111111111", "12/30", cvv)));
    }

    @Test
    void missingDetailsFail() {
        PaymentRequest r = new PaymentRequest(new BigDecimal("10"), "EUR", Map.of());
        assertFalse(method.validate(r));
    }

    @Test
    void feeIsTwoPercent() {
        assertEquals(new BigDecimal("2.00"), method.calculateFee(new BigDecimal("100.00")));
    }

    @Test
    void successfulPaymentIncludesFee() {
        PaymentResult result = method.pay(request("4111111111111111", "12/30", "123"));
        assertTrue(result.success());
        assertEquals(new BigDecimal("2.00"), result.fee());
        assertEquals(new BigDecimal("102.00"), result.total());
        assertNotNull(result.transactionId());
    }
}
