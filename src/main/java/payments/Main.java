package payments;

import payments.factory.PaymentMethodFactory;
import payments.model.PaymentRequest;
import payments.model.PaymentResult;
import payments.model.PaymentType;
import payments.service.PaymentProcessor;

import java.math.BigDecimal;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        PaymentProcessor processor = new PaymentProcessor(new PaymentMethodFactory());

        show("Card (valid)", processor.process(PaymentType.CREDIT_CARD, new PaymentRequest(
                new BigDecimal("100.00"), "EUR", Map.of(
                PaymentRequest.CARD_NUMBER, "4111 1111 1111 1111",
                PaymentRequest.CARD_EXPIRY, "12/30",
                PaymentRequest.CARD_CVV, "123"))));

        show("Card (bad number)", processor.process(PaymentType.CREDIT_CARD, new PaymentRequest(
                new BigDecimal("100.00"), "EUR", Map.of(
                PaymentRequest.CARD_NUMBER, "4111 1111 1111 1112",
                PaymentRequest.CARD_EXPIRY, "12/30",
                PaymentRequest.CARD_CVV, "123"))));

        show("PayPal", processor.process(PaymentType.PAYPAL, new PaymentRequest(
                new BigDecimal("200.00"), "USD",
                Map.of(PaymentRequest.PAYPAL_EMAIL, "student@example.com"))));

        show("Bank transfer", processor.process(PaymentType.BANK_TRANSFER, new PaymentRequest(
                new BigDecimal("500.00"), "EUR",
                Map.of(PaymentRequest.IBAN, "DE89 3704 0044 0532 0130 00"))));
    }

    private static void show(String label, PaymentResult result) {
        System.out.printf("%-18s -> success=%b, fee=%s, total=%s, msg=%s%n",
                label, result.success(), result.fee(), result.total(), result.message());
    }
}
