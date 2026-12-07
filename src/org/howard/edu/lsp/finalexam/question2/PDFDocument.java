package org.howard.edu.lsp.finalexam.question2;

/** Represents a PDF document product. */
public final class PDFDocument implements Document {
    /** Creates a PDF document product. */
    public PDFDocument() { }

    /**
     * Produces the original PDF generation message.
     * @return the exact generation message
     */
    @Override
    public String generate() { return "Generating PDF document"; }
}
