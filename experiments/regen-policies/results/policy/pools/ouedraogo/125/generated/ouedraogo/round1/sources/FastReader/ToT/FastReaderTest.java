package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringReader;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastReader}.
 *
 * The tests are written from the perspective of three “experts” each
 * contributing one test per public method, then iterating to cover edge
 * cases, error handling and state verification.
 */
public class FastReaderTest {

    /** Helper to create a FastReader with small buffers for easier testing. */
    private FastReader createFastReader(String data, int bufferSize, int pushbackSize) {
        return new FastReader(new StringReader(data), bufferSize, pushbackSize);
    }

    /* --------------------------------------------------------------------- */
    /* Constructor validation (expert 1)                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConstructorInvalidArguments() {
        // bufferSize <= 0
        try {
            new FastReader(new StringReader("abc"), 0, 1);
            fail("Expected IllegalArgumentException for bufferSize <= 0");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // pushbackBufferSize < 0
        try {
            new FastReader(new StringReader("abc"), 10, -1);
            fail("Expected IllegalArgumentException for negative pushbackBufferSize");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- */
    /* read() – basic functionality and line/column tracking (expert 2)    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testReadSingleCharAndLineColTracking() throws IOException {
        FastReader fr = createFastReader("a\nb", 4, 2);

        // read 'a'
        int ch1 = fr.read();
        assertEquals('a', ch1);
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read newline
        int ch2 = fr.read();
        assertEquals('\n', ch2);
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // read 'b'
        int ch3 = fr.read();
        assertEquals('b', ch3);
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        // EOF
        int ch4 = fr.read();
        assertEquals(-1, ch4);
    }

    /* --------------------------------------------------------------------- */
    /* pushback() – normal use and newline handling (expert 3)              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPushbackAndRead() throws IOException {
        FastReader fr = createFastReader("XY", 2, 3);

        // read two characters to advance line/col
        assertEquals('X', fr.read()); // line=1 col=1
        assertEquals('Y', fr.read()); // line=1 col=2

        // push back a normal character
        fr.pushback('Y');
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol()); // col decremented

        // push back a newline character and verify line decrement
        fr.pushback('\n'); // line goes back to 0 (initial line is 1)
        assertEquals(0, fr.getLine());
        assertEquals(0, fr.getCol()); // col also decremented

        // reading should now return the newline then 'Y'
        assertEquals('\n', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('Y', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    @Test
    public void testPushbackOverflow() throws IOException {
        FastReader fr = createFastReader("", 4, 2);
        // fill the pushback buffer completely
        fr.pushback('a');
        fr.pushback('b');
        // third pushback should overflow
        try {
            fr.pushback('c');
            fail("Expected IOException due to pushback buffer overflow");
        } catch (IOException e) {
            assertEquals("Pushback buffer overflow", e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /* read(char[],int,int) – with pushback, offsets and EOF handling       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testReadCharArrayWithPushbackAndBuffer() throws IOException {
        FastReader fr = createFastReader("xyz", 2, 3);

        // push back three characters (order matters: last pushed is read first)
        fr.pushback('c');
        fr.pushback('b');
        fr.pushback('a');

        char[] dest = new char[6];
        int read = fr.read(dest, 1, 5); // leave dest[0] untouched
        assertEquals(5, read);
        // Expected sequence: a b c x y
        assertArrayEquals(new char[]{0, 'a', 'b', 'c', 'x', 'y'}, dest);
        // Verify line/col after reads (no newlines, so line stays 1)
        assertEquals(1, fr.getLine());
        assertEquals(5, fr.getCol()); // 5 characters read

        // Read remaining 'z'
        int last = fr.read();
        assertEquals('z', last);
        assertEquals(6, fr.getCol());
    }

    @Test
    public void testReadCharArrayEOF() throws IOException {
        FastReader fr = createFastReader("12", 2, 1);
        char[] buf = new char[4];
        int n1 = fr.read(buf, 0, 2);
        assertEquals(2, n1);
        assertArrayEquals(new char[]{'1', '2', 0, 0}, buf);

        // next read should signal EOF
        int n2 = fr.read(buf, 0, 2);
        assertEquals(-1, n2);
    }

    /* --------------------------------------------------------------------- */
    /* close() – ensure subsequent reads fail (expert 1)                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCloseAndReadAfterClose() throws IOException {
        FastReader fr = createFastReader("abc", 2, 1);
        assertEquals('a', fr.read());

        fr.close();

        try {
            fr.read();
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastReader stream is closed.", e.getMessage());
        }

        // also test read(char[],..) after close
        try {
            fr.read(new char[1], 0, 1);
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastReader stream is closed.", e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /* getLastSnippet – verify it reflects characters already buffered      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetLastSnippet() throws IOException {
        // bufferSize = 4, pushback = 2
        FastReader fr = createFastReader("hello world", 4, 2);

        // read first three characters ('h','e','l')
        assertEquals('h', fr.read());
        assertEquals('e', fr.read());
        assertEquals('l', fr.read());

        // getLastSnippet should return the characters currently in the internal buffer
        // up to the current position (which will be 3 because we haven't filled again)
        String snippet = fr.getLastSnippet();
        assertEquals("hel", snippet);

        // Fill the buffer by reading more characters to force a refill
        for (int i = 0; i < 5; i++) {
            fr.read(); // consume 'l','o',' ','w','o'
        }

        // After refill, position points inside the new buffer; getLastSnippet should reflect
        // characters from the start of the new buffer up to the current position.
        snippet = fr.getLastSnippet();
        // The buffer now contains characters starting at position after the previous refill.
        // Since we cannot directly know the internal buffer content, we assert that the snippet
        // starts with the next character in the source string after what we've already read.
        assertTrue(snippet.startsWith("r"));
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity checks for line/col after mixed operations          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMixedOperationsLineCol() throws IOException {
        FastReader fr = createFastReader("a\nb\nc", 3, 2);

        // read 'a' and newline
        fr.read(); // 'a'
        fr.read(); // '\n' -> line 2 col 0
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // push back newline (should decrement line back to 1)
        fr.pushback('\n');
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        // read again (newline) and then 'b'
        fr.read(); // newline
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        fr.read(); // 'b'
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        // push back 'b' and newline
        fr.pushback('b');
        fr.pushback('\n');
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        // read them back
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('b', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());
    }
}
