package payments.model;

import java.math.BigDecimal;

public record PaymentResult(boolean success,
                            String transactionId,
                            BigDecimal fee,
                            BigDecimal total,
                            String message) {

    public static PaymentResult success(String transactionId, BigDecimal fee,
                                        BigDecimal total, String message) {
        return new PaymentResult(true, transactionId, fee, total, message);
    }

    public static PaymentResult failure(String message) {
        return new PaymentResult(false, null, BigDecimal.ZERO, BigDecimal.ZERO, message);
    }
}
