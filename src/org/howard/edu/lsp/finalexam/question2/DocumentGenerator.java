package org.howard.edu.lsp.finalexam.question2;

/** Uses a document creator and records successful generation in the singleton. */
public final class DocumentGenerator {
    /** Polymorphic collaborator responsible for constructing products. */
    private final DocumentCreator creator;
    /** Every generator holds the same application-wide registry. */
    private final DocumentRegistry registry;

    /**
     * Creates a generator for the supplied creator.
     * @param creator factory-method creator for the requested format
     * @throws IllegalArgumentException if the creator is null
     */
    public DocumentGenerator(DocumentCreator creator) {
        if (creator == null) throw new IllegalArgumentException("Document creator is required");
        this.creator = creator;
        registry = DocumentRegistry.getInstance();
    }

    /**
     * Creates and generates a document, then increments the count exactly once.
     * If creation or generation fails, the count is unchanged.
     * @return the document's generation message
     * @throws IllegalStateException if the creator or document returns null
     */
    public String generate() {
        Document document = creator.createDocument();
        if (document == null) throw new IllegalStateException("Creator returned no document");
        String result = document.generate();
        if (result == null) throw new IllegalStateException("Document returned no message");
        registry.recordDocument();
        return result;
    }

    /**
     * Reads the same count visible through all other generators.
     * @return application-wide number of successful generations
     */
    public int getDocumentCount() { return registry.getDocumentCount(); }
}
