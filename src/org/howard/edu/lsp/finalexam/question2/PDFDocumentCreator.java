package org.howard.edu.lsp.finalexam.question2;

/** Concrete factory-method creator for PDF documents. */
public final class PDFDocumentCreator extends DocumentCreator {
    /** Creates a PDF document factory. */
    public PDFDocumentCreator() { }

    /**
     * Creates a fresh PDF product without changing the registry count.
     * @return a PDF document
     */
    @Override
    public Document createDocument() { return new PDFDocument(); }
}
