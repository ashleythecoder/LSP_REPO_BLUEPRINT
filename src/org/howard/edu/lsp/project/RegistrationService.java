package org.howard.edu.lsp.project;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import static org.howard.edu.lsp.project.RegistrationException.Reason.*;

/**
 * Coordinates events, attendees, and registrations in memory.
 * Immutable snapshots protect invariants from callers. Synchronized operations
 * make each capacity check and update atomic within one service instance.
 * Persistence and an authenticated front end are deployment concerns.
 */
public final class RegistrationService {
    /** Events indexed by their unique identifiers. */
    private final Map<String, Event> events = new LinkedHashMap<>();
    /** Attendees indexed by their unique identifiers. */
    private final Map<String, Attendee> attendees = new LinkedHashMap<>();
    /** Registration history indexed by registration identifier. */
    private final Map<String, Registration> registrations = new LinkedHashMap<>();
    /** Time source for event edits and registration timestamps. */
    private final Clock clock;
    /** Trusted policy for event-creation authorization. */
    private final Predicate<String> mayCreateEvent;
    /** Next service-local registration sequence number. */
    private long nextRegistrationId = 1;

    /**
     * Creates an isolated service with an explicit clock and authorization policy.
     * The policy is supplied by trusted application setup, not by a request's user.
     * @param clock clock whose zone defines campus-local event times
     * @param mayCreateEvent policy checking an authenticated caller identifier
     * @throws RegistrationException if either dependency is null
     */
    public RegistrationService(Clock clock, Predicate<String> mayCreateEvent) {
        if (clock == null || mayCreateEvent == null) {
            throw new RegistrationException(INVALID_INPUT, "Clock and authorization policy are required.");
        }
        this.clock = clock;
        this.mayCreateEvent = mayCreateEvent;
    }

    /**
     * Creates an OPEN event after checking the caller's authorization.
     * @param callerId identity established by a trusted authentication boundary
     * @param id unique event identifier
     * @param name event name
     * @param description event description
     * @param location event location
     * @param dateTime campus-local start time
     * @param capacity positive maximum attendees
     * @return the new event snapshot
     * @throws RegistrationException for unauthorized callers, invalid input, or a duplicate ID
     */
    public synchronized Event createEvent(String callerId, String id, String name,
            String description, String location, LocalDateTime dateTime, int capacity) {
        if (callerId == null || !mayCreateEvent.test(callerId)) {
            throw new RegistrationException(UNAUTHORIZED, "Caller cannot create events.");
        }
        Validation.text(id, "Event ID");
        Validation.event(name, description, location, dateTime, capacity);
        if (events.containsKey(id)) {
            throw new RegistrationException(DUPLICATE_ID, "Event ID already exists: " + id);
        }
        Event event = new Event(id, name, description, location, dateTime, capacity, EventStatus.OPEN);
        events.put(id, event);
        return event;
    }

    /**
     * Retrieves an event snapshot.
     * @param id event identifier
     * @return the event
     * @throws RegistrationException if the identifier is invalid or unknown
     */
    public synchronized Event getEvent(String id) {
        Validation.text(id, "Event ID");
        Event event = events.get(id);
        if (event == null) throw new RegistrationException(NOT_FOUND, "Event not found: " + id);
        return event;
    }

    /**
     * Replaces event information before its existing start time, retaining ID and status.
     * All checks precede replacement, so a failure preserves the original event.
     * @param id event identifier
     * @param name new name
     * @param description new description
     * @param location new location
     * @param dateTime new campus-local start time
     * @param capacity new positive capacity, at least the active registration count
     * @return the updated snapshot
     * @throws RegistrationException for missing events, invalid fields, a started event,
     *         a nonfuture replacement start, or a capacity below existing reservations
     */
    public synchronized Event updateEvent(String id, String name, String description,
            String location, LocalDateTime dateTime, int capacity) {
        Event old = getEvent(id);
        LocalDateTime now = LocalDateTime.now(clock);
        if (!now.isBefore(old.getDateTime())) {
            throw new RegistrationException(EVENT_STARTED, "The event has already started.");
        }
        Validation.event(name, description, location, dateTime, capacity);
        if (!now.isBefore(dateTime)) {
            throw new RegistrationException(INVALID_INPUT, "The updated start must be in the future.");
        }
        if (capacity < activeCount(id)) {
            throw new RegistrationException(CAPACITY_TOO_SMALL, "Capacity cannot exclude active attendees.");
        }
        Event updated = new Event(id, name, description, location, dateTime, capacity, old.getStatus());
        events.put(id, updated);
        return updated;
    }

    /**
     * Closes an event to additional registrations; repeated closes are harmless.
     * @param id event identifier
     * @return the closed event
     * @throws RegistrationException if the event is missing or already canceled
     */
    public synchronized Event closeEvent(String id) {
        Event event = getEvent(id);
        if (event.getStatus() == EventStatus.CANCELED) {
            throw new RegistrationException(INVALID_STATE, "A canceled event cannot be closed.");
        }
        return changeEventStatus(event, EventStatus.CLOSED);
    }

    /**
     * Cancels an event and prevents future registrations. Existing registration
     * records retain their status; cascade behavior awaits instructor clarification.
     * Repeated cancellation is harmless.
     * @param id event identifier
     * @return the canceled event
     * @throws RegistrationException if the event identifier is invalid or missing
     */
    public synchronized Event cancelEvent(String id) {
        return changeEventStatus(getEvent(id), EventStatus.CANCELED);
    }

