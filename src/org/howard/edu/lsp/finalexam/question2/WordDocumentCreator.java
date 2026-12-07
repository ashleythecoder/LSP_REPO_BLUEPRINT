package org.howard.edu.lsp.finalexam.question2;

/** Concrete factory-method creator for Word documents. */
public final class WordDocumentCreator extends DocumentCreator {
    /** Creates a Word document factory. */
    public WordDocumentCreator() { }

    /**
     * Creates a fresh Word product without changing the registry count.
     * @return a Word document
     */
    @Override
    public Document createDocument() { return new WordDocument(); }
}
