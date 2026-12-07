package payments.method;

import payments.model.PaymentRequest;

import java.math.BigDecimal;

public class BankTransferPayment extends AbstractPaymentMethod {

    private static final BigDecimal FIXED_FEE = new BigDecimal("1.00");

    @Override
    public String getName() {
        return "Bank transfer";
    }

    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        return FIXED_FEE;
    }

    @Override
    protected BigDecimal feeRate() {
        return BigDecimal.ZERO;
    }

    @Override
    protected boolean validateDetails(PaymentRequest request) {
        String iban = request.detail(PaymentRequest.IBAN);
        if (iban == null) {
            return false;
        }
        String normalized = iban.replace(" ", "").toUpperCase();
        return normalized.matches("^[A-Z]{2}\\d{2}[A-Z0-9]{11,30}$") && hasValidChecksum(normalized);
    }

    private boolean hasValidChecksum(String iban) {
        String rearranged = iban.substring(4) + iban.substring(0, 4);
        int remainder = 0;
        for (char c : rearranged.toCharArray()) {
            if (Character.isDigit(c)) {
                remainder = (remainder * 10 + (c - '0')) % 97;
            } else {
                remainder = (remainder * 100 + (c - 'A' + 10)) % 97;
            }
        }
        return remainder == 1;
    }
}
