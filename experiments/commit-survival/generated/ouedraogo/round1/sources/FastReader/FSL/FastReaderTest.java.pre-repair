package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

public class FastReaderTest {

    /* ---------- Constructor validation ---------- */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroBufferSize() {
        new FastReader(new StringReader("test"), 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeBufferSize() {
        new FastReader(new StringReader("test"), -5, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativePushbackSize() {
        new FastReader(new StringReader("test"), 10, -1);
    }

    /* ---------- Simple read() and line/column tracking ---------- */
    @Test
    public void testReadSingleCharsAndLineColTracking() throws IOException {
        String data = "a\nb";
        FastReader fr = new FastReader(new StringReader(data), 4, 2);

        // read 'a'
        assertEquals('a', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read '\n'
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());   // line increments
        assertEquals(0, fr.getCol());    // col reset

        // read 'b'
        assertEquals('b', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        // EOF
        assertEquals(-1, fr.read());
    }

    /* ---------- pushback() behavior ---------- */
    @Test
    public void testPushbackAndReadRestoresCharAndPosition() throws IOException {
        FastReader fr = new FastReader(new StringReader("xyz"), 3, 2);

        // read first char
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // push it back
        fr.pushback('x');
        // line/col should move back
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        // read again – should get same char
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    @Test(expected = IOException.class)
    public void testPushbackOverflow() throws IOException {
        FastReader fr = new FastReader(new StringReader("ab"), 2, 1);
        // pushback one char – ok
        fr.pushback('a');
        // second pushback should overflow (pushback buffer size = 1)
        fr.pushback('b');
    }

    /* ---------- read(char[],off,len) with pushback present ---------- */
    @Test
    public void testReadIntoArrayRespectsPushbackFirst() throws IOException {
        FastReader fr = new FastReader(new StringReader("ABC"), 2, 2);

        // read one char to move position forward
        assertEquals('A', fr.read());

        // pushback the 'A' and also pushback 'B'
        fr.pushback('A');
        fr.pushback('B');   // now pushback buffer contains "BA" (B will be read first)

        char[] buf = new char[3];
        int read = fr.read(buf, 0, 3);
        assertEquals(3, read);
        // Expect B, A, C
        assertArrayEquals(new char[]{'B', 'A', 'C'}, buf);
    }

    @Test
    public void testReadCharArrayEOF() throws IOException {
        FastReader fr = new FastReader(new StringReader("12"), 2, 0);
        char[] buffer = new char[5];
        int read = fr.read(buffer, 0, 5);
        assertEquals(2, read);
        assertArrayEquals(new char[]{'1', '2', '\0', '\0', '\0'}, buffer);
        // subsequent read should return -1
        assertEquals(-1, fr.read(buffer, 0, 5));
    }

    /* ---------- read() returns -1 after end of stream ---------- */
    @Test
    public void testReadReturnsMinusOneAtEOF() throws IOException {
        FastReader fr = new FastReader(new StringReader("Z"), 1, 0);
        assertEquals('Z', fr.read());
        assertEquals(-1, fr.read());
        assertEquals(-1, fr.read()); // consecutive calls stay at -1
    }

    /* ---------- close() behavior ---------- */
    @Test(expected = IOException.class)
    public void testReadAfterCloseThrows() throws IOException {
        FastReader fr = new FastReader(new StringReader("data"), 4, 2);
        fr.close();
        fr.read(); // should throw IOException because underlying stream is null
    }

    @Test
    public void testCloseIdempotent() throws IOException {
        FastReader fr = new FastReader(new StringReader("x"), 2, 1);
        fr.close(); // first close
        // second close should not throw
        fr.close();
    }

    /* ---------- getLastSnippet() reflects buffered content ---------- */
    @Test
    public void testGetLastSnippetSimple() throws IOException {
        FastReader fr = new FastReader(new StringReader("hello"), 5, 0);
        // read three characters
        assertEquals('h', fr.read());
        assertEquals('e', fr.read());
        assertEquals('l', fr.read());

        // position should be 3, snippet should be "hel"
        assertEquals("hel", fr.getLastSnippet());

        // read two more to fill the buffer completely
        assertEquals('l', fr.read());
        assertEquals('o', fr.read());

        // now position = 5, snippet should be "hello"
        assertEquals("hello", fr.getLastSnippet());
    }

    @Test
    public void testGetLastSnippetAfterBufferRefill() throws IOException {
        // bufferSize smaller than total input to force refill
        FastReader fr = new FastReader(new StringReader("abcdefg"), 3, 0);
        // read first three chars (fills buffer once)
        assertEquals('a', fr.read());
        assertEquals('b', fr.read());
        assertEquals('c', fr.read());
        assertEquals("abc", fr.getLastSnippet());

        // read next three chars (causes refill)
        assertEquals('d', fr.read());
        assertEquals('e', fr.read());
        assertEquals('f', fr.read());
        // after refill, internal buf now holds "def"
        assertEquals("def", fr.getLastSnippet());

        // read last char
        assertEquals('g', fr.read());
        // buffer now holds "g??" (only one char read, position=1)
        assertEquals("g", fr.getLastSnippet());
    }
}
