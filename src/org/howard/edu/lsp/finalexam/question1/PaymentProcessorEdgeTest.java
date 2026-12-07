package org.howard.edu.lsp.finalexam.question1;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Additional checks of strategy extension and failure-state preservation. */
public class PaymentProcessorEdgeTest {
    /** Creates the test fixture. */
    public PaymentProcessorEdgeTest() { }

    /** New behavior is registered and selected without changing the processor. */
    @Test
    void newStrategyReceivesActualAmountAndCanBeSwitched() {
        PaymentProcessor processor = new PaymentProcessor();
        double[] received = {0};
        processor.registerPaymentType("CUSTOM", amount -> {
            received[0] = amount;
            return "Custom payment: $" + amount;
        });
        assertThrows(IllegalStateException.class, () -> processor.processPayment(1));
        processor.setPaymentType("custom");
        assertEquals("Custom payment: $17.25", processor.processPayment(17.25));
        assertEquals(17.25, received[0]);
        processor.setPaymentType("BANK");
        assertEquals("Bank Transfer payment: $-2.0", processor.processPayment(-2));
    }

    /** Invalid selection preserves the previous valid selection. */
    @Test
    void failedSelectionDoesNotReplaceStrategy() {
        PaymentProcessor processor = new PaymentProcessor();
        processor.setPaymentType("pAyPaL");
        for (String invalid : new String[] {null, "", "CASH", " CREDIT "}) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> processor.setPaymentType(invalid));
            assertEquals("Unsupported payment type", error.getMessage());
            assertEquals("PayPal payment: $1.5", processor.processPayment(1.5));
        }
    }

    /** Extension names and implementations are validated without replacing built-ins. */
    @Test
    void invalidRegistrationDoesNotReplaceExistingBehavior() {
        PaymentProcessor processor = new PaymentProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.registerPaymentType(null, amount -> "bad"));
        assertThrows(IllegalArgumentException.class, () -> processor.registerPaymentType(" ", amount -> "bad"));
        assertThrows(IllegalArgumentException.class, () -> processor.registerPaymentType("NEW", null));
        assertThrows(IllegalArgumentException.class, () -> processor.registerPaymentType("credit", amount -> "bad"));
        processor.setPaymentType("CrEdIt");
        assertEquals("Credit Card payment: $12.0", processor.processPayment(12));
    }

    /** Every built-in retains the original amount conversion without validation. */
    @Test
    void allStrategiesPreserveSpecialAndNegativeAmounts() {
        PaymentProcessor processor = new PaymentProcessor();
        String[] names = {"CREDIT", "PAYPAL", "bAnK"};
        String[] prefixes = {"Credit Card", "PayPal", "Bank Transfer"};
        for (int i = 0; i < names.length; i++) {
            processor.setPaymentType(names[i]);
            assertEquals(prefixes[i] + " payment: $0.0", processor.processPayment(0.0));
            assertEquals(prefixes[i] + " payment: $-0.0", processor.processPayment(-0.0));
            assertEquals(prefixes[i] + " payment: $-10.0", processor.processPayment(-10.0));
            assertEquals(prefixes[i] + " payment: $NaN", processor.processPayment(Double.NaN));
            assertEquals(prefixes[i] + " payment: $Infinity", processor.processPayment(Double.POSITIVE_INFINITY));
        }
    }
}
