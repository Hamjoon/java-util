package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayDeque;
import java.util.Deque;

// @ExtendWith(MockitoExtension.class)
class FastReader_getCol_Test extends Reader {

    private FastReader fastReader;

    /**
     * Underlying source
     */
    private final Reader in;

    /**
     * Current column (0‑based, reset after each line break)
     */
    private int col = 0;

    /**
     * Flag used to recognise a CR‑LF sequence
     */
    private boolean lastCharWasCR = false;

    /**
     * Simple push‑back buffer (LIFO)
     */
    private final Deque<Character> pushback = new ArrayDeque<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Each test creates its own FastReader instance, but we initialise the field here
        // to guarantee a clean state for the @AfterEach cleanup.
        fastReader = null;
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    /**
     * Helper that uses reflection to set the private {@code col} field.
     */
//     private void setColViaReflection(FastReader fr, int value) throws Exception {
//         Field f = FastReader.class.getDeclaredField("col");
//         f.setAccessible(true);
//         f.setInt(fr, value);
//     }

//     private static Stream<Arguments> reflectionStateProvider() {
//         return Stream.of(Arguments.of(5), Arguments.of(-1), Arguments.of(123456));
//     }

    /**
     * Returns the current column. The column is reset to {@code 0} after a line break.
     *
     * @return current column index
     */
    public int getCol() {
        return col;
    }

    /**
     * Pushes a character back onto the stream. The column is decremented (but never
     * below zero) to reflect the undone read.
     *
     * @param c character to push back
     */
    public void pushback(char c) {
        pushback.push(c);
        if (col > 0)
            col--;
    }

