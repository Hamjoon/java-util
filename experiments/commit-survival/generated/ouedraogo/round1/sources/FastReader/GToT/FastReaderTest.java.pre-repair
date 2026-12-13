package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import static org.junit.Assert.*;

public class FastReaderTest {

    /* -------------------------------------------------------------
     * Helper to create a FastReader with reasonable defaults.
     * ------------------------------------------------------------- */
    private FastReader newReader(String data, int bufferSize, int pushbackSize) {
        Reader r = new StringReader(data);
        return new FastReader(r, bufferSize, pushbackSize);
    }

    /* -------------------------------------------------------------
     * 1. Constructor validation
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroBufferSize() {
        new FastReader(new StringReader("abc"), 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativePushbackSize() {
        new FastReader(new StringReader("abc"), 4, -1);
    }

    /* -------------------------------------------------------------
     * 2. Basic single‑character read & line/col tracking
     * ------------------------------------------------------------- */
    @Test
    public void testReadSingleCharAndLineCol() throws IOException {
        FastReader fr = newReader("A\nB", 4, 2);
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        int ch1 = fr.read();
        assertEquals('A', ch1);
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        int nl = fr.read();               // '\n'
        assertEquals('\n', nl);
        assertEquals(2, fr.getLine());   // line incremented
        assertEquals(0, fr.getCol());    // column reset

        int ch2 = fr.read();
        assertEquals('B', ch2);
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    /* -------------------------------------------------------------
     * 3. read() after close should throw IOException
     * ------------------------------------------------------------- */
    @Test(expected = IOException.class)
    public void testReadAfterCloseThrows() throws IOException {
        FastReader fr = newReader("data", 4, 2);
        fr.close();
        fr.read(); // should fail
    }

    /* -------------------------------------------------------------
     * 4. read() returns -1 at EOF and does not change line/col
     * ------------------------------------------------------------- */
    @Test
    public void testReadEOF() throws IOException {
        FastReader fr = newReader("", 4, 2);
        int val = fr.read();
        assertEquals(-1, val);
        assertEquals(1, fr.getLine()); // unchanged
        assertEquals(0, fr.getCol());
    }

    /* -------------------------------------------------------------
     * 5. Pushback normal operation
     * ------------------------------------------------------------- */
    @Test
    public void testPushbackAndRead() throws IOException {
        FastReader fr = newReader("XYZ", 4, 2);
        assertEquals('X', fr.read()); // consume X
        fr.pushback('X');             // push it back
        assertEquals('X', fr.read()); // read again
        assertEquals('Y', fr.read());
        // push back a newline and verify line decrement
        fr.pushback('\n');
        assertEquals('\n', fr.read());
        assertEquals(1, fr.getLine()); // back to original line
    }

    /* -------------------------------------------------------------
     * 6. Pushback buffer overflow throws IOException
     * ------------------------------------------------------------- */
    @Test(expected = IOException.class)
    public void testPushbackOverflow() throws IOException {
        FastReader fr = newReader("abc", 4, 1); // only one slot
        fr.pushback('x'); // first push succeeds
        fr.pushback('y'); // second push should overflow
    }

    /* -------------------------------------------------------------
     * 7. read(char[], off, len) – simple case without pushback
     * ------------------------------------------------------------- */
    @Test
    public void testReadCharArraySimple() throws IOException {
        FastReader fr = newReader("hello", 3, 2);
        char[] buf = new char[5];
        int n = fr.read(buf, 0, 5);
        assertEquals(5, n);
        assertArrayEquals("hello".toCharArray(), buf);
        assertEquals(1, fr.getLine());
        assertEquals(5, fr.getCol());
    }

    /* -------------------------------------------------------------
     * 8. read(char[], off, len) – reading from pushback buffer first
     * ------------------------------------------------------------- */
    @Test
    public void testReadCharArrayWithPushback() throws IOException {
        FastReader fr = newReader("abcde", 4, 3);
        // consume two chars
        assertEquals('a', fr.read());
        assertEquals('b', fr.read());
        // push them back (order matters)
        fr.pushback('b');
        fr.pushback('a');

        char[] dst = new char[4];
        int n = fr.read(dst, 0, 4);
        assertEquals(4, n);
        // first two chars should be the pushback ones, then next two from underlying
        assertArrayEquals(new char[]{'a', 'b', 'c', 'd'}, dst);
    }

    /* -------------------------------------------------------------
     * 9. read(char[], off, len) – zero length request returns 0
     * ------------------------------------------------------------- */
    @Test
    public void testReadCharArrayZeroLength() throws IOException {
        FastReader fr = newReader("data", 4, 2);
        char[] dst = new char[10];
        int n = fr.read(dst, 2, 0);
        assertEquals(0, n);
    }

    /* -------------------------------------------------------------
     * 10. read(char[], off, len) – EOF returns -1 when nothing read
     * ------------------------------------------------------------- */
    @Test
    public void testReadCharArrayEOF() throws IOException {
        FastReader fr = newReader("", 4, 2);
        char[] dst = new char[5];
        int n = fr.read(dst, 0, 5);
        assertEquals(-1, n);
    }

    /* -------------------------------------------------------------
     * 11. getLastSnippet reflects characters read from the main buffer
     * ------------------------------------------------------------- */
    @Test
    public void testGetLastSnippet() throws IOException {
        FastReader fr = newReader("12345", 3, 2);
        // read first three chars (fills buffer then consumes)
        assertEquals('1', fr.read());
        assertEquals('2', fr.read());
        assertEquals('3', fr.read());
        // snippet should contain "123"
        assertEquals("123", fr.getLastSnippet());

        // read next two chars (causes a second fill)
        assertEquals('4', fr.read());
        assertEquals('5', fr.read());
        // snippet now contains the characters currently in the buffer up to position
        // after the second fill, buffer holds "45", position is 2, so snippet = "45"
        assertEquals("45", fr.getLastSnippet());
    }

    /* -------------------------------------------------------------
     * 12. getLine/getCol after pushback of newline and normal char
     * ------------------------------------------------------------- */
    @Test
    public void testLineColAfterPushbackOfNewlineAndChar() throws IOException {
        FastReader fr = newReader("A\nB", 4, 2);
        assertEquals('A', fr.read());   // line 1 col 1
        assertEquals('\n', fr.read());  // line 2 col 0
        assertEquals('B', fr.read());   // line 2 col 1

        // push back 'B' (non‑newline)
        fr.pushback('B');
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol()); // col decremented from 1 to 0

        // push back newline
        fr.pushback('\n');
        assertEquals(1, fr.getLine()); // line decremented
        assertEquals(-1, fr.getCol()); // col decremented (was 0, now -1)
    }

    /* -------------------------------------------------------------
     * 13. Close idempotence – calling close twice does not throw
     * ------------------------------------------------------------- */
    @Test
    public void testCloseIdempotent() throws IOException {
        FastReader fr = newReader("test", 4, 2);
        fr.close(); // first close
        fr.close(); // second close – should be harmless
    }
}
