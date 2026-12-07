package org.howard.edu.lsp.finalexam.question2;

/** Declares the factory method implemented by each document creator. */
public abstract class DocumentCreator {
    /** Initializes a creator subclass. */
    protected DocumentCreator() { }

    /**
     * Creates a product whose concrete class is chosen by the subclass.
     * @return a document ready to generate its message
     */
    public abstract Document createDocument();
}
