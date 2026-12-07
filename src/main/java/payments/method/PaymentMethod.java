package payments.method;

import payments.model.PaymentRequest;
import payments.model.PaymentResult;

import java.math.BigDecimal;

public interface PaymentMethod {

    String getName();

    boolean validate(PaymentRequest request);

    BigDecimal calculateFee(BigDecimal amount);

    PaymentResult pay(PaymentRequest request);
}
