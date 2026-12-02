package org.howard.edu.lsp.project;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.howard.edu.lsp.project.RegistrationException.Reason.*;

/** Behavioral tests of the capstone domain, invariants, and failure paths. */
public class RegistrationServiceTest {
    /** Fixed instant shared by deterministic tests. */
    private static final Instant NOW = Instant.parse("2026-12-01T15:00:00Z");
    /** Campus time zone used by the fixtures. */
    private static final ZoneId CAMPUS = ZoneId.of("America/New_York");
    /** Future event time used by the fixtures. */
    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 18, 0);
    /** Fresh service instance created for each test. */
    private RegistrationService service;

    /** Creates the test fixture container. */
    public RegistrationServiceTest() { }

    /** Creates independent data for every test. */
    @BeforeEach
    void setUp() {
        service = new RegistrationService(Clock.fixed(NOW, CAMPUS), "staff-1"::equals);
    }

    /**
     * Adds an event with conventional fixture details.
     * @param id event identifier
     * @param capacity maximum attendees
     * @return created event
     */
    private Event event(String id, int capacity) {
        return service.createEvent("staff-1", id, "Career Fair", "Meet employers", "Student Center", START, capacity);
    }

    /**
     * Adds an attendee fixture.
     * @param id attendee identifier
     * @return created attendee
     */
    private Attendee attendee(String id) {
        return service.createAttendee(id, "Ashley", "Petgrave", id + "@howard.edu");
    }

    /**
     * Verifies that an operation fails with the intended domain reason.
     * @param reason expected failure reason
     * @param operation operation under test
     */
    private void rejects(RegistrationException.Reason reason, Executable operation) {
        RegistrationException error = assertThrows(RegistrationException.class, operation);
        assertEquals(reason, error.getReason());
        assertNotNull(error.getMessage());
        assertFalse(error.getMessage().trim().isEmpty());
    }

    /** Verifies all event information and initial state survive creation and retrieval. */
    @Test
    void createsAndRetrievesEvent() {
        Event created = event("E1", 2);
        Event found = service.getEvent("E1");
        assertSame(created, found);
        assertEquals("E1", found.getId());
        assertEquals("Career Fair", found.getName());
        assertEquals("Meet employers", found.getDescription());
        assertEquals("Student Center", found.getLocation());
        assertEquals(START, found.getDateTime());
        assertEquals(2, found.getCapacity());
        assertEquals(EventStatus.OPEN, found.getStatus());
    }

    /** Unauthorized creation leaves no event behind. */
    @Test
    void rejectsUnauthorizedEventCreation() {
        rejects(UNAUTHORIZED, () -> service.createEvent("student", "E1", "Name", "Desc", "Room", START, 1));
        rejects(UNAUTHORIZED, () -> service.createEvent(null, "E1", "Name", "Desc", "Room", START, 1));
        rejects(NOT_FOUND, () -> service.getEvent("E1"));
    }

    /** Construction requires both trusted dependencies. */
    @Test
    void rejectsMissingDependencies() {
        rejects(INVALID_INPUT, () -> new RegistrationService(null, id -> true));
        rejects(INVALID_INPUT, () -> new RegistrationService(Clock.fixed(NOW, CAMPUS), null));
    }

    /** Duplicate event IDs cannot overwrite existing data. */
    @Test
    void rejectsDuplicateEventIdWithoutOverwrite() {
        Event original = event("E1", 2);
        rejects(DUPLICATE_ID, () -> service.createEvent("staff-1", "E1", "Other", "Other", "Other", START, 99));
        assertSame(original, service.getEvent("E1"));
    }

    /**
     * Required event fields reject missing text.
     * @param bad invalid field value
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejectsMissingEventText(String bad) {
        rejects(INVALID_INPUT, () -> service.createEvent("staff-1", bad, "Name", "Desc", "Room", START, 1));
        rejects(INVALID_INPUT, () -> service.createEvent("staff-1", "E", bad, "Desc", "Room", START, 1));
        rejects(INVALID_INPUT, () -> service.createEvent("staff-1", "E", "Name", bad, "Room", START, 1));
        rejects(INVALID_INPUT, () -> service.createEvent("staff-1", "E", "Name", "Desc", bad, START, 1));
        rejects(NOT_FOUND, () -> service.getEvent("E"));
    }

    /**
     * Capacity must be positive.
     * @param capacity nonpositive proposed maximum
     */
    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void rejectsInvalidCapacity(int capacity) {
        rejects(INVALID_INPUT, () -> event("E", capacity));
        rejects(NOT_FOUND, () -> service.getEvent("E"));
    }

    /** Events need a start time, and invalid updates are atomic. */
    @Test
    void rejectsNullDateAndInvalidUpdateWithoutMutation() {
        rejects(INVALID_INPUT, () -> service.createEvent("staff-1", "E", "Name", "Desc", "Room", null, 1));
        Event original = event("E", 2);
        rejects(INVALID_INPUT, () -> service.updateEvent("E", "New", "Desc", "Room", null, 2));
        rejects(INVALID_INPUT, () -> service.updateEvent("E", "New", "Desc", "Room", START, 0));
        rejects(INVALID_INPUT, () -> service.updateEvent("E", " ", "Desc", "Room", START, 2));
        rejects(INVALID_INPUT, () -> service.updateEvent("E", "New", null, "Room", START, 2));
        rejects(INVALID_INPUT, () -> service.updateEvent("E", "New", "Desc", "", START, 2));
        assertSame(original, service.getEvent("E"));
    }

    /** Updates replace editable details while leaving earlier snapshots unchanged. */
    @Test
    void updatesEventBeforeStart() {
        Event original = event("E", 2);
        Event updated = service.updateEvent("E", "Lecture", "Guest speaker", "Auditorium", START.plusDays(1), 3);
        assertEquals("E", updated.getId());
        assertEquals("Lecture", updated.getName());
        assertEquals("Guest speaker", updated.getDescription());
        assertEquals("Auditorium", updated.getLocation());
        assertEquals(START.plusDays(1), updated.getDateTime());
        assertEquals(3, updated.getCapacity());
        assertEquals(EventStatus.OPEN, updated.getStatus());
        assertSame(updated, service.getEvent("E"));
        assertEquals("Career Fair", original.getName());
        assertEquals(2, original.getCapacity());
    }

    /**
     * The original event start is a strict edit boundary.
     * @param seconds seconds relative to the existing event start
     */
    @ParameterizedTest
    @ValueSource(ints = {0, 1, 3600})
    void rejectsEditsAtOrAfterStart(int seconds) {
        service = new RegistrationService(Clock.fixed(START.atZone(CAMPUS).toInstant().plusSeconds(seconds), CAMPUS), id -> true);
        Event original = event("E", 2);
        rejects(EVENT_STARTED, () -> service.updateEvent("E", "New", "Desc", "Room", START.plusDays(1), 2));
        assertSame(original, service.getEvent("E"));
    }

    /** Editing one second before the start is permitted. */
    @Test
    void allowsEditImmediatelyBeforeStart() {
        service = new RegistrationService(Clock.fixed(START.atZone(CAMPUS).toInstant().minusSeconds(1), CAMPUS), id -> true);
        event("E", 1);
        assertEquals("New", service.updateEvent("E", "New", "Desc", "Room", START, 1).getName());
    }

    /** A date change cannot move an event to the present or past. */
    @Test
    void rejectsReplacementStartAtOrBeforeNow() {
        Event original = event("E", 1);
        LocalDateTime now = LocalDateTime.ofInstant(NOW, CAMPUS);
        rejects(INVALID_INPUT, () -> service.updateEvent("E", "New", "Desc", "Room", now, 1));
        rejects(INVALID_INPUT, () -> service.updateEvent("E", "New", "Desc", "Room", now.minusSeconds(1), 1));
        assertSame(original, service.getEvent("E"));
    }

    /** Capacity edits respect active reservations and the exact lower boundary. */
    @Test
    void cannotShrinkBelowActiveCountButMayEqualIt() {
        event("E", 3); attendee("A"); attendee("B");
        service.register("A", "E");
        Registration b = service.register("B", "E");
        rejects(CAPACITY_TOO_SMALL, () -> service.updateEvent("E", "New", "Desc", "Room", START, 1));
        assertEquals(3, service.getEvent("E").getCapacity());
        assertEquals(2, service.updateEvent("E", "New", "Desc", "Room", START, 2).getCapacity());
        service.cancelRegistration(b.getId());
        assertEquals(1, service.updateEvent("E", "New", "Desc", "Room", START, 1).getCapacity());
    }

    /** Closing preserves event details and prevents registrations. */
    @Test
    void closesEventAndBlocksNewRegistration() {
        event("E", 2); attendee("A");
        Event closed = service.closeEvent("E");
        assertEquals(EventStatus.CLOSED, closed.getStatus());
        assertEquals("Career Fair", closed.getName());
        assertEquals("Meet employers", closed.getDescription());
        assertEquals("Student Center", closed.getLocation());
        assertEquals(START, closed.getDateTime());
        assertEquals(2, closed.getCapacity());
        assertEquals(EventStatus.CLOSED, service.closeEvent("E").getStatus());
        rejects(EVENT_NOT_OPEN, () -> service.register("A", "E"));
        assertTrue(service.getAttendeesForEvent("E").isEmpty());
    }

    /** Updating information does not reopen a closed event. */
    @Test
    void updatePreservesClosedStatus() {
        event("E", 1); service.closeEvent("E");
        assertEquals(EventStatus.CLOSED, service.updateEvent("E", "New", "Desc", "Room", START, 2).getStatus());
    }

    /** Both open and closed events can be canceled; cancellation is terminal. */
    @Test
    void cancelsOpenAndClosedEvents() {
        event("E", 1); event("F", 1); attendee("A");
        service.closeEvent("F");
        assertEquals(EventStatus.CANCELED, service.cancelEvent("E").getStatus());
        assertEquals(EventStatus.CANCELED, service.cancelEvent("F").getStatus());
        assertEquals(EventStatus.CANCELED, service.cancelEvent("E").getStatus());
        rejects(EVENT_NOT_OPEN, () -> service.register("A", "E"));
        rejects(INVALID_STATE, () -> service.closeEvent("E"));
        assertEquals(EventStatus.CANCELED, service.getEvent("E").getStatus());
    }

    /** All attendee fields are retained and readable. */
    @Test
    void createsAndRetrievesAttendee() {
        Attendee created = attendee("A");
        assertSame(created, service.getAttendee("A"));
        assertEquals("A", created.getId());
        assertEquals("Ashley", created.getFirstName());
        assertEquals("Petgrave", created.getLastName());
        assertEquals("A@howard.edu", created.getEmail());
    }

    /** A duplicate attendee ID leaves the original record intact. */
    @Test
    void rejectsDuplicateAttendeeIdWithoutOverwrite() {
        Attendee original = attendee("A");
        rejects(DUPLICATE_ID, () -> service.createAttendee("A", "Other", "Person", "other@howard.edu"));
        assertSame(original, service.getAttendee("A"));
    }

    /**
     * Required attendee fields reject missing text.
     * @param bad invalid field value
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejectsMissingAttendeeText(String bad) {
        rejects(INVALID_INPUT, () -> service.createAttendee(bad, "First", "Last", "a@howard.edu"));
        rejects(INVALID_INPUT, () -> service.createAttendee("A", bad, "Last", "a@howard.edu"));
        rejects(INVALID_INPUT, () -> service.createAttendee("A", "First", bad, "a@howard.edu"));
        rejects(INVALID_INPUT, () -> service.createAttendee("A", "First", "Last", bad));
        rejects(NOT_FOUND, () -> service.getAttendee("A"));
    }

    /** Registrations connect exactly one attendee and event and carry a timestamp. */
    @Test
    void registersAndRetrievesCompleteRecord() {
        event("E", 1); attendee("A");
        Registration registration = service.register("A", "E");
        assertNotNull(registration.getId());
        assertFalse(registration.getId().isEmpty());
        assertEquals("A", registration.getAttendeeId());
        assertEquals("E", registration.getEventId());
        assertEquals(NOW, registration.getTimestamp());
        assertEquals(RegistrationStatus.ACTIVE, registration.getStatus());
        assertSame(registration, service.getRegistration(registration.getId()));
        assertEquals("A", service.getAttendeesForEvent("E").get(0).getId());
        assertEquals("E", service.getEventsForAttendee("A").get(0).getId());
    }

    /** Missing participants never create partial reservations. */
    @Test
    void rejectsUnknownRegistrationParticipants() {
        event("E", 1); attendee("A");
        rejects(NOT_FOUND, () -> service.register("missing", "E"));
        rejects(NOT_FOUND, () -> service.register("A", "missing"));
        assertTrue(service.getAttendeesForEvent("E").isEmpty());
        assertTrue(service.getEventsForAttendee("A").isEmpty());
    }

    /** Duplicate reservations do not consume additional places. */
    @Test
    void rejectsActiveDuplicateAndAllowsDifferentAttendee() {
        event("E", 2); attendee("A"); attendee("B");
        Registration first = service.register("A", "E");
        rejects(ALREADY_REGISTERED, () -> service.register("A", "E"));
        Registration second = service.register("B", "E");
        assertNotEquals(first.getId(), second.getId());
        assertEquals(2, service.getAttendeesForEvent("E").size());
    }

    /** The last available place succeeds; the next request is rejected. */
    @Test
    void enforcesExactCapacityBoundary() {
        event("E", 1); attendee("A"); attendee("B");
        service.register("A", "E");
        rejects(EVENT_FULL, () -> service.register("B", "E"));
        assertEquals(1, service.getAttendeesForEvent("E").size());
        assertEquals("A", service.getAttendeesForEvent("E").get(0).getId());
        assertTrue(service.getEventsForAttendee("B").isEmpty());
    }

    /** Canceling frees exactly one place and preserves registration history. */
    @Test
    void cancelRegistrationFreesCapacity() {
        event("E", 1); attendee("A"); attendee("B");
        Registration active = service.register("A", "E");
        Registration canceled = service.cancelRegistration(active.getId());
        assertEquals(active.getId(), canceled.getId());
        assertEquals(active.getTimestamp(), canceled.getTimestamp());
        assertEquals("A", canceled.getAttendeeId());
        assertEquals("E", canceled.getEventId());
        assertEquals(RegistrationStatus.CANCELED, canceled.getStatus());
        assertEquals(RegistrationStatus.CANCELED, service.getRegistration(active.getId()).getStatus());
        assertEquals(RegistrationStatus.ACTIVE, active.getStatus());
        assertTrue(service.getAttendeesForEvent("E").isEmpty());
        assertTrue(service.getEventsForAttendee("A").isEmpty());
        Registration replacement = service.register("B", "E");
        assertNotEquals(active.getId(), replacement.getId());
        assertEquals("B", service.getAttendeesForEvent("E").get(0).getId());
    }

    /** Repeated cancellation cannot release a different attendee's place. */
    @Test
    void repeatedCancellationDoesNotOverReleaseCapacity() {
        event("E", 1); attendee("A"); attendee("B"); attendee("C");
        Registration first = service.register("A", "E");
        service.cancelRegistration(first.getId());
        service.register("B", "E");
        assertEquals(RegistrationStatus.CANCELED, service.cancelRegistration(first.getId()).getStatus());
        rejects(EVENT_FULL, () -> service.register("C", "E"));
        assertEquals(1, service.getAttendeesForEvent("E").size());
    }

    /** Cancellation is available even after an event is closed. */
    @Test
    void canCancelRegistrationForClosedEvent() {
        event("E", 1); attendee("A");
        Registration registration = service.register("A", "E");
        service.closeEvent("E");
        service.cancelRegistration(registration.getId());
        assertTrue(service.getAttendeesForEvent("E").isEmpty());
        assertEquals(EventStatus.CLOSED, service.getEvent("E").getStatus());
    }

    /** Each query is filtered by its selected entity and ACTIVE registrations. */
    @Test
    void queriesFilterMultipleEventsAndAttendees() {
        event("E", 3); event("F", 3); event("G", 3);
        attendee("A"); attendee("B"); attendee("C");
        service.register("A", "E");
        Registration canceled = service.register("B", "E");
        service.register("A", "F"); service.register("C", "F");
        service.cancelRegistration(canceled.getId());
        assertEquals(1, service.getAttendeesForEvent("E").size());
        assertEquals("A", service.getAttendeesForEvent("E").get(0).getId());
        assertEquals(2, service.getAttendeesForEvent("F").size());
        assertEquals("C", service.getAttendeesForEvent("F").get(1).getId());
        List<Event> events = service.getEventsForAttendee("A");
        assertEquals(2, events.size());
        assertEquals("E", events.get(0).getId()); assertEquals("F", events.get(1).getId());
        assertTrue(service.getEventsForAttendee("B").isEmpty());
        assertTrue(service.getAttendeesForEvent("G").isEmpty());
    }

    /** Query lists and model snapshots cannot mutate internal service state. */
    @Test
    void queryResultsAreUnmodifiableIndependentSnapshots() {
        event("E", 2); attendee("A"); attendee("B"); service.register("A", "E");
        List<Attendee> oldAttendees = service.getAttendeesForEvent("E");
        List<Event> oldEvents = service.getEventsForAttendee("A");
        assertThrows(UnsupportedOperationException.class, oldAttendees::clear);
        assertThrows(UnsupportedOperationException.class, oldEvents::clear);
        service.register("B", "E"); service.closeEvent("E");
        assertEquals(1, oldAttendees.size());
        assertEquals(2, service.getAttendeesForEvent("E").size());
        assertEquals(EventStatus.OPEN, oldEvents.get(0).getStatus());
        assertEquals(EventStatus.CLOSED, service.getEventsForAttendee("A").get(0).getStatus());
    }

    /** Known entities with no registrations have empty query results. */
    @Test
    void emptyQueriesAreWellDefined() {
        event("E", 1); attendee("A");
        assertTrue(service.getAttendeesForEvent("E").isEmpty());
        assertTrue(service.getEventsForAttendee("A").isEmpty());
    }

    /** Unknown identifiers consistently produce custom not-found errors. */
    @Test
    void rejectsUnknownIdsAcrossOperations() {
        rejects(NOT_FOUND, () -> service.getEvent("missing"));
        rejects(NOT_FOUND, () -> service.getAttendee("missing"));
        rejects(NOT_FOUND, () -> service.getRegistration("missing"));
        rejects(NOT_FOUND, () -> service.updateEvent("missing", "N", "D", "L", START, 1));
        rejects(NOT_FOUND, () -> service.closeEvent("missing"));
        rejects(NOT_FOUND, () -> service.cancelEvent("missing"));
        rejects(NOT_FOUND, () -> service.cancelRegistration("missing"));
        rejects(NOT_FOUND, () -> service.getAttendeesForEvent("missing"));
        rejects(NOT_FOUND, () -> service.getEventsForAttendee("missing"));
    }

    /**
     * Null and blank identifiers are rejected before map lookups.
     * @param bad invalid identifier
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void rejectsInvalidLookupIds(String bad) {
        rejects(INVALID_INPUT, () -> service.getEvent(bad));
        rejects(INVALID_INPUT, () -> service.getAttendee(bad));
        rejects(INVALID_INPUT, () -> service.getRegistration(bad));
        rejects(INVALID_INPUT, () -> service.closeEvent(bad));
        rejects(INVALID_INPUT, () -> service.cancelEvent(bad));
        rejects(INVALID_INPUT, () -> service.cancelRegistration(bad));
        rejects(INVALID_INPUT, () -> service.getAttendeesForEvent(bad));
        rejects(INVALID_INPUT, () -> service.getEventsForAttendee(bad));
    }

    /** Distinct services never share records. */
    @Test
    void serviceInstancesAreIndependent() {
        event("E", 1); attendee("A"); service.register("A", "E");
        RegistrationService other = new RegistrationService(Clock.fixed(NOW, CAMPUS), id -> true);
        rejects(NOT_FOUND, () -> other.getEvent("E"));
        rejects(NOT_FOUND, () -> other.getAttendee("A"));
    }

    /**
     * Two simultaneous requests for the last place cannot both succeed.
     * @throws Exception if a concurrent task cannot complete
     */
    @Test
    void simultaneousRegistrationsCannotExceedCapacity() throws Exception {
        event("E", 1); attendee("A"); attendee("B");
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> a = pool.submit(() -> attemptRegistration("A", start));
            Future<Boolean> b = pool.submit(() -> attemptRegistration("B", start));
            start.countDown();
            int successes = (a.get(5, java.util.concurrent.TimeUnit.SECONDS) ? 1 : 0)
                    + (b.get(5, java.util.concurrent.TimeUnit.SECONDS) ? 1 : 0);
            assertEquals(1, successes);
            assertEquals(1, service.getAttendeesForEvent("E").size());
        } finally { pool.shutdownNow(); }
    }

    /**
     * Waits for a shared starting signal and attempts a reservation.
     * @param attendeeId competing attendee
     * @param start start signal
     * @return whether a reservation was obtained
     * @throws InterruptedException if the task is interrupted
     */
    private boolean attemptRegistration(String attendeeId, CountDownLatch start) throws InterruptedException {
        start.await();
        try { service.register(attendeeId, "E"); return true; }
        catch (RegistrationException exception) {
            assertEquals(EVENT_FULL, exception.getReason());
            return false;
        }
    }
    /** The current duplicate rule also rejects a previously canceled pair. */
    @Test
    void canceledPairCannotCreateAnotherRegistration() {
        event("E", 2); attendee("A");
        Registration first = service.register("A", "E");
        service.cancelRegistration(first.getId());
        rejects(ALREADY_REGISTERED, () -> service.register("A", "E"));
        assertTrue(service.getAttendeesForEvent("E").isEmpty());
        assertEquals(RegistrationStatus.CANCELED, service.getRegistration(first.getId()).getStatus());
    }

    /** Event cancellation preserves the currently specified registration history. */
    @Test
    void canceledEventRetainsRegistrationRecords() {
        event("E", 1); attendee("A");
        Registration registration = service.register("A", "E");
        service.cancelEvent("E");
        assertEquals(RegistrationStatus.ACTIVE, service.getRegistration(registration.getId()).getStatus());
        assertEquals(EventStatus.CANCELED, service.getEventsForAttendee("A").get(0).getStatus());
        service.cancelRegistration(registration.getId());
        assertTrue(service.getAttendeesForEvent("E").isEmpty());
        assertTrue(service.getEventsForAttendee("A").isEmpty());
    }

    /** Increasing a full event's capacity allows a new reservation. */
    @Test
    void capacityIncreaseMakesAdditionalPlaceAvailable() {
        event("E", 1); attendee("A"); attendee("B");
        service.register("A", "E");
        rejects(EVENT_FULL, () -> service.register("B", "E"));
        service.updateEvent("E", "Career Fair", "Meet employers", "Student Center", START, 2);
        assertEquals(RegistrationStatus.ACTIVE, service.register("B", "E").getStatus());
        assertEquals(2, service.getAttendeesForEvent("E").size());
    }

    /** Maximum positive capacity does not overflow registration checks. */
    @Test
    void supportsMaximumPositiveCapacity() {
        event("E", Integer.MAX_VALUE); attendee("A");
        assertEquals(RegistrationStatus.ACTIVE, service.register("A", "E").getStatus());
        assertEquals(Integer.MAX_VALUE, service.getEvent("E").getCapacity());
        assertEquals(1, service.getAttendeesForEvent("E").size());
    }

}
