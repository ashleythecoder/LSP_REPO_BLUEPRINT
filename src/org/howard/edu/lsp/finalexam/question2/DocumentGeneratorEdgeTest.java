package org.howard.edu.lsp.finalexam.question2;

import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Additional checks that failed generation cannot corrupt the shared count. */
public class DocumentGeneratorEdgeTest {
    /** Creates the test fixture. */
    public DocumentGeneratorEdgeTest() { }

    /** A creation exception propagates without recording a successful document. */
    @Test
    void failedCreationDoesNotIncrementCount() {
        DocumentGenerator generator = new DocumentGenerator(new DocumentCreator() {
            /** @return never returns; simulates a creator failure */
            @Override public Document createDocument() { throw new IllegalStateException("Creation failed"); }
        });
        int before = generator.getDocumentCount();
        IllegalStateException error = assertThrows(IllegalStateException.class, generator::generate);
        assertEquals("Creation failed", error.getMessage());
        assertEquals(before, generator.getDocumentCount());
    }

    /** A product failure propagates before the registry is updated. */
    @Test
    void failedProductGenerationDoesNotIncrementCount() {
        DocumentGenerator generator = new DocumentGenerator(new DocumentCreator() {
            /** @return a product that throws when asked to generate */
            @Override public Document createDocument() {
                return () -> { throw new IllegalStateException("Generation failed"); };
            }
        });
        int before = generator.getDocumentCount();
        assertEquals("Generation failed", assertThrows(IllegalStateException.class, generator::generate).getMessage());
        assertEquals(before, DocumentRegistry.getInstance().getDocumentCount());
    }

    /** Invalid collaborators cannot count as successful generations. */
    @Test
    void rejectsMissingCreatorProductAndMessage() {
        int before = DocumentRegistry.getInstance().getDocumentCount();
        assertThrows(IllegalArgumentException.class, () -> new DocumentGenerator(null));
        DocumentGenerator noProduct = new DocumentGenerator(new DocumentCreator() {
            /** @return null to simulate an invalid creator */
            @Override public Document createDocument() { return null; }
        });
        DocumentGenerator noMessage = new DocumentGenerator(new DocumentCreator() {
            /** @return a product that cannot produce a message */
            @Override public Document createDocument() { return () -> null; }
        });
        assertThrows(IllegalStateException.class, noProduct::generate);
        assertThrows(IllegalStateException.class, noMessage::generate);
        assertEquals(before, DocumentRegistry.getInstance().getDocumentCount());
    }

    /** Repeated calls through one generator count once each and remain globally visible. */
    @Test
    void repeatedGenerationUsesSharedCount() {
        DocumentGenerator first = new DocumentGenerator(new PDFDocumentCreator());
        DocumentGenerator second = new DocumentGenerator(new TextDocumentCreator());
        int before = first.getDocumentCount();
        assertEquals("Generating PDF document", first.generate());
        assertEquals(before + 1, second.getDocumentCount());
        assertEquals("Generating PDF document", first.generate());
        assertEquals(before + 2, first.getDocumentCount());
        assertEquals(before + 2, second.getDocumentCount());
    }

    /** The factory method creates products without modifying the generation counter. */
    @Test
    void creatorsProduceCorrectIndependentProducts() {
        int before = DocumentRegistry.getInstance().getDocumentCount();
        DocumentCreator creator = new PDFDocumentCreator();
        assertTrue(creator.createDocument() instanceof PDFDocument);
        assertNotSame(creator.createDocument(), creator.createDocument());
        assertTrue(new WordDocumentCreator().createDocument() instanceof WordDocument);
        assertTrue(new TextDocumentCreator().createDocument() instanceof TextDocument);
        assertEquals(before, DocumentRegistry.getInstance().getDocumentCount());
    }

    /** Registry construction is inaccessible to ordinary application code. */
    @Test
    void registryConstructorIsPrivate() {
        assertEquals(1, DocumentRegistry.class.getDeclaredConstructors().length);
        assertTrue(Modifier.isPrivate(DocumentRegistry.class.getDeclaredConstructors()[0].getModifiers()));
        assertSame(DocumentRegistry.getInstance(), DocumentRegistry.getInstance());
    }
}
