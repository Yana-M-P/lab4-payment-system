package payments.service;

import org.junit.jupiter.api.Test;
import payments.TestRequests;
import payments.factory.FakePaymentMethod;
import payments.factory.PaymentMethodFactory;
import payments.method.PaymentMethod;
import payments.model.PaymentRequest;
import payments.model.PaymentResult;
import payments.model.PaymentType;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentProcessorTest {

    @Test
    void delegatesCreationToFactoryAndPaymentToMethod() {
        PaymentMethodFactory factory = mock(PaymentMethodFactory.class);
        PaymentMethod method = mock(PaymentMethod.class);
        PaymentRequest request = TestRequests.paypal("50.00");
        PaymentResult expected = PaymentResult.success("id", new BigDecimal("1.50"),
                new BigDecimal("51.50"), "ok");

        when(factory.create(PaymentType.PAYPAL)).thenReturn(method);
        when(method.pay(request)).thenReturn(expected);

        PaymentResult actual = new PaymentProcessor(factory).process(PaymentType.PAYPAL, request);

        assertSame(expected, actual);
        verify(factory).create(PaymentType.PAYPAL);
        verify(method).pay(request);
        verifyNoMoreInteractions(method);
    }

    @Test
    void processesAllStandardTypesEndToEnd() {
        PaymentProcessor processor = new PaymentProcessor(new PaymentMethodFactory());
        assertTrue(processor.process(PaymentType.CREDIT_CARD, TestRequests.card("10.00")).success());
        assertTrue(processor.process(PaymentType.PAYPAL, TestRequests.paypal("10.00")).success());
        assertTrue(processor.process(PaymentType.BANK_TRANSFER, TestRequests.bank("10.00")).success());
    }

    @Test
    void invalidDataGivesFailedResultInsteadOfException() {
        PaymentProcessor processor = new PaymentProcessor(new PaymentMethodFactory());
        PaymentResult result = processor.process(PaymentType.PAYPAL, TestRequests.card("10.00"));
        assertFalse(result.success());
    }

    @Test
    void newPaymentMethodWorksWithoutChangingProcessor() {
        PaymentMethodFactory factory = new PaymentMethodFactory();
        factory.register(PaymentType.PAYPAL, FakePaymentMethod::new);

        PaymentResult result = new PaymentProcessor(factory)
                .process(PaymentType.PAYPAL, TestRequests.paypal("10.00"));

        assertTrue(result.success());
        assertEquals("fake-id", result.transactionId());
    }

    @Test
    void unknownTypePropagatesFactoryError() {
        PaymentProcessor processor = new PaymentProcessor(PaymentMethodFactory.empty());
        assertThrows(IllegalArgumentException.class,
                () -> processor.process(PaymentType.PAYPAL, TestRequests.paypal("10.00")));
    }
}
