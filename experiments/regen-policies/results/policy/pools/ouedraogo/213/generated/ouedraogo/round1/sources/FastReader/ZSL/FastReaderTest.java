package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

/**
 * Comprehensive JUnit4 tests for {@link FastReader}.
 */
public class FastReaderTest {

    /**
     * Subclass that exposes the protected {@code movePosition} method for testing.
     */
    private static class TestableFastReader extends FastReader {
        public TestableFastReader(Reader in, int bufferSize, int pushbackSize) {
            super(in, bufferSize, pushbackSize);
        }

        public void exposeMovePosition(char ch) {
            super.movePosition(ch);
        }
    }

    @Test
    public void testConstructorValidation() {
        try {
            new FastReader(new StringReader("test"), 0, 1);
            fail("Expected IllegalArgumentException for bufferSize <= 0");
        } catch (IllegalArgumentException e) {
            // expected
        }

        try {
            new FastReader(new StringReader("test"), 10, -1);
            fail("Expected IllegalArgumentException for negative pushbackBufferSize");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testSingleCharReadAndLineColTracking() throws IOException {
        String data = "ab\ncde\nf";
        FastReader fr = new FastReader(new StringReader(data), 4, 2); // small buffer to force multiple fills

        // read 'a'
        assertEquals('a', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read 'b'
        assertEquals('b', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(2, fr.getCol());

        // read '\n'
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());   // line incremented
        assertEquals(0, fr.getCol());    // column reset

        // read 'c'
        assertEquals('c', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        // read 'd'
        assertEquals('d', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(2, fr.getCol());

        // read 'e'
        assertEquals('e', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(3, fr.getCol());

        // read second '\n'
        assertEquals('\n', fr.read());
        assertEquals(3, fr.getLine());
        assertEquals(0, fr.getCol());

        // read 'f'
        assertEquals('f', fr.read());
        assertEquals(3, fr.getLine());
        assertEquals(1, fr.getCol());

        // EOF
        assertEquals(-1, fr.read());
    }

    @Test
    public void testPushbackAndLineColReversion() throws IOException {
        String data = "x\n";
        FastReader fr = new FastReader(new StringReader(data), 8, 4);

        // read 'x'
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read '\n' – line becomes 2, col 0
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // pushback newline
        fr.pushback('\n');
        assertEquals(1, fr.getLine()); // line decremented
        assertEquals(0, fr.getCol());  // col unchanged (still 0)

        // pushback 'x'
        fr.pushback('x');
        assertEquals(1, fr.getLine()); // line unchanged
        assertEquals(-1, fr.getCol()); // col decremented from 1 to 0 then to -1 (as per implementation)

        // read back the characters in LIFO order
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());
    }

    @Test
    public void testPushbackOverflow() throws IOException {
        FastReader fr = new FastReader(new StringReader("abc"), 8, 2);
        // Fill the pushback buffer completely (pushbackPosition starts at size)
        fr.pushback('1');
        fr.pushback('2');
        try {
            fr.pushback('3');
            fail("Expected IOException due to pushback buffer overflow");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("Pushback buffer overflow"));
        }
    }

    @Test
    public void testReadIntoArrayWithPushbackFirst() throws IOException {
        String data = "12345";
        FastReader fr = new FastReader(new StringReader(data), 4, 3);
        // push back two characters
        fr.pushback('X');
        fr.pushback('Y'); // pushback buffer now contains ['Y','X'] (Y will be read first)

        char[] buf = new char[6];
        int read = fr.read(buf, 0, 6);
        assertEquals(6, read);
        // Expected order: Y, X, then the original stream "12345"
        assertArrayEquals(new char[]{'Y', 'X', '1', '2', '3', '4'}, buf);
        // The underlying stream still has '5' left
        assertEquals('5', fr.read());
    }

    @Test
    public void testReadIntoArrayEofBehavior() throws IOException {
        FastReader fr = new FastReader(new StringReader(""), 8, 2);
        char[] buf = new char[5];
        int read = fr.read(buf, 0, 5);
        assertEquals(-1, read); // no data at all => -1

        // Now test a partial read where some chars are available then EOF
        FastReader fr2 = new FastReader(new StringReader("AB"), 4, 2);
        char[] buf2 = new char[5];
        int read2 = fr2.read(buf2, 0, 5);
        assertEquals(2, read2);
        assertArrayEquals(new char[]{'A', 'B', 0, 0, 0}, buf2);
        // Subsequent read should return -1
        assertEquals(-1, fr2.read(buf2, 0, 5));
    }

    @Test
    public void testCloseAndSubsequentRead() throws IOException {
        FastReader fr = new FastReader(new StringReader("hello"));
        fr.close();
        try {
            fr.read();
            fail("Expected IOException after closing FastReader");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("FastReader stream is closed"));
        }

        try {
            fr.read(new char[1], 0, 1);
            fail("Expected IOException after closing FastReader");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("FastReader stream is closed"));
        }
    }

    @Test
    public void testGetLastSnippet() throws IOException {
        // We'll use a small buffer to verify that snippet only contains characters up to current position.
        FastReader fr = new FastReader(new StringReader("abcdef"), 4, 2);
        // Read first three characters
        assertEquals('a', fr.read());
        assertEquals('b', fr.read());
        assertEquals('c', fr.read());

        // At this point, position should be 3 within the internal buffer
        String snippet = fr.getLastSnippet();
        assertEquals("abc", snippet);

        // Read two more characters (causing a refill because buffer size is 4)
        assertEquals('d', fr.read());
        assertEquals('e', fr.read());

        // Now the internal buffer has been refilled; position points to 2 of the new buffer ("e" was at index 1)
        // The snippet should reflect the current buffer contents up to the position (which will be "de")
        String snippet2 = fr.getLastSnippet();
        assertEquals("de", snippet2);
    }

    @Test
    public void testProtectedMovePositionViaSubclass() throws IOException {
        TestableFastReader fr = new TestableFastReader(new StringReader(""), 8, 2);
        // Initial state
        assertEquals(1, fr.getLine()); // default line is 1
        assertEquals(0, fr.getCol());

        // Simulate reading a normal character
        fr.exposeMovePosition('a');
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // Simulate reading a newline
        fr.exposeMovePosition('\n');
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());
    }
}
