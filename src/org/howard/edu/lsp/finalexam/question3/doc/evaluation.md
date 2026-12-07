# Part A — Design evaluation

`ReservationProcessor` exposes all six instance fields publicly. Any client can change the reservation's state directly, so the class does not control its own representation. Clients become coupled to the exact field layout instead of a stable interface. This violates information hiding and makes later representation changes spread into calling code.

`processReservation()` has several unrelated responsibilities: it chooses prices and discounts, formats a confirmation, appends a record, reports an I/O failure, announces notification, and obtains and displays the current time. These responsibilities change for different reasons. Combining them gives the class low cohesion and makes it a central location that must be edited for changes in business rules, storage, or presentation.

The processor directly constructs `FileWriter` with the filename `reservations.txt` and calls `System.out.println` and `printStackTrace`. It therefore knows both the reservation workflow and the details of file storage and console presentation. Those concrete dependencies prevent the workflow from collaborating through replaceable interfaces. Testing or changing one concern requires dealing with the others.

The facility-type branches and requester-type branches embed two separate sets of business rules inside the workflow. A new rate or discount requires changing the same method that controls persistence and notifications. The issue is the placement of those rules, not simply the existence of conditionals: pricing decisions belong in a cohesive pricing collaborator, while the processor should coordinate a reservation.

The six public values are also passed around conceptually as loose state rather than a reservation request with a defined boundary. There is no object responsible for keeping that request together, and no collaborator owns the computed reservation result. Introducing these concepts would make the responsibilities and information passed between collaborators explicit.
