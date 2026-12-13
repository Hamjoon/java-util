package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastReader}.
 * The tests cover:
 * <ul>
 *   <li>Constructor argument validation.</li>
 *   <li>Single‑character reading, buffer refilling and line/column tracking.</li>
 *   <li>Push‑back handling, including overflow and line/column correction.</li>
 *   <li>Bulk reading into a char array.</li>
 *   <li>Closing the reader and subsequent error handling.</li>
 *   <li>Utility methods {@code getLine()}, {@code getCol()} and {@code getLastSnippet()}.</li>
 * </ul>
 */
public class FastReaderTest {

    /** Helper subclass to expose the protected {@code movePosition} method for direct testing. */
    private static class ExposedFastReader extends FastReader {
        ExposedFastReader(Reader in, int bufferSize, int pushbackSize) {
            super(in, bufferSize, pushbackSize);
        }
        void callMovePosition(char ch) {
            super.movePosition(ch);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidBufferSize() {
        new FastReader(new StringReader("test"), 0, 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidPushbackSize() {
        new FastReader(new StringReader("test"), 10, -1);
    }

    @Test
    public void testReadSingleCharactersAndLineColTracking() throws IOException {
        String data = "ab\ncde\nf";
        FastReader fr = new FastReader(new StringReader(data), 4, 4); // small buffers to force refills

        // read 'a'
        assertEquals('a', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read 'b'
        assertEquals('b', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(2, fr.getCol());

        // read '\n' – line should increment, column reset
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // read 'c', 'd', 'e'
        assertEquals('c', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('d', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(2, fr.getCol());

        assertEquals('e', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(3, fr.getCol());

        // read second '\n'
        assertEquals('\n', fr.read());
        assertEquals(3, fr.getLine());
        assertEquals(0, fr.getCol());

        // read final 'f'
        assertEquals('f', fr.read());
        assertEquals(3, fr.getLine());
        assertEquals(1, fr.getCol());

        // end of stream
        assertEquals(-1, fr.read());
    }

    @Test
    public void testPushbackAndLineColAdjustment() throws IOException {
        String data = "x\n";
        FastReader fr = new FastReader(new StringReader(data), 8, 2);

        // read 'x'
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read '\n' – line becomes 2, col 0
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // push back the newline
        fr.pushback('\n');
        // line/col should revert
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // push back 'x'
        fr.pushback('x');
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        // read again – should get 'x' then '\n' in original order
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());
    }

    @Test(expected = IOException.class)
    public void testPushbackOverflow() throws IOException {
        FastReader fr = new FastReader(new StringReader("abc"), 8, 1);
        // pushback once – ok
        fr.pushback('z');
        // second pushback should overflow
        fr.pushback('y');
    }

    @Test
    public void testReadIntoCharArray() throws IOException {
        String data = "HelloWorld";
        FastReader fr = new FastReader(new StringReader(data), 5, 3); // forces multiple fills

        char[] buffer = new char[20];
        int read = fr.read(buffer, 0, 5);
        assertEquals(5, read);
        assertArrayEquals(new char[]{'H','e','l','l','o','\0','\0','\0','\0','\0','\0','\0','\0','\0','\0','\0','\0','\0','\0','\0'}, buffer);

        // read remaining 5 chars
        read = fr.read(buffer, 5, 5);
        assertEquals(5, read);
        assertArrayEquals(new char[]{'H','e','l','l','o','W','o','r','l','d','\0','\0','\0','\0','\0','\0','\0','\0','\0','\0'}, buffer);
    }

    @Test
    public void testReadArrayEndOfStream() throws IOException {
        FastReader fr = new FastReader(new StringReader("ab"), 4, 2);
        char[] buf = new char[4];
        int first = fr.read(buf, 0, 2);
        assertEquals(2, first);
        assertEquals(-1, fr.read(buf, 0, 2)); // no more data
    }

    @Test
    public void testCloseAndReadAfterClose() throws IOException {
        FastReader fr = new FastReader(new StringReader("data"));
        fr.close();
        try {
            fr.read();
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastReader stream is closed.", e.getMessage());
        }

        try {
            fr.read(new char[1], 0, 1);
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastReader stream is closed.", e.getMessage());
        }
    }

    @Test
    public void testGetLastSnippet() throws IOException {
        // Choose a buffer larger than the data to avoid a refill.
        FastReader fr = new FastReader(new StringReader("xyz"), 10, 2);
        assertEquals("", fr.getLastSnippet()); // nothing read yet

        // read two characters
        assertEquals('x', fr.read());
        assertEquals('y', fr.read());

        // getLastSnippet should contain the characters that have been placed into the internal buffer
        // up to the current position (which is 2)
        assertEquals("xy", fr.getLastSnippet());

        // read third character, position becomes 3
        assertEquals('z', fr.read());
        assertEquals("xyz", fr.getLastSnippet());
    }

    @Test
    public void testProtectedMovePositionBehavior() throws IOException {
        // Directly test the logic of movePosition via a subclass.
        ExposedFastReader fr = new ExposedFastReader(new StringReader(""), 10, 2);
        // initial state
        assertEquals(1, fr.getLine()); // default line is 1
        assertEquals(0, fr.getCol());

        // feed a normal character
        fr.callMovePosition('a');
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // feed a newline
        fr.callMovePosition('\n');
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // another character after newline
        fr.callMovePosition('b');
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());
    }
}
