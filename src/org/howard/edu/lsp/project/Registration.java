package org.howard.edu.lsp.project;

import java.time.Instant;

/** Immutable registration snapshot; changes are coordinated by RegistrationService. */
public final class Registration {
    /** Unique record identifier. */
    private final String id;
    /** Identifier of the associated attendee. */
    private final String attendeeId;
    /** Identifier of the associated event. */
    private final String eventId;
    /** Instant at which this registration was created. */
    private final Instant timestamp;
    /** Lifecycle status of this snapshot. */
    private final RegistrationStatus status;

    /**
     * Creates a snapshot from values validated by the service.
     * @param id unique registration identifier
     * @param attendeeId identifier of the associated attendee
     * @param eventId identifier of the associated event
     * @param timestamp time this registration was created
     * @param status current registration status
     */
    Registration(String id, String attendeeId, String eventId, Instant timestamp, RegistrationStatus status) {
        this.id = id;
        this.attendeeId = attendeeId;
        this.eventId = eventId;
        this.timestamp = timestamp;
        this.status = status;
    }

    /**
     * Returns unique registration identifier.
     * @return unique registration identifier
     */
    public String getId() { return id; }

    /**
     * Returns identifier of the associated attendee.
     * @return identifier of the associated attendee
     */
    public String getAttendeeId() { return attendeeId; }

    /**
     * Returns identifier of the associated event.
     * @return identifier of the associated event
     */
    public String getEventId() { return eventId; }

    /**
     * Returns time this registration was created.
     * @return time this registration was created
     */
    public Instant getTimestamp() { return timestamp; }

    /**
     * Returns current registration status.
     * @return current registration status
     */
    public RegistrationStatus getStatus() { return status; }
}
