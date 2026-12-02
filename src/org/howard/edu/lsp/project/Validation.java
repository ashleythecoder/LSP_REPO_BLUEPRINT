package org.howard.edu.lsp.project;

import java.time.LocalDateTime;
import static org.howard.edu.lsp.project.RegistrationException.Reason.INVALID_INPUT;

/** Shared argument checks used by the domain and service. */
final class Validation {
    /** Prevents instantiation of this utility. */
    private Validation() { }

    /**
     * Checks that a text field is present without silently rewriting it.
     * @param value supplied text
     * @param field field name for error reporting
     * @return the original text
     * @throws RegistrationException if the text is null or blank
     */
    static String text(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new RegistrationException(INVALID_INPUT, field + " is required.");
        }
        return value;
    }

    /**
     * Checks an event's editable information before any state change.
     * @param name event name
     * @param description event description
     * @param location event location
     * @param dateTime event start in campus local time
     * @param capacity maximum attendees
     * @throws RegistrationException if a field is absent or capacity is nonpositive
     */
    static void event(String name, String description, String location,
                      LocalDateTime dateTime, int capacity) {
        text(name, "Event name");
        text(description, "Event description");
        text(location, "Event location");
        if (dateTime == null || capacity <= 0) {
            throw new RegistrationException(INVALID_INPUT,
                    "An event start time and positive capacity are required.");
        }
    }
}
