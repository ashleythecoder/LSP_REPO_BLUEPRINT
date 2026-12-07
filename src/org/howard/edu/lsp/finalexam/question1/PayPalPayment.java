package org.howard.edu.lsp.finalexam.question1;

/** Implements the PayPal payment behavior. */
public final class PayPalPayment implements PaymentStrategy {
    /** Creates a stateless PayPal payment strategy. */
    public PayPalPayment() { }

    /**
     * Preserves the original message and Java double-to-string formatting.
     * @param amount amount to process without additional validation
     * @return the PayPal payment message
     */
    @Override
    public String processPayment(double amount) {
        return "PayPal payment: $" + amount;
    }
}
