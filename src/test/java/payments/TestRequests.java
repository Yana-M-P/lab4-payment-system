package payments;

import payments.model.PaymentRequest;

import java.math.BigDecimal;
import java.util.Map;

public final class TestRequests {

    private TestRequests() {
    }

    public static PaymentRequest card(String amount) {
        return new PaymentRequest(new BigDecimal(amount), "EUR", Map.of(
                PaymentRequest.CARD_NUMBER, "4111111111111111",
                PaymentRequest.CARD_EXPIRY, "12/35",
                PaymentRequest.CARD_CVV, "123"));
    }

    public static PaymentRequest paypal(String amount) {
        return new PaymentRequest(new BigDecimal(amount), "USD",
                Map.of(PaymentRequest.PAYPAL_EMAIL, "user@example.com"));
    }

    public static PaymentRequest bank(String amount) {
        return new PaymentRequest(new BigDecimal(amount), "EUR",
                Map.of(PaymentRequest.IBAN, "DE89370400440532013000"));
    }
}
