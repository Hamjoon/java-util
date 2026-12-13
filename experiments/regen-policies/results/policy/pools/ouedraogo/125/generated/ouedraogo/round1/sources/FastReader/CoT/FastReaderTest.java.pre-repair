package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

/**
 * JUnit 4 test suite for {@link FastReader}.
 *
 * The tests are organised in three sections:
 * 1.  Public method signatures (documented in comments).
 * 2.  Basic functional tests – one simple test for each public method.
 * 3.  Edge‑case / exception tests – covering invalid arguments, buffer over‑flows,
 *     EOF handling, and behaviour after {@code close()}.
 *
 * The test file starts with the marker {@code ###Test START##} and ends with
 * {@code ###Test END##} as required.
 */
public class FastReaderTest {

    /* -------------------------------------------------------------
     * 1.  PUBLIC METHOD SIGNATURES (extracted from FastReader)
     * -------------------------------------------------------------
     *
     * public FastReader(Reader in, int bufferSize, int pushbackBufferSize)
     * public void pushback(char ch) throws IOException
     * protected void movePosition(char ch)                // not tested directly (used internally)
     * public int read() throws IOException
     * public int read(char[] cbuf, int off, int len) throws IOException
     * public void close() throws IOException
     * public int getLine()
     * public int getCol()
     * public String getLastSnippet()
     *
     */

    /* -------------------------------------------------------------
     * 2.  BASIC FUNCTIONAL TESTS
     * ------------------------------------------------------------- */

    @Test
    public void testReadSingleCharactersAndPositionTracking() throws IOException {
        String data = "a\nb";
        FastReader fr = new FastReader(new StringReader(data), 4, 2);

        // read 'a'
        assertEquals('a', fr.read());
        assertEquals(1, fr.getLine());   // still line 1
        assertEquals(1, fr.getCol());    // column after first char

        // read '\n'
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());   // line incremented
        assertEquals(0, fr.getCol());    // column reset

        // read 'b'
        assertEquals('b', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    @Test
    public void testReadReturnsMinusOneAtEof() throws IOException {
        FastReader fr = new FastReader(new StringReader("x"), 2, 2);
        assertEquals('x', fr.read());
        assertEquals(-1, fr.read()); // EOF
        assertEquals(-1, fr.read()); // subsequent calls stay at EOF
    }

    @Test
    public void testPushbackAndSubsequentRead() throws IOException {
        FastReader fr = new FastReader(new StringReader("AB"), 2, 2);
        assertEquals('A', fr.read());
        fr.pushback('Z');               // push back a character
        assertEquals(1, fr.getLine());  // line unchanged (no newline)
        assertEquals(0, fr.getCol());   // column decremented by pushback

        // the next read should return the pushed‑back character
        assertEquals('Z', fr.read());
        // then continue with the original stream
        assertEquals('B', fr.read());
    }

    @Test
    public void testReadIntoCharArrayWithoutPushback() throws IOException {
        String source = "hello world";
        FastReader fr = new FastReader(new StringReader(source), 5, 2);
        char[] buf = new char[5];
        int n = fr.read(buf, 0, buf.length);
        assertEquals(5, n);
        assertArrayEquals("hello".toCharArray(), buf);
        assertEquals(1, fr.getLine());
        assertEquals(5, fr.getCol());
    }

    @Test
    public void testReadIntoCharArrayWithPushback() throws IOException {
        FastReader fr = new FastReader(new StringReader("XYZ"), 2, 3);
        fr.pushback('p');
        fr.pushback('q');

        char[] buf = new char[4];
        int n = fr.read(buf, 0, 4);
        assertEquals(4, n);
        // order: first the two push‑back chars, then the next two from the underlying reader
        assertArrayEquals(new char[]{'q', 'p', 'X', 'Y'}, buf);
    }

    @Test
    public void testGetLastSnippet() throws IOException {
        FastReader fr = new FastReader(new StringReader("abcde"), 10, 2);
        fr.read(); // 'a'
        fr.read(); // 'b'
        // At this point the internal buffer position is 2, so getLastSnippet should return "ab"
        assertEquals("ab", fr.getLastSnippet());
    }

    @Test
    public void testCloseAndSubsequentRead() throws IOException {
        FastReader fr = new FastReader(new StringReader("data"), 4, 2);
        fr.close();
        try {
            fr.read();
            fail("Expected IOException after close()");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastReader stream is closed"));
        }
    }

    /* -------------------------------------------------------------
     * 3.  EDGE‑CASE / EXCEPTION TESTS
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidBufferSizeZero() {
        new FastReader(new StringReader(""), 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidBufferSizeNegative() {
        new FastReader(new StringReader(""), -5, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidPushbackSizeNegative() {
        new FastReader(new StringReader(""), 5, -1);
    }

    @Test
    public void testPushbackBufferOverflow() throws IOException {
        FastReader fr = new FastReader(new StringReader(""), 4, 2);
        // Fill the pushback buffer completely
        fr.pushback('a');
        fr.pushback('b');
        // Next pushback should overflow
        try {
            fr.pushback('c');
            fail("Expected IOException due to pushback buffer overflow");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("Pushback buffer overflow"));
        }
    }

    @Test
    public void testReadCharArrayZeroLength() throws IOException {
        FastReader fr = new FastReader(new StringReader("any"), 4, 2);
        char[] buf = new char[10];
        int n = fr.read(buf, 0, 0);
        assertEquals(0, n);
        // Ensure the stream position has not moved
        assertEquals('a', fr.read()); // first character still available
    }

    @Test
    public void testReadCharArrayWhenUnderlyingReaderEndsEarly() throws IOException {
        FastReader fr = new FastReader(new StringReader("12"), 5, 2);
        char[] buf = new char[5];
        int n = fr.read(buf, 0, 5);
        // Only two characters are available, so n should be 2
        assertEquals(2, n);
        assertArrayEquals(new char[]{'1', '2', '\0', '\0', '\0'}, buf);
    }

    @Test
    public void testLineAndColumnAfterMultipleNewlines() throws IOException {
        String data = "line1\nline2\n\nline4";
        FastReader fr = new FastReader(new StringReader(data), 8, 2);
        int ch;
        while ((ch = fr.read()) != -1) {
            // just consume
        }
        // There are 4 newline characters, so line should be 5 (starting at 1)
        assertEquals(5, fr.getLine());
        // After the last character ('4'), column should be 5 (characters in "line4")
        assertEquals(5, fr.getCol());
    }

    @Test
    public void testPushbackAdjustsLineAndColumnCorrectly() throws IOException {
        String data = "a\nb";
        FastReader fr = new FastReader(new StringReader(data), 4, 2);
        assertEquals('a', fr.read()); // line 1, col 1
        assertEquals('\n', fr.read()); // line 2, col 0
        assertEquals('b', fr.read()); // line 2, col 1

        // push back 'b' (non‑newline)
        fr.pushback('b');
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol()); // column decremented

        // push back newline
        fr.pushback('\n');
        assertEquals(1, fr.getLine()); // line decremented
        assertEquals(-1, fr.getCol()); // column decremented (col was 0, now -1)
    }

    @Test
    public void testReadAfterExhaustingPushbackAndMainBuffer() throws IOException {
        FastReader fr = new FastReader(new StringReader("X"), 1, 1);
        // Read the only character
        assertEquals('X', fr.read());
        // Push it back
        fr.pushback('X');
        // Read again – should get the pushed back char
        assertEquals('X', fr.read());
        // Next read should be EOF
        assertEquals(-1, fr.read());
    }
}
