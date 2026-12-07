package payments.method;

import payments.model.PaymentRequest;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class PayPalPayment extends AbstractPaymentMethod {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.03");
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @Override
    public String getName() {
        return "PayPal";
    }

    @Override
    protected BigDecimal feeRate() {
        return FEE_RATE;
    }

    @Override
    protected boolean validateDetails(PaymentRequest request) {
        String email = request.detail(PaymentRequest.PAYPAL_EMAIL);
        return email != null && EMAIL.matcher(email).matches();
    }
}
