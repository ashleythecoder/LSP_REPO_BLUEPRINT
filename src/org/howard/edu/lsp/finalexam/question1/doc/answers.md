# Question 1 — Design explanation

## Part C.A — Pattern identification

The implementation uses the **Strategy pattern**. `PaymentStrategy` defines the common `processPayment(double)` operation. `CreditCardPayment`, `PayPalPayment`, and `BankTransferPayment` implement independent payment behaviors. `PaymentProcessor` is the context: its `selected` field refers to the current strategy, and `processPayment(double)` delegates to that object.

`setPaymentType(String)` looks up a strategy by its case-insensitive name and changes the selected object. The client can therefore switch behavior on the same processor at runtime. The map supports selection; the interchangeable strategy objects and delegation are what implement the pattern.

## Part C.B — Design justification

Strategy fits because payment methods are alternative behaviors performing the same operation. The original `processPayment(String, double)` mixed selection with payment processing in an `if/else` chain. Now each concrete strategy owns its message, while the processor coordinates selection and delegation. `processPayment(double)` contains only a missing-selection guard and a call to the chosen strategy, with no payment-type conditional logic.

The design separates responsibilities and allows extension without editing existing strategies or `processPayment(double)`. It preserves the exact original messages by using the original string prefix followed by Java's normal conversion of the `double` amount. It adds no amount validation, so zero and negative values retain their original behavior. Unsupported names produce `IllegalArgumentException("Unsupported payment type")`; processing before selection produces `IllegalStateException`. A failed type selection does not replace an existing valid strategy.

## Part D — Apple Pay and Google Pay

Add `ApplePayPayment.java` and `GooglePayPayment.java`, each implementing `PaymentStrategy.processPayment(double)`. Each class would own its new payment message and behavior. The new formats would need to be agreed upon because the question does not specify their exact messages.

Application setup would register the implementations with the existing public extension method:

```java
processor.registerPaymentType("APPLEPAY", new ApplePayPayment());
processor.registerPaymentType("GOOGLEPAY", new GooglePayPayment());
```

The client could then call `setPaymentType("APPLEPAY")` or `setPaymentType("GOOGLEPAY")` on the same processor. No changes are needed to `PaymentStrategy`, `PaymentProcessor.processPayment(double)`, `setPaymentType(String)`, `registerPaymentType(String, PaymentStrategy)`, or the three existing strategy classes. The client/setup code changes to register the new names. If the new methods must be available automatically in every fresh processor, the constructor's initial registrations would also be extended. Add tests for both messages, case-insensitive selection, and switching between new and existing strategies. The new payment classes are intentionally not implemented because Part D requests an explanation only.
