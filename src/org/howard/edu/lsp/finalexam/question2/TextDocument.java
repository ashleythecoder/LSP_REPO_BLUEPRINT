package org.howard.edu.lsp.finalexam.question2;

/** Represents a Text document product. */
public final class TextDocument implements Document {
    /** Creates a Text document product. */
    public TextDocument() { }

    /**
     * Produces the original Text generation message.
     * @return the exact generation message
     */
    @Override
    public String generate() { return "Generating Text document"; }
}
