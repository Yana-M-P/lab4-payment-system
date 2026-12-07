package payments.method;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import payments.TestRequests;
import payments.factory.PaymentMethodFactory;
import payments.model.PaymentRequest;
import payments.model.PaymentResult;
import payments.model.PaymentType;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class PaymentPolymorphismTest {

    private final PaymentMethodFactory factory = new PaymentMethodFactory();

    static Stream<Arguments> validCases() {
        return Stream.of(
                Arguments.of(PaymentType.CREDIT_CARD, TestRequests.card("100.00"), "102.00"),
                Arguments.of(PaymentType.PAYPAL, TestRequests.paypal("100.00"), "103.00"),
                Arguments.of(PaymentType.BANK_TRANSFER, TestRequests.bank("100.00"), "101.00"));
    }

    @ParameterizedTest
    @MethodSource("validCases")
    void everyMethodPaysThroughCommonInterface(PaymentType type, PaymentRequest request, String expectedTotal) {
        PaymentMethod method = factory.create(type);
        PaymentResult result = method.pay(request);
        assertTrue(result.success());
        assertEquals(new BigDecimal(expectedTotal), result.total());
        assertFalse(method.getName().isBlank());
    }

    @ParameterizedTest
    @MethodSource("validCases")
    void zeroAndNegativeAmountsAreRejected(PaymentType type, PaymentRequest valid, String ignored) {
        PaymentMethod method = factory.create(type);
        for (String amount : new String[]{"0", "-5.00"}) {
            PaymentRequest bad = new PaymentRequest(new BigDecimal(amount), valid.currency(), valid.details());
            PaymentResult result = method.pay(bad);
            assertFalse(result.success(), type + " must reject amount " + amount);
        }
    }

    @ParameterizedTest
    @MethodSource("validCases")
    void emptyDetailsAreRejected(PaymentType type, PaymentRequest valid, String ignored) {
        PaymentMethod method = factory.create(type);
        PaymentRequest empty = new PaymentRequest(valid.amount(), valid.currency(), Map.of());
        assertFalse(method.pay(empty).success());
    }

    @ParameterizedTest
    @MethodSource("validCases")
    void nullRequestIsRejected(PaymentType type, PaymentRequest ignored1, String ignored2) {
        assertFalse(factory.create(type).pay(null).success());
    }

    @Test
    void failureResultHasNoTransactionId() {
        PaymentResult result = factory.create(PaymentType.PAYPAL)
                .pay(new PaymentRequest(BigDecimal.ZERO, "USD", Map.of()));
        assertNull(result.transactionId());
        assertEquals(BigDecimal.ZERO, result.total());
    }
}
