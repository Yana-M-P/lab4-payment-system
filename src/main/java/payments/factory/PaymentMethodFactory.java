package payments.factory;

import payments.method.BankTransferPayment;
import payments.method.CreditCardPayment;
import payments.method.PayPalPayment;
import payments.method.PaymentMethod;
import payments.model.PaymentType;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class PaymentMethodFactory {

    private final Map<PaymentType, Supplier<PaymentMethod>> registry = new EnumMap<>(PaymentType.class);

    /** Фабрика зі стандартними способами оплати. */
    public PaymentMethodFactory() {
        register(PaymentType.CREDIT_CARD, CreditCardPayment::new);
        register(PaymentType.PAYPAL, PayPalPayment::new);
        register(PaymentType.BANK_TRANSFER, BankTransferPayment::new);
    }

    private PaymentMethodFactory(boolean empty) {
    }

    public static PaymentMethodFactory empty() {
        return new PaymentMethodFactory(true);
    }

    public void register(PaymentType type, Supplier<PaymentMethod> creator) {
        if (type == null || creator == null) {
            throw new IllegalArgumentException("type and creator must not be null");
        }
        registry.put(type, creator);
    }

    public PaymentMethod create(PaymentType type) {
        if (type == null) {
            throw new IllegalArgumentException("Payment type must not be null");
        }
        Supplier<PaymentMethod> creator = registry.get(type);
        if (creator == null) {
            throw new IllegalArgumentException("Unsupported payment type: " + type);
        }
        return creator.get();
    }
}
