package org.howard.edu.lsp.project;

/** Lifecycle states of a campus event. */
public enum EventStatus {
    /** Registrations are accepted subject to capacity. */
    OPEN,
    /** Additional registrations are not accepted. */
    CLOSED,
    /** The event has been canceled. */
    CANCELED
}
