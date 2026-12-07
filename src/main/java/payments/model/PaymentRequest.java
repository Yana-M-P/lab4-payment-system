package payments.model;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

public record PaymentRequest(BigDecimal amount, String currency, Map<String, String> details) {

    public static final String CARD_NUMBER = "cardNumber";
    public static final String CARD_EXPIRY = "cardExpiry"; // формат MM/yy
    public static final String CARD_CVV = "cardCvv";
    public static final String PAYPAL_EMAIL = "paypalEmail";
    public static final String IBAN = "iban";

    public PaymentRequest {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        details = details == null ? Map.of() : Map.copyOf(details);
    }

    public String detail(String key) {
        return details.get(key);
    }
}
