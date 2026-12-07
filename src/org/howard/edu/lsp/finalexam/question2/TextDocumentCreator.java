package org.howard.edu.lsp.finalexam.question2;

/** Concrete factory-method creator for Text documents. */
public final class TextDocumentCreator extends DocumentCreator {
    /** Creates a Text document factory. */
    public TextDocumentCreator() { }

    /**
     * Creates a fresh Text product without changing the registry count.
     * @return a Text document
     */
    @Override
    public Document createDocument() { return new TextDocument(); }
}
