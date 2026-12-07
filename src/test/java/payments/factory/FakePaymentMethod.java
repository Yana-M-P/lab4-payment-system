package payments.factory;

import payments.method.PaymentMethod;
import payments.model.PaymentRequest;
import payments.model.PaymentResult;

import java.math.BigDecimal;

public class FakePaymentMethod implements PaymentMethod {

    @Override
    public String getName() {
        return "Fake";
    }

    @Override
    public boolean validate(PaymentRequest request) {
        return true;
    }

    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        return BigDecimal.ZERO;
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        return PaymentResult.success("fake-id", BigDecimal.ZERO, request.amount(), "Fake paid");
    }
}
