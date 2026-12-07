package org.howard.edu.lsp.finalexam.question2; 
import org.junit.jupiter.api.Test; 
import static org.junit.jupiter.api.Assertions.*; 
  
/** Required tests for factory products and the singleton count. */
public class DocumentGeneratorTest {
    /** Creates the test fixture. */
    public DocumentGeneratorTest() { } 
    /** Verifies generating PDF produces the expected message. */ 
    @Test void testPDFGeneration() { 
        DocumentGenerator generator = new DocumentGenerator(new PDFDocumentCreator());
        String result = generator.generate(); 
        assertEquals("Generating PDF document", result); 
    } 
    /** Verifies generating Word produces the expected message. */ 
    @Test void testWordGeneration() { 
        DocumentGenerator generator = new DocumentGenerator(new WordDocumentCreator());
        String result = generator.generate(); 
        assertEquals("Generating Word document", result); 
    } 
    /** Verifies generating Text produces the expected message. */ 
    @Test void testTextGeneration() { 
        DocumentGenerator generator = new DocumentGenerator(new TextDocumentCreator());
        String result = generator.generate(); 
        assertEquals("Generating Text document", result); 
    } 
    /** Verifies repeated requests for the registry return the same object. */ 
    @Test void testSharedRegistryIdentity() { 
        DocumentRegistry registry1 = DocumentRegistry.getInstance();
        DocumentRegistry registry2 = DocumentRegistry.getInstance(); 
        assertNotNull(registry1); 
        assertSame(registry1, registry2); 
    } 
    /** Verifies three documents through different generators increment 
     * the shared count by exactly three. Do not assume initial count zero. */ 
    @Test void testApplicationWideDocumentCount() { 
        DocumentGenerator generator1 = new DocumentGenerator(new PDFDocumentCreator());
        DocumentGenerator generator2 = new DocumentGenerator(new WordDocumentCreator());
        DocumentGenerator generator3 = new DocumentGenerator(new TextDocumentCreator());
        int initialCount = DocumentRegistry.getInstance().getDocumentCount();
        assertEquals("Generating PDF document", generator1.generate());
        assertEquals("Generating Word document", generator2.generate());
        assertEquals("Generating Text document", generator3.generate());
        int finalCount = DocumentRegistry.getInstance().getDocumentCount();
        assertEquals(finalCount, generator1.getDocumentCount());
        assertEquals(finalCount, generator2.getDocumentCount());
        assertEquals(finalCount, generator3.getDocumentCount()); 
        assertEquals(3, finalCount - initialCount); 
    } 
}
