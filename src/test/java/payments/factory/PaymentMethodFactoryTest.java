package payments.factory;

import org.junit.jupiter.api.Test;
import payments.method.BankTransferPayment;
import payments.method.CreditCardPayment;
import payments.method.PayPalPayment;
import payments.method.PaymentMethod;
import payments.model.PaymentType;

import static org.junit.jupiter.api.Assertions.*;

class PaymentMethodFactoryTest {

    private final PaymentMethodFactory factory = new PaymentMethodFactory();

    @Test
    void createsCreditCard() {
        assertInstanceOf(CreditCardPayment.class, factory.create(PaymentType.CREDIT_CARD));
    }

    @Test
    void createsPayPal() {
        assertInstanceOf(PayPalPayment.class, factory.create(PaymentType.PAYPAL));
    }

    @Test
    void createsBankTransfer() {
        assertInstanceOf(BankTransferPayment.class, factory.create(PaymentType.BANK_TRANSFER));
    }

    @Test
    void returnsNewInstanceEachTime() {
        assertNotSame(factory.create(PaymentType.PAYPAL), factory.create(PaymentType.PAYPAL));
    }

    @Test
    void nullTypeThrows() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(null));
    }

    @Test
    void unregisteredTypeThrows() {
        PaymentMethodFactory empty = PaymentMethodFactory.empty();
        assertThrows(IllegalArgumentException.class, () -> empty.create(PaymentType.PAYPAL));
    }

    @Test
    void registerRejectsNulls() {
        assertThrows(IllegalArgumentException.class, () -> factory.register(null, FakePaymentMethod::new));
        assertThrows(IllegalArgumentException.class, () -> factory.register(PaymentType.PAYPAL, null));
    }

    @Test
    void registeredCustomMethodIsCreated() {
        factory.register(PaymentType.PAYPAL, FakePaymentMethod::new);
        PaymentMethod method = factory.create(PaymentType.PAYPAL);
        assertInstanceOf(FakePaymentMethod.class, method);
    }
}
