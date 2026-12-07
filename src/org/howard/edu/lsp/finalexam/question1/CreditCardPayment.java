package org.howard.edu.lsp.finalexam.question1;

/** Implements the Credit Card payment behavior. */
public final class CreditCardPayment implements PaymentStrategy {
    /** Creates a stateless Credit Card payment strategy. */
    public CreditCardPayment() { }

    /**
     * Preserves the original message and Java double-to-string formatting.
     * @param amount amount to process without additional validation
     * @return the Credit Card payment message
     */
    @Override
    public String processPayment(double amount) {
        return "Credit Card payment: $" + amount;
    }
}
