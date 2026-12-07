package org.howard.edu.lsp.finalexam.question1;

/** Implements the Bank Transfer payment behavior. */
public final class BankTransferPayment implements PaymentStrategy {
    /** Creates a stateless Bank Transfer payment strategy. */
    public BankTransferPayment() { }

    /**
     * Preserves the original message and Java double-to-string formatting.
     * @param amount amount to process without additional validation
     * @return the Bank Transfer payment message
     */
    @Override
    public String processPayment(double amount) {
        return "Bank Transfer payment: $" + amount;
    }
}