    /**
     * Copies an event with a new status while preserving its information.
     * @param event existing snapshot
     * @param status replacement status
     * @return replacement snapshot stored by the service
     */
    private Event changeEventStatus(Event event, EventStatus status) {
        Event updated = new Event(event.getId(), event.getName(), event.getDescription(),
                event.getLocation(), event.getDateTime(), event.getCapacity(), status);
        events.put(event.getId(), updated);
        return updated;
    }

    /**
     * Creates an attendee record.
     * @param id unique attendee identifier
     * @param firstName first name
     * @param lastName last name
     * @param email nonblank email address
     * @return the new attendee
     * @throws RegistrationException for missing fields or a duplicate identifier
     */
    public synchronized Attendee createAttendee(String id, String firstName, String lastName, String email) {
        Validation.text(id, "Attendee ID");
        Validation.text(firstName, "First name");
        Validation.text(lastName, "Last name");
        Validation.text(email, "Email");
        if (attendees.containsKey(id)) {
            throw new RegistrationException(DUPLICATE_ID, "Attendee ID already exists: " + id);
        }
        Attendee attendee = new Attendee(id, firstName, lastName, email);
        attendees.put(id, attendee);
        return attendee;
    }

    /**
     * Retrieves an attendee.
     * @param id attendee identifier
     * @return the attendee snapshot
     * @throws RegistrationException if the identifier is invalid or unknown
     */
    public synchronized Attendee getAttendee(String id) {
        Validation.text(id, "Attendee ID");
        Attendee attendee = attendees.get(id);
        if (attendee == null) throw new RegistrationException(NOT_FOUND, "Attendee not found: " + id);
        return attendee;
    }

    /**
     * Reserves one place in an OPEN event for an existing attendee.
     * A prior registration for the same pair is rejected even if canceled;
     * reactivation rules await instructor clarification.
     * @param attendeeId attendee identifier
     * @param eventId event identifier
     * @return the new ACTIVE registration with a unique identifier and timestamp
     * @throws RegistrationException for missing records, a nonopen event,
     *         a duplicate pair, or exhausted capacity
     */
    public synchronized Registration register(String attendeeId, String eventId) {
        getAttendee(attendeeId);
        Event event = getEvent(eventId);
        if (event.getStatus() != EventStatus.OPEN) {
            throw new RegistrationException(EVENT_NOT_OPEN, "Event is not open.");
        }
        for (Registration registration : registrations.values()) {
            if (registration.getAttendeeId().equals(attendeeId)
                    && registration.getEventId().equals(eventId)) {
                throw new RegistrationException(ALREADY_REGISTERED, "Registration already exists for this pair.");
            }
        }
        if (activeCount(eventId) >= event.getCapacity()) {
            throw new RegistrationException(EVENT_FULL, "Event capacity has been reached.");
        }
        String id = "REG-" + nextRegistrationId++;
        Registration registration = new Registration(id, attendeeId, eventId,
                clock.instant(), RegistrationStatus.ACTIVE);
        registrations.put(id, registration);
        return registration;
    }

    /**
     * Retrieves a registration, including canceled records.
     * @param id registration identifier
     * @return registration snapshot
     * @throws RegistrationException if the identifier is invalid or unknown
     */
    public synchronized Registration getRegistration(String id) {
        Validation.text(id, "Registration ID");
        Registration registration = registrations.get(id);
        if (registration == null) throw new RegistrationException(NOT_FOUND, "Registration not found: " + id);
        return registration;
    }

    /**
     * Cancels a registration and frees its place; repeated cancellation is harmless.
     * @param id registration identifier
     * @return canceled registration preserving its ID, associations, and creation time
     * @throws RegistrationException if the identifier is invalid or unknown
     */
    public synchronized Registration cancelRegistration(String id) {
        Registration old = getRegistration(id);
        Registration canceled = new Registration(id, old.getAttendeeId(), old.getEventId(),
                old.getTimestamp(), RegistrationStatus.CANCELED);
        registrations.put(id, canceled);
        return canceled;
    }

    /**
     * Lists attendees with ACTIVE registrations for an event in registration order.
     * @param eventId event identifier
     * @return an unmodifiable snapshot, empty when no registrations are active
     * @throws RegistrationException if the event identifier is invalid or unknown
     */
    public synchronized List<Attendee> getAttendeesForEvent(String eventId) {
        getEvent(eventId);
        List<Attendee> result = new ArrayList<>();
        for (Registration registration : registrations.values()) {
            if (registration.getEventId().equals(eventId)
                    && registration.getStatus() == RegistrationStatus.ACTIVE) {
                result.add(attendees.get(registration.getAttendeeId()));
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Lists events with ACTIVE registrations for an attendee in registration order.
     * Event status remains visible in each snapshot, including CANCELED.
     * @param attendeeId attendee identifier
     * @return an unmodifiable snapshot, empty when no registrations are active
     * @throws RegistrationException if the attendee identifier is invalid or unknown
     */
    public synchronized List<Event> getEventsForAttendee(String attendeeId) {
        getAttendee(attendeeId);
        List<Event> result = new ArrayList<>();
        for (Registration registration : registrations.values()) {
            if (registration.getAttendeeId().equals(attendeeId)
                    && registration.getStatus() == RegistrationStatus.ACTIVE) {
                result.add(events.get(registration.getEventId()));
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Counts active reservations for a known event.
     * @param eventId event identifier
     * @return number of ACTIVE registrations
     */
    private int activeCount(String eventId) {
        int count = 0;
        for (Registration registration : registrations.values()) {
            if (registration.getEventId().equals(eventId)
                    && registration.getStatus() == RegistrationStatus.ACTIVE) count++;
        }
        return count;
    }
}
