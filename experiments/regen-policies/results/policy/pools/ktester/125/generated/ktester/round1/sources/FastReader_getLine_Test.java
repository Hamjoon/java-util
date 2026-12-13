package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;
import java.io.Reader;

@ExtendWith(MockitoExtension.class)
class FastReader_getLine_Test {

    private FastReader fastReader;

    private StringReader stringReader;

    /**
     * Helper subclass that exposes the protected {@code movePosition(char)} method.
     */
    private static class ExposedFastReader extends FastReader {

        ExposedFastReader(Reader r, int bufferSize, int pushbackSize) {
            super(r, bufferSize, pushbackSize);
        }

        /**
         * Public wrapper so the test can call the protected method directly.
         */
        public void exposeMovePosition(char ch) {
            super.movePosition(ch);
        }
    }

    /**
     * Creates a fresh FastReader instance before each test. The underlying
     * Reader is a simple {@link StringReader} so no external I/O is performed.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Example content – the concrete test methods can replace this with
        // their own data if needed.
        stringReader = new StringReader("placeholder");
        fastReader = new FastReader(stringReader, 16, 4);
    }

    /**
     * Closes the FastReader (and consequently the wrapped StringReader) after
     * each test to free resources.
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    /**
     * Verify that a newly‑constructed FastReader reports line number 1.
     */
    @Test
    void testInitialLineIsOne() {
        assertEquals(1, fastReader.getLine(), "A newly created FastReader should start on line 1");
    }

    /**
     * Verify that the line counter is incremented when a newline character
     * is read. The test reads a small multi‑line string character‑by‑character
     * and checks the line value after each newline.
     */
    @Test
    void testLineIncrementsAfterNewline() throws IOException {
        // Arrange – a three‑line string
        String content = "first line\nsecond line\nthird line";
        // close the placeholder reader
        fastReader.close();
        stringReader = new StringReader(content);
        fastReader = new FastReader(stringReader, 16, 4);
        // Act & Assert
        int ch;
        // starts at line 1
        int expectedLine = 1;
        while ((ch = fastReader.read()) != -1) {
            if (ch == '\n') {
                // each newline should advance the line count
                expectedLine++;
                assertEquals(expectedLine, fastReader.getLine(), "Line number should increment after reading a newline");
            }
        }
        // After the whole content is consumed, the line count should equal
        // the number of lines in the original string (3).
        assertEquals(3, fastReader.getLine(), "After reading the entire input, the line count should match the total number of lines");
    }

    /**
     * Verify that calling {@code movePosition('\n')} updates the line counter.
     * The test invokes the method three times and checks the line number after
     * each invocation.
     */
    @Test
    void testLineIncrementsViaMovePosition_Newlines() {
        // Use an empty underlying reader – we only care about movePosition().
        ExposedFastReader reader = new ExposedFastReader(new StringReader(""), 16, 4);
        assertEquals(1, reader.getLine(), "Initial line must be 1");
        // First newline → line 2
        reader.exposeMovePosition('\n');
        assertEquals(2, reader.getLine(), "After first newline line should be 2");
        // Second newline → line 3
        reader.exposeMovePosition('\n');
        assertEquals(3, reader.getLine(), "After second newline line should be 3");
        // Third newline → line 4
        reader.exposeMovePosition('\n');
        assertEquals(4, reader.getLine(), "After third newline line should be 4");
    }

    /**
     * Verify that non‑newline characters do **not** affect the line counter.
     * The test calls {@code movePosition} with a variety of characters that are
     * not line terminators and asserts that the line number stays at its
     * initial value.
     */
    @Test
    void testLineUnchangedOnNonNewlineCharacters() {
        ExposedFastReader reader = new ExposedFastReader(new StringReader(""), 16, 4);
        assertEquals(1, reader.getLine(), "Initial line must be 1");
        // Characters that are not line terminators.
        // '\r' alone is not treated as a new line by FastReader
        char[] nonNewlines = { 'a', ' ', '\t', 'Z', '9', '\r' };
        for (char ch : nonNewlines) {
            reader.exposeMovePosition(ch);
            assertEquals(1, reader.getLine(), () -> "Line number should remain 1 after processing character '" + ch + "'");
        }
    }
}
