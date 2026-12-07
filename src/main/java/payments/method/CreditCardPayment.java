package payments.method;

import payments.model.PaymentRequest;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CreditCardPayment extends AbstractPaymentMethod {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.02");
    private static final Pattern EXPIRY = Pattern.compile("^(0[1-9]|1[0-2])/(\\d{2})$");
    private static final Pattern CVV = Pattern.compile("^\\d{3,4}$");

    private final Clock clock;

    public CreditCardPayment() {
        this(Clock.systemDefaultZone());
    }

    public CreditCardPayment(Clock clock) {
        this.clock = clock;
    }

    @Override
    public String getName() {
        return "Credit card";
    }

    @Override
    protected BigDecimal feeRate() {
        return FEE_RATE;
    }

    @Override
    protected boolean validateDetails(PaymentRequest request) {
        return isValidNumber(request.detail(PaymentRequest.CARD_NUMBER))
                && isValidExpiry(request.detail(PaymentRequest.CARD_EXPIRY))
                && isValidCvv(request.detail(PaymentRequest.CARD_CVV));
    }

    private boolean isValidNumber(String number) {
        if (number == null) {
            return false;
        }
        String digits = number.replace(" ", "");
        return digits.matches("\\d{13,19}") && passesLuhn(digits);
    }

    private boolean passesLuhn(String digits) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubleIt) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }

    private boolean isValidExpiry(String expiry) {
        if (expiry == null) {
            return false;
        }
        Matcher m = EXPIRY.matcher(expiry);
        if (!m.matches()) {
            return false;
        }
        YearMonth cardDate = YearMonth.of(2000 + Integer.parseInt(m.group(2)),
                Integer.parseInt(m.group(1)));
        return !cardDate.isBefore(YearMonth.now(clock));
    }

    private boolean isValidCvv(String cvv) {
        return cvv != null && CVV.matcher(cvv).matches();
    }
}
