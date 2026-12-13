package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import java.io.StringReader;
import static org.junit.Assert.*;

public class FastReaderTest {

    /*** Constructor validation ***/
    @Test
    public void testConstructorValidSizes() {
        StringReader sr = new StringReader("test");
        FastReader fr = new FastReader(sr, 1024, 8);
        assertNotNull(fr);
        // No exception means success
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidBufferSize() {
        new FastReader(new StringReader(""), 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidPushbackSize() {
        new FastReader(new StringReader(""), 10, -1);
    }

    /*** Simple single‑character reads ***/
    @Test
    public void testReadSingleChars() throws IOException {
        FastReader fr = new FastReader(new StringReader("abc"));
        assertEquals('a', fr.read());
        assertEquals('b', fr.read());
        assertEquals('c', fr.read());
        assertEquals(-1, fr.read()); // EOF
        assertEquals(1, fr.getLine()); // never saw a newline
        assertEquals(3, fr.getCol()); // three chars read
    }

    /*** Line/column tracking with newlines ***/
    @Test
    public void testReadWithNewlinesUpdatesLineCol() throws IOException {
        FastReader fr = new FastReader(new StringReader("a\nb\nc"));
        assertEquals('a', fr.read()); // line 1, col 1
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read()); // line becomes 2, col 0
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('b', fr.read()); // line 2, col 1
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read()); // line 3, col 0
        assertEquals(3, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('c', fr.read());
        assertEquals(3, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    /*** Pushback of a normal character ***/
    @Test
    public void testPushbackNormalChar() throws IOException {
        FastReader fr = new FastReader(new StringReader("xy"));
        assertEquals('x', fr.read()); // col =1
        assertEquals(1, fr.getCol());
        fr.pushback('x'); // should decrement col
        assertEquals(0, fr.getCol());
        assertEquals('x', fr.read()); // read again, col back to 1
        assertEquals(1, fr.getCol());
    }

    /*** Pushback of a newline character adjusts line ***/
    @Test
    public void testPushbackNewlineAdjustsLine() throws IOException {
        FastReader fr = new FastReader(new StringReader("a\nb"));
        assertEquals('a', fr.read()); // line1 col1
        assertEquals('\n', fr.read()); // line2 col0
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        fr.pushback('\n'); // should decrement line back to 1, col stays 0
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('\n', fr.read()); // line becomes 2 again
        assertEquals(2, fr.getLine());
    }

    /*** Pushback buffer overflow ***/
    @Test(expected = IOException.class)
    public void testPushbackOverflow() throws IOException {
        FastReader fr = new FastReader(new StringReader(""), 10, 2);
        fr.pushback('a'); // ok, position now 1
        fr.pushback('b'); // ok, position now 0
        fr.pushback('c'); // should throw IOException
    }

    /*** Read into array with pushback data first ***/
    @Test
    public void testReadCharArrayWithPushbackFirst() throws IOException {
        FastReader fr = new FastReader(new StringReader("12345"));
        // push back two chars
        fr.pushback('b');
        fr.pushback('a'); // pushback buffer now contains "ab" (a at lower index)
        char[] buf = new char[5];
        int n = fr.read(buf, 0, 5);
        assertEquals(5, n);
        // Expected order: a, b, then 1,2,3
        assertArrayEquals(new char[]{'a','b','1','2','3'}, buf);
        // line/col after reading 5 chars (no newlines)
        assertEquals(1, fr.getLine());
        assertEquals(5, fr.getCol());
    }

    /*** Read char array until EOF returns -1 when nothing read ***/
    @Test
    public void testReadCharArrayEof() throws IOException {
        FastReader fr = new FastReader(new StringReader(""));
        char[] buf = new char[10];
        int n = fr.read(buf, 0, 10);
        assertEquals(-1, n);
    }

    /*** Read char array with partial fill ***/
    @Test
    public void testReadCharArrayPartial() throws IOException {
        FastReader fr = new FastReader(new StringReader("ab"));
        char[] buf = new char[5];
        int n = fr.read(buf, 1, 3); // read into middle of array
        assertEquals(2, n);
        assertEquals('\0', buf[0]); // untouched
        assertEquals('a', buf[1]);
        assertEquals('b', buf[2]);
        assertEquals('\0', buf[3]); // untouched
        assertEquals('\0', buf[4]);
    }

    /*** Close and subsequent read throws IOException ***/
    @Test(expected = IOException.class)
    public void testReadAfterCloseThrows() throws IOException {
        FastReader fr = new FastReader(new StringReader("x"));
        fr.close();
        fr.read(); // should throw IOException because stream is closed
    }

    /*** getLastSnippet reflects characters read from the main buffer ***/
    @Test
    public void testGetLastSnippet() throws IOException {
        // Use a small internal buffer to force multiple fills
        FastReader fr = new FastReader(new StringReader("hello world"), 5, 4);
        // Read first 7 characters: "hello w"
        for (int i = 0; i < 7; i++) {
            fr.read();
        }
        // Position should now be 2 in the second internal buffer ("or")
        String snippet = fr.getLastSnippet();
        // getLastSnippet concatenates buf[0..position-1] of the current buffer only
        // After the second fill, buf contains "or ld"
        // position is 2, so snippet should be "or"
        assertEquals("or", snippet);
    }

    /*** Expose protected movePosition via subclass to test directly ***/
    @Test
    public void testProtectedMovePositionDirectly() throws IOException {
        class ExposedFastReader extends FastReader {
            ExposedFastReader(Reader in) { super(in); }
            void exposeMove(char ch) { super.movePosition(ch); }
        }
        ExposedFastReader fr = new ExposedFastReader(new StringReader(""));
        // initial line=1 col=0
        fr.exposeMove('x');
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        fr.exposeMove('\n');
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());
    }
}
