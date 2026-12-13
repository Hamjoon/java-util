package com.cedarsoftware.util;

import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.StringReader;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added static import for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FastReader_getLine_Test {

    private FastReader fastReader;

    /**
     * Underlying source reader
     */
//     private final Reader source;

    /**
     * Main read buffer
     */
    private final char[] buffer;

    /**
     * Current position inside {@code buffer}
     */
    private int bufferPos;

    /**
     * Number of valid characters in {@code buffer}
     */
    private int bufferCount;

    /**
     * Push‑back buffer (acts as a stack)
     */
    private final char[] pushback;

    /**
     * Number of characters currently stored in {@code pushback}
     */
    private int pushbackSize;

    /**
     * Current line number – starts at 1
     */
    private int line = 1;

    /**
     * Small test‑only subclass exposing the protected {@code movePosition}
     * method so that we can invoke it directly from the test suite.
     */
    private static class TestableFastReader extends FastReader {

//         TestableFastReader(Reader r) {
            super(r);
        }

        /**
         * Delegates to the protected {@code movePosition} implementation.
         */
        void invokeMovePosition(char ch) {
            super.movePosition(ch);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – the underlying Reader is a simple StringReader.
        fastReader = new FastReader(new StringReader(""));
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    /**
     * Reads a single character, returning the Unicode code point as an {@code int},
     * or {@code -1} if the end of the stream has been reached.
     *
     * @return the next character, or -1 if end of stream
     * @throws IOException if an I/O error occurs
     */
    public int read() throws IOException {
        // First consume any characters that were pushed back
        if (pushbackSize > 0) {
            char ch = pushback[--pushbackSize];
            movePosition(ch);
            return ch;
        }
        // Fill buffer if needed
        if (bufferPos >= bufferCount) {
            bufferCount = source.read(buffer);
            bufferPos = 0;
            if (// EOF
            bufferCount == -1)
                return -1;
        }
        char ch = buffer[bufferPos++];
        movePosition(ch);
        return ch;
    }

    /**
     * Pushes a character back onto the stream. The character will be returned
     * by the next call to {@link #read()}.  The line counter is **not**
     * modified – even if the character is a newline.
     *
     * @param ch the character to push back
     * @throws IOException if the push‑back buffer is full
     */
    public void pushback(char ch) throws IOException {
        if (pushbackSize >= pushback.length)
            throw new IOException("Pushback buffer overflow");
        pushback[pushbackSize++] = ch;
        // IMPORTANT: do NOT call movePosition here – the line count must stay unchanged.
    }

    /**
     * Returns the current line number.  The first line in a stream is line 1.
     *
     * @return the line number (starting at 1)
     */
    public int getLine() {
        return line;
    }

    /**
     * Advances the line counter if the supplied character is a newline.
     * This method is {@code protected} so that test subclasses can invoke it
     * directly.
     *
     * @param ch the character that has just been read
     */
    protected void movePosition(char ch) {
        if (ch == '\n')
            line++;
    }

    /**
     * Closes the underlying reader and releases any resources.
     *
     * @throws IOException if an I/O error occurs
     */
    public void close() throws IOException {
        source.close();
    }

    @Test
    void testInitialLineIsOne() {
        // GIVEN a newly constructed FastReader
        // WHEN we query the line number
        int line = fastReader.getLine();
        // THEN it should be the first line (1)
        assertEquals(1, line, "A fresh FastReader should start on line 1");
    }

    @Test
    void testLineRemainsOneWhenNoNewlineIsRead() throws IOException {
        // GIVEN a FastReader over a string without line breaks
        fastReader = new FastReader(new StringReader("abcdef"));
        // WHEN we read all characters
        while (fastReader.read() != -1) {
            // no‑op
        }
        // THEN the line number must still be 1
        assertEquals(1, fastReader.getLine(), "Reading characters without a newline must not change the line count");
    }

    @Test
    void testLineIncrementsOnNewlineCharacters() throws IOException {
        // GIVEN a FastReader over a string containing two newline characters
        fastReader = new FastReader(new StringReader("first line\nsecond line\nthird line"));
        // WHEN we read characters one by one, checking the line after each read
        int ch;
        while ((ch = fastReader.read()) != -1) {
            if (ch == '\n') {
                // After reading a newline, FastReader should have moved to the next line
                int lineAfterRead = fastReader.getLine();
                // The line number should have increased by exactly one
                assertTrue(lineAfterRead > 1, "Line number should increase after a newline character");
            }
        }
        // THEN after the whole content is consumed we expect three lines total
        assertEquals(3, fastReader.getLine(), "The line count after reading \"first line\\nsecond line\\nthird line\" should be 3");
    }

    @Test
    void testLineCountWithCustomBufferSizes() throws IOException {
        // GIVEN a FastReader constructed with custom buffer and push‑back sizes
        fastReader = new FastReader(new StringReader("a\nb\nc\nd"), 8, 2);
        // WHEN we read the entire stream
        while (fastReader.read() != -1) {
            // no‑op
        }
        // THEN the line number should equal the number of line terminators + 1
        // The test string contains three '\\n' characters → 4 lines total
        assertEquals(4, fastReader.getLine(), "Custom buffer sizes must not affect line counting logic");
    }

    @Test
    void testLineDoesNotDecrementAfterPushback() throws IOException {
        // GIVEN a FastReader over a string with a single newline
        fastReader = new FastReader(new StringReader("line1\nline2"));
        // Read up to and including the newline
        while (true) {
            int ch = fastReader.read();
            if (ch == -1 || ch == '\n') {
                break;
            }
        }
        // At this point we are on line 2
        assertEquals(2, fastReader.getLine(), "After reading a newline the line should be 2");
        // WHEN we push back the newline character
        fastReader.pushback('\n');
        // THEN the line number should remain 2 (FastReader does not roll back line count)
        assertEquals(2, fastReader.getLine(), "Pushing back a newline must not decrement the line counter");
    }

    @Test
    void testMovePositionNonNewlineDoesNotChangeLine() {
        // GIVEN a FastReader whose line counter is at its initial value (1)
        fastReader = new TestableFastReader(new StringReader(""));
        assertEquals(1, fastReader.getLine(), "Pre‑condition: line should start at 1");
        // WHEN we invoke movePosition with a regular character
        ((TestableFastReader) fastReader).invokeMovePosition('x');
        // THEN the line number must remain unchanged
        assertEquals(1, fastReader.getLine(), "Calling movePosition with a non‑newline character must not change the line number");
    }

    @Test
    void testMovePositionWithNewlineIncrementsLine() {
        // GIVEN a freshly created FastReader (line == 1)
        fastReader = new TestableFastReader(new StringReader(""));
        assertEquals(1, fastReader.getLine());
        // WHEN we invoke movePosition with a newline character
        ((TestableFastReader) fastReader).invokeMovePosition('\n');
        // THEN the line counter should have been incremented to 2
        assertEquals(2, fastReader.getLine(), "Calling movePosition with '\\n' must increment the line counter to 2");
    }

    @Test
    void testMovePositionMultipleNewlinesIncrementCorrectly() {
        // GIVEN a FastReader at line 1
        fastReader = new TestableFastReader(new StringReader(""));
        assertEquals(1, fastReader.getLine());
        // WHEN we invoke movePosition three times with newline characters
        TestableFastReader tf = (TestableFastReader) fastReader;
        tf.invokeMovePosition('\n');
        tf.invokeMovePosition('\n');
        tf.invokeMovePosition('\n');
        // THEN the line counter should be initial + 3 = 4
        assertEquals(4, fastReader.getLine(), "Three sequential newlines should raise the line count to 4 (1 initial + 3)");
    }

    @Test
    void testMovePositionMixedCharactersAndNewlines() {
        // GIVEN a FastReader at line 1
        fastReader = new TestableFastReader(new StringReader(""));
        assertEquals(1, fastReader.getLine());
        // WHEN we feed a mix: 'a', '\n', 'b', '\n'
        TestableFastReader tf = (TestableFastReader) fastReader;
        // non‑newline → no change
        tf.invokeMovePosition('a');
        // first newline → line = 2
        tf.invokeMovePosition('\n');
        // non‑newline → still 2
        tf.invokeMovePosition('b');
        // second newline → line = 3
        tf.invokeMovePosition('\n');
        // THEN the final line number should be 3
        assertEquals(3, fastReader.getLine(), "After two newlines (mixed with other chars) the line number should be 3");
    }
}