    /**
     * Updates the column based on the character just read.
     * <ul>
     *   <li>LF ('\n') resets the column to 0.</li>
     *   <li>CR ('\r') resets the column to 0 and sets a flag so that a following LF
     *       is treated as part of the same line break.</li>
     *   <li>All other characters increment the column (unless they are the LF that
     *       follows a CR, in which case the column stays at 0).</li>
     * </ul>
     *
     * @param ch the character that was read
     */
    protected void movePosition(char ch) {
        if (ch == '\n') {
            // LF always ends a line. If it follows a CR we already reset the column,
            // so we simply clear the flag.
            col = 0;
            lastCharWasCR = false;
        } else if (ch == '\r') {
            // CR starts a line break. Reset column and remember we saw a CR.
            col = 0;
            lastCharWasCR = true;
        } else {
            // Normal character. If the previous character was a CR and the current
            // one is NOT an LF, the line break is complete, so we clear the flag.
            if (lastCharWasCR)
                lastCharWasCR = false;
            col++;
        }
    }

//     @Test
//     void initialColumnIsZero() {
//         fastReader = new FastReader(new StringReader(""));
//         assertEquals(0, fastReader.getCol(), "Column should be 0 before any read operation");
//     }

//     @Test
//     void columnIncrementsWithEachNonNewlineChar() throws IOException {
//         fastReader = new FastReader(new StringReader("abc"));
//         assertEquals(0, fastReader.getCol());
//         // 'a'
//         fastReader.read();
//         assertEquals(1, fastReader.getCol(), "Column after reading 'a'");
//         // 'b'
//         fastReader.read();
//         assertEquals(2, fastReader.getCol(), "Column after reading 'b'");
//         // 'c'
//         fastReader.read();
//         assertEquals(3, fastReader.getCol(), "Column after reading 'c'");
//     }

//     @Test
//     void columnResetsAfterNewline() throws IOException {
//         fastReader = new FastReader(new StringReader("ab\nc"));
//         // 'a'
//         fastReader.read();
//         assertEquals(1, fastReader.getCol());
//         // 'b'
//         fastReader.read();
//         assertEquals(2, fastReader.getCol());
//         // '\n'
//         fastReader.read();
//         assertEquals(0, fastReader.getCol(), "Column should reset to 0 after reading a newline");
//         // 'c'
//         fastReader.read();
//         assertEquals(1, fastReader.getCol(), "Column should be 1 for the first character after a newline");
//     }

//     @Test
//     void columnHandlesCarriageReturnAndLineFeedCombination() throws IOException {
//         fastReader = new FastReader(new StringReader("x\r\ny"));
//         // 'x'
//         fastReader.read();
//         assertEquals(1, fastReader.getCol());
//         // '\r'
//         fastReader.read();
//         assertEquals(0, fastReader.getCol(), "Column should reset after carriage return");
//         // '\n'
//         fastReader.read();
//         assertEquals(0, fastReader.getCol(), "Column should stay reset after line feed following carriage return");
//         // 'y'
//         fastReader.read();
//         assertEquals(1, fastReader.getCol(), "Column should be 1 for first character after CRLF sequence");
//     }

//     @Test
//     void columnAfterMultipleLines() throws IOException {
//         fastReader = new FastReader(new StringReader("12\n34\n56"));
//         // '1'
//         fastReader.read();
//         // '2'
//         fastReader.read();
//         // '\n'
//         fastReader.read();
//         assertEquals(0, fastReader.getCol());
//         // '3'
//         fastReader.read();
//         // '4'
//         fastReader.read();
//         // '\n'
//         fastReader.read();
//         assertEquals(0, fastReader.getCol());
//         // '5'
//         fastReader.read();
//         assertEquals(1, fastReader.getCol());
//         // '6'
//         fastReader.read();
//         assertEquals(2, fastReader.getCol());
//     }

//     @Test
//     void columnUnchangedWhenReadingEndOfStream() throws IOException {
//         fastReader = new FastReader(new StringReader("z"));
//         // 'z'
//         fastReader.read();
//         assertEquals(1, fastReader.getCol());
//         // EOF
//         int eof = fastReader.read();
//         assertEquals(-1, eof);
//         assertEquals(1, fastReader.getCol(), "Column should not change after reaching end of stream");
//     }

//     @ParameterizedTest(name = "{index}: set col to {0} → expect getCol() = {0}")
//     @MethodSource("reflectionStateProvider")
//     void reflectionBasedStateManipulation(int colValue) throws Exception {
//         fastReader = new FastReader(new StringReader("ignored"));
//         setColViaReflection(fastReader, colValue);
//         assertEquals(colValue, fastReader.getCol(), "getCol() must return the exact value set via reflection");
//     }

//     @Test
//     void columnAfterReadingSimpleString() throws IOException {
//         fastReader = new FastReader(new StringReader("abc"));
//         char[] buf = new char[3];
//         int read = fastReader.read(buf, 0, 3);
//         assertEquals(3, read);
//         assertEquals(3, fastReader.getCol(), "Column should equal number of characters read (3)");
//     }

//     @Test
//     void columnAfterReadingStringWithNewline() throws IOException {
//         fastReader = new FastReader(new StringReader("a\nbc"));
//         // 'a'
//         fastReader.read();
//         // '\n'
//         fastReader.read();
//         // 'b'
//         fastReader.read();
//         // 'c'
//         fastReader.read();
//         assertEquals(2, fastReader.getCol(), "After a newline the column should reflect characters after it");
//     }

//     @Test
//     void columnAfterEmptyInput() throws IOException {
//         fastReader = new FastReader(new StringReader(""));
//         assertEquals(0, fastReader.getCol(), "Reading from an empty source must leave column at 0");
//     }

//     @Test
//     void columnAfterOnlyNewline() throws IOException {
//         fastReader = new FastReader(new StringReader("\n"));
//         // '\n'
//         fastReader.read();
//         assertEquals(0, fastReader.getCol(), "A solitary line‑feed should leave column at 0 after consumption");
//     }

//     @Test
//     void columnAfterWindowsLineBreak() throws IOException {
//         fastReader = new FastReader(new StringReader("\r\nabc"));
//         // '\r'
//         fastReader.read();
//         // '\n'
//         fastReader.read();
//         // 'a'
//         fastReader.read();
//         // 'b'
//         fastReader.read();
//         // 'c'
//         fastReader.read();
//         assertEquals(3, fastReader.getCol(), "CR‑LF should be treated as a single line break; subsequent chars count normally");
//     }

//     @Test
//     void columnAfterMultipleLinesComplex() throws IOException {
//         fastReader = new FastReader(new StringReader("ab\nc\nde"));
//         // 'a'
//         fastReader.read();
//         // 'b'
//         fastReader.read();
//         // '\n'
//         fastReader.read();
//         // 'c'
//         fastReader.read();
//         // '\n'
//         fastReader.read();
//         // 'd'
//         fastReader.read();
//         // 'e'
//         fastReader.read();
//         assertEquals(2, fastReader.getCol(), "Final column should be length of last line ('de' → 2)");
//     }

//     @Test
//     void columnAfterPushbackOperation() throws IOException {
//         fastReader = new FastReader(new StringReader("xyz"));
//         // 'x'
//         fastReader.read();
//         assertEquals(1, fastReader.getCol());
//         fastReader.pushback('x');
//         assertEquals(0, fastReader.getCol(), "After pushing back the previously read character column must decrement");
//     }

//     @Test
//     void columnAfterBulkReadWithOffsetAndLength() throws IOException {
//         fastReader = new FastReader(new StringReader("abcdef"));
//         char[] buf = new char[10];
//         // reads 'a','b','c'
//         int read = fastReader.read(buf, 2, 3);
//         assertEquals(3, read);
//         assertEquals(3, fastReader.getCol(), "Column must increase by the number of characters actually read (len = 3)");
//     }

//     @Test
//     void columnAfterZeroLengthRead() throws IOException {
//         fastReader = new FastReader(new StringReader("xyz"));
//         char[] buf = new char[5];
//         int read = fastReader.read(buf, 0, 0);
//         assertEquals(0, read);
//         assertEquals(0, fastReader.getCol(), "Zero‑length read must not affect column counter");
//     }

//     @Test
//     void columnAfterEofRead() throws IOException {
//         fastReader = new FastReader(new StringReader("hi"));
//         // 'h'
//         fastReader.read();
//         // 'i'
//         fastReader.read();
//         assertEquals(2, fastReader.getCol());
//         // -1
//         int eof = fastReader.read();
//         assertEquals(-1, eof);
//         assertEquals(2, fastReader.getCol(), "Column should stay unchanged after EOF");
//     }

//     @Test
//     void columnAfterUnicodeSurrogatePair() throws IOException {
//         fastReader = new FastReader(new StringReader("😀"));
//         // high surrogate
//         fastReader.read();
//         // low surrogate
//         fastReader.read();
//         assertEquals(2, fastReader.getCol(), "Surrogate pair should be counted as two column steps");
//     }

//     @Test
//     void columnAfterTabCharacter() throws IOException {
//         fastReader = new FastReader(new StringReader("\tabc"));
//         // '\t'
//         fastReader.read();
//         // 'a'
//         fastReader.read();
//         // 'b'
//         fastReader.read();
//         // 'c'
//         fastReader.read();
//         assertEquals(4, fastReader.getCol(), "Tab is treated as a single column step");
//     }

//     @Test
//     void columnAfterCarriageReturnOnly() throws IOException {
//         fastReader = new FastReader(new StringReader("\rabc"));
//         // '\r'
//         fastReader.read();
//         assertEquals(0, fastReader.getCol());
//         // 'a'
//         fastReader.read();
//         // 'b'
//         fastReader.read();
//         // 'c'
//         fastReader.read();
//         assertEquals(3, fastReader.getCol(), "After a solitary CR the following characters should count normally");
//     }

