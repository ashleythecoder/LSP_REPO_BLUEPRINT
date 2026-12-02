package org.howard.edu.lsp.project;

/** Immutable attendee snapshot; changes are coordinated by RegistrationService. */
public final class Attendee {
    /** Unique record identifier. */
    private final String id;
    /** Attendee first name. */
    private final String firstName;
    /** Attendee last name. */
    private final String lastName;
    /** Attendee email address. */
    private final String email;

    /**
     * Creates a snapshot from values validated by the service.
     * @param id unique attendee identifier
     * @param firstName first name
     * @param lastName last name
     * @param email email address
     */
    Attendee(String id, String firstName, String lastName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    /**
     * Returns unique attendee identifier.
     * @return unique attendee identifier
     */
    public String getId() { return id; }

    /**
     * Returns first name.
     * @return first name
     */
    public String getFirstName() { return firstName; }

    /**
     * Returns last name.
     * @return last name
     */
    public String getLastName() { return lastName; }

    /**
     * Returns email address.
     * @return email address
     */
    public String getEmail() { return email; }
}
