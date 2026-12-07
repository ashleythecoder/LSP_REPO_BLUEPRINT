package org.howard.edu.lsp.finalexam.question1;

/** Defines an interchangeable payment-processing behavior. */
public interface PaymentStrategy {
    /**
     * Processes an amount using this payment behavior.
     * @param amount amount, including zero or negative values
     * @return the payment message
     */
    String processPayment(double amount);
}
