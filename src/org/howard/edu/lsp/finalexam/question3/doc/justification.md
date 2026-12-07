# Part C — Justification

`ReservationRequest` replaces six publicly writable fields with a private, immutable representation and read-only access. `PricedReservation` keeps the request and calculated total together. These CRC responsibilities address information hiding and make the information exchanged by collaborators explicit without giving a data object responsibility for console or file operations.

`ReservationPricing` owns rates, requester discounts, and calculation. The processor delegates that work rather than embedding both sets of rules in its workflow. Rate and discount changes therefore affect one cohesive pricing class. A strategy hierarchy could become useful if pricing becomes substantially more complex, but the supplied rules do not require a separate class for every constant to achieve this separation.

`ReservationProcessor` retains the meaningful responsibility of coordinating the steps. `FileReservationRepository` owns record formatting and file writing, `ConsoleReservationPresenter` owns confirmation and error presentation, and `ConsoleReservationNotifier` owns the existing notification message. These cards divide the original method by reasons for change, so a storage change does not require editing pricing or confirmation formatting.

The `ReservationRepository`, `ReservationPresenter`, and `ReservationNotifier` interfaces remove the workflow's direct dependence on FileWriter and console operations. Constructor-supplied implementations allow a different storage or presentation mechanism, or a test substitute, without changing the processor's coordination logic. The dependencies point from the coordinating object to the capabilities it needs; the request and priced-result objects do not depend on the processor.

The division preserves behavior rather than silently changing requirements: the processor still catches a storage IOException, asks the presenter to report it, and continues. Pricing remains case-sensitive with the same rates and multipliers, records keep their original format, and the notifier still prints a message. The improvement is in ownership of responsibilities and replaceable collaborations, not additional functionality.
