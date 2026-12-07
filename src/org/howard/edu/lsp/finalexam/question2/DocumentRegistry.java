package org.howard.edu.lsp.finalexam.question2;

/** Singleton maintaining the application's shared successful-generation count. */
public final class DocumentRegistry {
    /** Eager initialization creates exactly one registry for this application. */
    private static final DocumentRegistry INSTANCE = new DocumentRegistry();
    /** Count of successful document generations. */
    private int documentCount;

    /** Prevents application code from constructing additional registries. */
    private DocumentRegistry() { }

    /**
     * Returns the shared registry.
     * @return the application's only registry instance
     */
    public static DocumentRegistry getInstance() { return INSTANCE; }

    /** Records one successfully generated document. */
    public synchronized void recordDocument() { documentCount++; }

    /**
     * Reads the shared count.
     * @return number of successful generations recorded
     */
    public synchronized int getDocumentCount() { return documentCount; }
}
