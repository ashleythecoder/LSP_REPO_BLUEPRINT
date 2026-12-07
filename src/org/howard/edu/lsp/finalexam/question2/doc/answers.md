# Question 2 — Design explanation

## Part C — Patterns and justification

The implementation uses **Factory Method** and **Singleton**.

### Factory Method

`Document` is the product interface. `PDFDocument`, `WordDocument`, and `TextDocument` implement `generate()` and preserve the three exact generation messages. `DocumentCreator` declares the abstract factory method `createDocument()`. Its subclasses, `PDFDocumentCreator`, `WordDocumentCreator`, and `TextDocumentCreator`, override that method to construct the corresponding concrete products.

`DocumentGenerator` receives a `DocumentCreator` in its constructor. Its `generate()` method calls the polymorphic factory method, then invokes `generate()` on the resulting `Document`. It never checks a document-type string or constructs a concrete document itself. This separates product creation from product use and lets a new creator subclass introduce a new format without modifying an existing creator.

The client API changes to object-based format selection, as permitted by the question. For example, `new DocumentGenerator(new PDFDocumentCreator()).generate()` replaces a string-based PDF request. There is no string dispatcher containing another version of the original conditional chain. Each successful call produces the same message as before; no physical file is written.

### Singleton

`DocumentRegistry` is final, has a private constructor, and stores its sole instance in the private static final `INSTANCE` field. `getInstance()` always returns that object. Ordinary application code cannot invoke the constructor or subclass the class to create another registry. Every `DocumentGenerator` obtains its registry through `DocumentRegistry.getInstance()`, so all generators read the same count rather than maintaining separate counts.

### How they work together

Factory Method chooses the concrete document through polymorphism. After the product successfully returns a nonnull message, `DocumentGenerator.generate()` invokes the singleton's `recordDocument()` exactly once. If product creation or generation throws, or returns null, that statement is not reached. All generators expose the shared total through `getDocumentCount()`.

The responsibilities remain separate: creators construct products, products generate messages, the generator coordinates a successful generation, and the registry stores the application-wide count. The required count test records the actual initial count instead of assuming zero, because the singleton survives between tests in the same JVM. Additional tests check failed creation and generation, repeated generation, and constructor visibility.

## Part D — HTML and CSV

Add `HTMLDocument.java` and `CSVDocument.java`, each implementing `Document.generate()`. Add `HTMLDocumentCreator.java` and `CSVDocumentCreator.java`, each extending `DocumentCreator` and overriding `createDocument()` to return the corresponding new product. Application setup would construct generators using the new creators:

```java
DocumentGenerator htmlGenerator = new DocumentGenerator(new HTMLDocumentCreator());
DocumentGenerator csvGenerator = new DocumentGenerator(new CSVDocumentCreator());
```

No existing document classes, creator implementations, interfaces, or generator methods need modification. `DocumentRegistry` also stays unchanged: both new generators use the same `getInstance()` call and the same successful-generation counting path. Add tests for each new format's agreed-upon message and for the shared count increasing by two across the new generators. Part D does not require these extra formats to be implemented.
