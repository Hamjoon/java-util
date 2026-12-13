package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import java.io.StringReader;
import static org.junit.Assert.*;

public class FastReaderTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including constructors) in FastReader
     * ----------------------------------------------------------------------
     * FastReader(Reader in)
     * FastReader(Reader in, int bufferSize, int pushbackBufferSize)
     * void pushback(char ch) throws IOException
     * int read() throws IOException
     * int read(char[] cbuf, int off, int len) throws IOException
     * void close() throws IOException
     * int getLine()
     * int getCol()
     * String getLastSnippet()
     * ---------------------------------------------------------------------- */

    /** Helper to create a FastReader with small buffers for easier testing of edge cases. */
    private FastReader createFastReader(String data, int bufferSize, int pushbackSize) {
        return new FastReader(new StringReader(data), bufferSize, pushbackSize);
    }

    /* ------------------------------ Constructor Tests ------------------------------ */

    @Test
    public void testConstructorValidDefaults() {
        FastReader fr = new FastReader(new StringReader("abc"));
        assertNotNull(fr);
        // default buffer sizes are positive, no exception means success
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidBufferSizeZero() {
        new FastReader(new StringReader("abc"), 0, 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidPushbackNegative() {
        new FastReader(new StringReader("abc"), 10, -1);
    }

    /* ------------------------------ read() Single Char Tests ------------------------------ */

    @Test
    public void testReadSingleCharAndLineColTracking() throws IOException {
        FastReader fr = createFastReader("a\nb", 4, 2);
        // read 'a'
        assertEquals('a', fr.read());
        assertEquals(1, fr.getLine()); // still line 1
        assertEquals(1, fr.getCol());  // col after first char

        // read newline
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine()); // line incremented
        assertEquals(0, fr.getCol());  // col reset

        // read 'b'
        assertEquals('b', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    @Test
    public void testReadReturnsMinusOneAtEof() throws IOException {
        FastReader fr = createFastReader("x", 2, 2);
        assertEquals('x', fr.read());
        assertEquals(-1, fr.read()); // EOF
        assertEquals(-1, fr.read()); // subsequent calls still EOF
    }

    @Test(expected = IOException.class)
    public void testReadAfterCloseThrows() throws IOException {
        FastReader fr = createFastReader("data", 4, 2);
        fr.close();
        fr.read(); // should throw IOException because stream is closed
    }

    /* ------------------------------ pushback() Tests ------------------------------ */

    @Test
    public void testPushbackAndReadRevertsCharacter() throws IOException {
        FastReader fr = createFastReader("AB", 4, 2);
        assertEquals('A', fr.read());
        fr.pushback('A');               // push back the same character
        assertEquals('A', fr.read());   // should read it again
        assertEquals('B', fr.read());   // then continue with next char
    }

    @Test
    public void testPushbackLineAndColumnAdjustment() throws IOException {
        FastReader fr = createFastReader("\n", 4, 2);
        assertEquals('\n', fr.read()); // line becomes 2, col 0
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        fr.pushback('\n'); // should decrement line back to 1
        assertEquals(1, fr.getLine());
        assertEquals(-1, fr.getCol()); // col was 0, decrement makes -1 (as per implementation)
    }

    @Test(expected = IOException.class)
    public void testPushbackOverflowThrows() throws IOException {
        FastReader fr = createFastReader("", 4, 1); // pushback buffer size =1
        // Fill the pushback buffer completely
        fr.pushback('x'); // first pushback succeeds
        // second pushback should overflow
        fr.pushback('y');
    }

    /* ------------------------------ read(char[],int,int) Tests ------------------------------ */

    @Test
    public void testReadIntoArraySimple() throws IOException {
        FastReader fr = createFastReader("hello", 4, 2);
        char[] buf = new char[5];
        int n = fr.read(buf, 0, 5);
        assertEquals(5, n);
        assertArrayEquals("hello".toCharArray(), buf);
        // subsequent read should be EOF
        assertEquals(-1, fr.read(buf, 0, 5));
    }

    @Test
    public void testReadIntoArrayWithOffsetAndLength() throws IOException {
        FastReader fr = createFastReader("abcdef", 3, 2);
        char[] buf = new char[10];
        // leave first 2 chars untouched
        int n = fr.read(buf, 2, 4); // read "abcd" into positions 2-5
        assertEquals(4, n);
        assertEquals('a', buf[2]);
        assertEquals('b', buf[3]);
        assertEquals('c', buf[4]);
        assertEquals('d', buf[5]);
        // remaining buffer should still be default '\0'
        assertEquals('\0', buf[0]);
        assertEquals('\0', buf[1]);
    }

    @Test
    public void testReadArrayZeroLengthReturnsZero() throws IOException {
        FastReader fr = createFastReader("xyz", 4, 2);
        char[] buf = new char[3];
        int n = fr.read(buf, 0, 0);
        assertEquals(0, n);
        // ensure nothing was written
        assertArrayEquals(new char[3], buf);
    }

    @Test
    public void testReadArrayUsesPushbackFirst() throws IOException {
        FastReader fr = createFastReader("12", 4, 2);
        // read first char normally
        assertEquals('1', fr.read());
        // push it back
        fr.pushback('1');

        char[] buf = new char[2];
        int n = fr.read(buf, 0, 2);
        assertEquals(2, n);
        // first char should be the pushed back '1', second should be '2'
        assertEquals('1', buf[0]);
        assertEquals('2', buf[1]);
    }

    /* ------------------------------ getLastSnippet() Tests ------------------------------ */

    @Test
    public void testGetLastSnippetReflectsBufferedData() throws IOException {
        FastReader fr = createFastReader("abcde", 3, 2);
        // read two characters; they are taken from the internal buffer
        assertEquals('a', fr.read());
        assertEquals('b', fr.read());

        // getLastSnippet should contain the characters that have been loaded into the buffer
        // up to the current position (which may include more than just the two read chars
        // because the buffer was filled with up to bufferSize chars)
        String snippet = fr.getLastSnippet();
        // The buffer size is 3, so after the first fill we have "abc" in buf.
        // Position after reading two chars is 2, so snippet should be "ab"
        assertEquals("ab", snippet);
    }

    @Test
    public void testGetLastSnippetAfterEof() throws IOException {
        FastReader fr = createFastReader("z", 2, 2);
        assertEquals('z', fr.read());
        assertEquals(-1, fr.read()); // EOF
        assertEquals("z", fr.getLastSnippet());
    }

    /* ------------------------------ close() Tests ------------------------------ */

    @Test
    public void testCloseIdempotent() throws IOException {
        FastReader fr = createFastReader("data", 4, 2);
        fr.close(); // first close
        // second close should not throw
        fr.close();
    }
}
