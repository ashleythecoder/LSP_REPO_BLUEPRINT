package org.howard.edu.lsp.project;

import java.time.LocalDateTime;

/** Immutable event snapshot; changes are coordinated by RegistrationService. */
public final class Event {
    /** Unique record identifier. */
    private final String id;
    /** Display name of this event. */
    private final String name;
    /** Description of this event. */
    private final String description;
    /** Location of this event. */
    private final String location;
    /** Campus-local event start time. */
    private final LocalDateTime dateTime;
    /** Maximum number of active registrations. */
    private final int capacity;
    /** Lifecycle status of this snapshot. */
    private final EventStatus status;

    /**
     * Creates a snapshot from values validated by the service.
     * @param id unique event identifier
     * @param name event name
     * @param description event description
     * @param location event location
     * @param dateTime start in America/New_York campus local time
     * @param capacity maximum attendee count
     * @param status current event status
     */
    Event(String id, String name, String description, String location, LocalDateTime dateTime, int capacity, EventStatus status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.location = location;
        this.dateTime = dateTime;
        this.capacity = capacity;
        this.status = status;
    }

    /**
     * Returns unique event identifier.
     * @return unique event identifier
     */
    public String getId() { return id; }

    /**
     * Returns event name.
     * @return event name
     */
    public String getName() { return name; }

    /**
     * Returns event description.
     * @return event description
     */
    public String getDescription() { return description; }

    /**
     * Returns event location.
     * @return event location
     */
    public String getLocation() { return location; }

    /**
     * Returns start in America/New_York campus local time.
     * @return start in America/New_York campus local time
     */
    public LocalDateTime getDateTime() { return dateTime; }

    /**
     * Returns maximum attendee count.
     * @return maximum attendee count
     */
    public int getCapacity() { return capacity; }

    /**
     * Returns current event status.
     * @return current event status
     */
    public EventStatus getStatus() { return status; }
}
