package org.howard.edu.lsp.finalexam.question2;

/** Represents a Word document product. */
public final class WordDocument implements Document {
    /** Creates a Word document product. */
    public WordDocument() { }

    /**
     * Produces the original Word generation message.
     * @return the exact generation message
     */
    @Override
    public String generate() { return "Generating Word document"; }
}