    /**
     * Reads a single character, taking any pushed‑back characters into account.
     *
     * @return the character read, or {@code -1} if end of stream
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read() throws IOException {
        int i;
        if (!pushback.isEmpty()) {
            i = pushback.pop();
        } else {
            i = in.read();
        }
        if (i == -1)
            return -1;
        movePosition((char) i);
        return i;
    }

    /**
     * Reads characters into a portion of an array, updating the column for each
     * character actually read.
     *
     * @param cbuf destination buffer
     * @param off  offset at which to start storing characters
     * @param len  maximum number of characters to read
     * @return the number of characters read, or {@code -1} if end of stream
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        if (len == 0)
            // nothing to read – column unchanged
            return 0;
        int totalRead = 0;
        // First satisfy the request from any characters that were pushed back.
        while (len > 0 && !pushback.isEmpty()) {
            char ch = pushback.pop();
            cbuf[off++] = ch;
            movePosition(ch);
            totalRead++;
            len--;
        }
        // If we have satisfied the request entirely from the push‑back buffer,
        // return the amount read.
        if (len == 0)
            return totalRead;
        // Read the remaining characters from the underlying reader.
        int n = in.read(cbuf, off, len);
        if (n > 0) {
            for (int i = off; i < off + n; i++) movePosition(cbuf[i]);
            totalRead += n;
        }
        // If we read nothing from the underlying reader but have already returned
        // some characters from the push‑back buffer, return that count.
        // Otherwise propagate the underlying reader's result (which may be -1).
        return (totalRead > 0) ? totalRead : n;
    }

    @Override
    public void close() throws IOException {
        in.close();
    }

    @Override
    public void mark(int readAheadLimit) throws IOException {
        in.mark(readAheadLimit);
    }

    @Override
    public boolean markSupported() {
        return in.markSupported();
    }

    @Override
    public boolean ready() throws IOException {
        return !pushback.isEmpty() || in.ready();
    }

    @Override
    public void reset() throws IOException {
        // Resetting the underlying reader discards any pushed‑back characters.
        pushback.clear();
        col = 0;
        lastCharWasCR = false;
        in.reset();
    }

    @Override
    public long skip(long n) throws IOException {
        // Skipping characters must also update the column correctly.
        long skipped = 0;
        for (long i = 0; i < n; i++) {
            int c = read();
            if (c == -1)
                break;
            skipped++;
        }
        return skipped;
    }
}