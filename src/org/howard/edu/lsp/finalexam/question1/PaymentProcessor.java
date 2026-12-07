package org.howard.edu.lsp.finalexam.question1;

import java.util.Map;
import java.util.TreeMap;

/** Selects and delegates to interchangeable payment strategies at runtime. */
public class PaymentProcessor {
    /** Available names use case-insensitive lookup. */
    private final Map<String, PaymentStrategy> strategies = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    /** Currently selected behavior; null until the first valid selection. */
    private PaymentStrategy selected;

    /** Creates a processor supporting the three original payment methods. */
    public PaymentProcessor() {
        strategies.put("CREDIT", new CreditCardPayment());
        strategies.put("PAYPAL", new PayPalPayment());
        strategies.put("BANK", new BankTransferPayment());
    }

    /**
     * Selects a registered payment name, ignoring case.
     * A failed selection leaves the previous strategy unchanged.
     * @param paymentType registered name such as CREDIT, PAYPAL, or BANK
     * @throws IllegalArgumentException if the name is null or unsupported
     */
    public void setPaymentType(String paymentType) {
        PaymentStrategy next = paymentType == null ? null : strategies.get(paymentType);
        if (next == null) {
            throw new IllegalArgumentException("Unsupported payment type");
        }
        selected = next;
    }

    /**
     * Delegates to the selected strategy without testing the payment type.
     * @param amount amount to process; zero and negative amounts are allowed
     * @return the selected strategy's payment message
     * @throws IllegalStateException if no payment type has been selected
     */
    public String processPayment(double amount) {
        if (selected == null) {
            throw new IllegalStateException("No payment type selected");
        }
        return selected.processPayment(amount);
    }

    /**
     * Adds a named strategy without changing existing payment implementations.
     * Existing names cannot be replaced; registration alone does not select a type.
     * @param paymentType nonblank name for the new behavior
     * @param strategy implementation of the new behavior
     * @throws IllegalArgumentException if a value is invalid or the name already exists
     */
    public void registerPaymentType(String paymentType, PaymentStrategy strategy) {
        if (paymentType == null || paymentType.trim().isEmpty() || strategy == null) {
            throw new IllegalArgumentException("Payment name and strategy are required");
        }
        if (strategies.containsKey(paymentType)) {
            throw new IllegalArgumentException("Payment type already registered");
        }
        strategies.put(paymentType, strategy);
    }
}
