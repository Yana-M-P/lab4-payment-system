package payments.method;

import payments.model.PaymentRequest;
import payments.model.PaymentResult;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public abstract class AbstractPaymentMethod implements PaymentMethod {

    @Override
    public final boolean validate(PaymentRequest request) {
        return request != null
                && request.amount().signum() > 0
                && validateDetails(request);
    }

    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        return amount.multiply(feeRate()).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public final PaymentResult pay(PaymentRequest request) {
        if (!validate(request)) {
            return PaymentResult.failure(getName() + ": invalid payment data");
        }
        BigDecimal amount = request.amount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = calculateFee(amount);
        BigDecimal total = amount.add(fee);
        String transactionId = UUID.randomUUID().toString();
        return PaymentResult.success(transactionId, fee, total,
                getName() + ": paid " + total + " " + request.currency());
    }

    protected abstract BigDecimal feeRate();

    protected abstract boolean validateDetails(PaymentRequest request);
}
