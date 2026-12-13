package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import java.io.StringReader;
import static org.junit.Assert.*;

public class FastReaderTest {

    /* ---------------------------------------------------------------------- */
    /*  1. Constructor validation                                               */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidBufferSizes() {
        new FastReader(new StringReader("test"), 0, -1);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Basic single‑character read and line/column tracking                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testReadSingleCharAndPosition() throws IOException {
        FastReader fr = new FastReader(new StringReader("abc"));
        int ch = fr.read();
        assertEquals('a', ch);
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        ch = fr.read();
        assertEquals('b', ch);
        assertEquals(1, fr.getLine());
        assertEquals(2, fr.getCol());

        fr.close();
    }

    @Test
    public void testReadNewlineUpdatesLineAndColumn() throws IOException {
        FastReader fr = new FastReader(new StringReader("x\ny"));
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read());
        // After newline line increments, column resets
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('y', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        fr.close();
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Pushback functionality                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPushbackAndRead() throws IOException {
        FastReader fr = new FastReader(new StringReader("hello"));
        assertEquals('h', fr.read()); // line=1 col=1
        assertEquals(1, fr.getCol());

        // Push back 'h'
        fr.pushback('h');
        // After pushback of non‑newline column should decrement
        assertEquals(0, fr.getCol());

        // Next read should return the pushed‑back character
        assertEquals('h', fr.read());
        assertEquals(1, fr.getCol());

        // Push back a newline and verify line/col decrement
        fr.read(); // read 'e'
        fr.read(); // read 'l'
        fr.read(); // read 'l'
        fr.read(); // read 'o' (now at end)
        fr.pushback('\n'); // pretend we pushed a newline
        assertEquals(0, fr.getCol()); // col decremented (was 5 -> becomes 4, but newline handling sets line--)
        assertEquals(0, fr.getLine()); // line decremented from 1 to 0 (since we started at 1)

        fr.close();
    }

    @Test(expected = IOException.class)
    public void testPushbackBufferOverflow() throws IOException {
        // pushback buffer size = 2
        FastReader fr = new FastReader(new StringReader("ab"), 10, 2);
        fr.pushback('x');
        fr.pushback('y');
        // third pushback should overflow
        fr.pushback('z');
    }

    /* ---------------------------------------------------------------------- */
    /*  4. read(char[],off,len) – normal and edge cases                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testReadCharArraySimple() throws IOException {
        FastReader fr = new FastReader(new StringReader("abcdef"));
        char[] buf = new char[10];
        int count = fr.read(buf, 2, 4); // should read 'a','b','c','d' into positions 2‑5
        assertEquals(4, count);
        assertArrayEquals(new char[]{0,0,'a','b','c','d',0,0,0,0}, buf);
        fr.close();
    }

    @Test
    public void testReadCharArrayWithPushback() throws IOException {
        // Use small internal buffer to force multiple fills
        FastReader fr = new FastReader(new StringReader("12345"), 2, 4);
        // Read first two chars normally
        char[] first = new char[2];
        assertEquals(2, fr.read(first, 0, 2));
        assertArrayEquals(new char[]{'1','2'}, first);

        // Push back three chars (including a newline)
        fr.pushback('x');
        fr.pushback('\n');
        fr.pushback('y');

        char[] dest = new char[6];
        int read = fr.read(dest, 0, 6);
        // Expected order: y, '\n', x, then remaining from underlying: '3','4','5'
        assertEquals(6, read);
        assertArrayEquals(new char[]{'y','\n','x','3','4','5'}, dest);
        fr.close();
    }

    @Test
    public void testReadCharArrayEOF() throws IOException {
        FastReader fr = new FastReader(new StringReader("ab"));
        char[] buf = new char[5];
        int count = fr.read(buf, 0, 5);
        // Should read 2 characters then stop
        assertEquals(2, count);
        assertArrayEquals(new char[]{'a','b',0,0,0}, buf);

        // Subsequent read should return -1
        int afterEof = fr.read(buf, 0, 1);
        assertEquals(-1, afterEof);
        fr.close();
    }

    /* ---------------------------------------------------------------------- */
    /*  5. Close behavior                                                       */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IOException.class)
    public void testReadAfterCloseThrows() throws IOException {
        FastReader fr = new FastReader(new StringReader("data"));
        fr.close();
        fr.read(); // should throw IOException because stream is closed
    }

    /* ---------------------------------------------------------------------- */
    /*  6. getLastSnippet verification                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetLastSnippet() throws IOException {
        // Buffer size larger than input to avoid multiple fills
        FastReader fr = new FastReader(new StringReader("hello world"));
        // Read first 5 characters
        for (int i = 0; i < 5; i++) {
            fr.read();
        }
        // At this point position should be 5 and buffer contains the first 5 chars
        String snippet = fr.getLastSnippet();
        assertEquals("hello", snippet);
        fr.close();
    }

    /* ---------------------------------------------------------------------- */
    /*  7. getLine / getCol after pushback of newline                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLineColumnAfterPushbackNewline() throws IOException {
        FastReader fr = new FastReader(new StringReader("line1\nline2"));
        // Read through first line including newline
        while (true) {
            int c = fr.read();
            if (c == -1 || c == '\n') break;
        }
        assertEquals(2, fr.getLine()); // after newline we are on line 2
        assertEquals(0, fr.getCol());

        // Push back the newline
        fr.pushback('\n');
        // Line should decrement back to 1, column should decrement (from 0 to -1)
        assertEquals(1, fr.getLine());
        assertEquals(-1, fr.getCol());

        fr.close();
    }
}
