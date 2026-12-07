package org.howard.edu.lsp.finalexam.question2;

/** Product abstraction for a document represented by a generation message. */
public interface Document {
    /**
     * Generates the document's message without writing a physical file.
     * @return generation message
     */
    String generate();
}
