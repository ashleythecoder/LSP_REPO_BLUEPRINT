package org.howard.edu.lsp.project;

/** A rejected domain operation, identified by a stable reason code. */
public final class RegistrationException extends RuntimeException {
    /** Serialization compatibility version. */
    private static final long serialVersionUID = 1L;
    /** Reasons an operation can be rejected. */
    public enum Reason {
        /** An argument is null, blank, or otherwise invalid. */
        INVALID_INPUT,
        /** An event or attendee identifier is already in use. */
        DUPLICATE_ID,
        /** A requested entity does not exist. */
        NOT_FOUND,
        /** The caller is not authorized to create events. */
        UNAUTHORIZED,
        /** An event cannot be edited at or after its start time. */
        EVENT_STARTED,
        /** The event does not accept registrations. */
        EVENT_NOT_OPEN,
        /** No place is available. */
        EVENT_FULL,
        /** A registration already exists for this attendee and event. */
        ALREADY_REGISTERED,
        /** A proposed capacity is smaller than the active registration count. */
        CAPACITY_TOO_SMALL,
        /** A requested lifecycle transition is invalid. */
        INVALID_STATE
    }
    /** Stable category describing this failure. */
    private final Reason reason;

    /**
     * Creates an exception with a machine-readable reason and human-readable detail.
     * @param reason rejection category
     * @param message explanation of the rejected operation
     */
    public RegistrationException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    /**
     * Returns the reason this operation was rejected.
     * @return the reason this operation was rejected
     */
    public Reason getReason() { return reason; }
}
