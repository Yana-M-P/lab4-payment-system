package payments.service;

import payments.factory.PaymentMethodFactory;
import payments.method.PaymentMethod;
import payments.model.PaymentRequest;
import payments.model.PaymentResult;
import payments.model.PaymentType;

public class PaymentProcessor {

    private final PaymentMethodFactory factory;

    public PaymentProcessor(PaymentMethodFactory factory) {
        this.factory = factory;
    }

    public PaymentResult process(PaymentType type, PaymentRequest request) {
        PaymentMethod method = factory.create(type);
        return method.pay(request);
    }
}
