# Part B — CRC cards

The following design preserves the supplied behavior. Interfaces describe replaceable roles; the concrete classes underneath them provide the current console and file behavior.

Class: ReservationRequest
Responsibilities:
- Hold requester name, requester email, facility name, facility type, requester type, and hours in private, immutable fields.
- Expose the request values through read-only operations without adding new validation rules.
Collaborators: None.

Class: PricedReservation
Responsibilities:
- Hold a ReservationRequest and its calculated total in private, immutable fields.
- Supply the request and total to collaborators that display or save the reservation.
Collaborators: ReservationRequest.

Class: ReservationPricing
Responsibilities:
- Calculate the hourly rate: CLASSROOM is 50.0, CONFERENCE_ROOM is 100.0, and AUDITORIUM is 250.0, using the original case-sensitive names.
- Throw IllegalArgumentException with the message "Unsupported facility type" for an unsupported facility type.
- Multiply the rate by hours, then apply the STUDENT multiplier of 0.50 or FACULTY multiplier of 0.75; other requester types pay the full amount.
- Return a PricedReservation without introducing amount, hours, or discount validation.
Collaborators: ReservationRequest, PricedReservation.

Class: ReservationRepository (interface)
Responsibilities:
- Define an operation to save a PricedReservation.
- Report storage failures to its caller as IOException.
Collaborators: PricedReservation.

Class: FileReservationRepository (implements ReservationRepository)
Responsibilities:
- Append to reservations.txt, preserving the existing file and closing the writer afterward.
- Write requester name, facility name, hours, and total separated by commas, followed by a newline, with the original numeric formatting.
- Let IOException reach the processor for the existing failure-handling behavior.
Collaborators: PricedReservation, ReservationRequest, FileWriter.

Class: ReservationPresenter (interface)
Responsibilities:
- Define operations to display a confirmation, report a storage failure, and display the processing timestamp.
Collaborators: PricedReservation, IOException, LocalDateTime.

Class: ConsoleReservationPresenter (implements ReservationPresenter)
Responsibilities:
- Print "Reservation Confirmation", followed by the original "Requester: ", "Facility: ", "Hours: ", and "Total: $" lines with the corresponding values.
- Report a storage failure using the exception's stack trace.
- Print "Reservation processed at " followed by the supplied timestamp.
Collaborators: PricedReservation, ReservationRequest, IOException, LocalDateTime, System.out.

Class: ReservationNotifier (interface)
Responsibilities:
- Define the operation for announcing confirmation to the requester.
Collaborators: ReservationRequest.

Class: ConsoleReservationNotifier (implements ReservationNotifier)
Responsibilities:
- Print "Sending confirmation to " followed by the requester email, preserving the existing simulated notification rather than sending a real email.
Collaborators: ReservationRequest, System.out.

Class: ReservationProcessor
Responsibilities:
- Receive the pricing, repository, presenter, and notifier collaborators through its constructor.
- Coordinate processing: price the request, present the confirmation, save the priced reservation, announce notification, and present the current processing timestamp.
- If saving throws IOException, ask the presenter to report it and then continue with notification and the timestamp, as the original method does.
- Obtain LocalDateTime.now() at the final step; do not calculate prices, format output, or write records itself.
Collaborators: ReservationRequest, PricedReservation, ReservationPricing, ReservationRepository, ReservationPresenter, ReservationNotifier, LocalDateTime.

## Preserved sequence and behavior

For a supported request, the same pricing calculation precedes the same confirmation lines, append operation, simulated notification, and timestamp. An unsupported facility type stops processing before any output or storage. An IOException during storage is reported but does not prevent the final two messages. No database, actual email service, additional validation, or changed failure policy is introduced.
