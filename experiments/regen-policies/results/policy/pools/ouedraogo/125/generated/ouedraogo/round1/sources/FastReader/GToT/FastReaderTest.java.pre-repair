package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FastReaderTest {

    /* -------------------------------------------------------------
     *  Helper methods
     * ------------------------------------------------------------- */
    private FastReader newFastReader(String data, int bufSize, int pushbackSize) {
        Reader r = new StringReader(data);
        return new FastReader(r, bufSize, pushbackSize);
    }

    /* -------------------------------------------------------------
     *  1. Constructor validation
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void constructor_shouldRejectNonPositiveBufferSize() {
        new FastReader(new StringReader(""), 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_shouldRejectNegativePushbackSize() {
        new FastReader(new StringReader(""), 10, -1);
    }

    @Test
    public void constructor_shouldCreateInstanceWithValidSizes() {
        FastReader fr = newFastReader("abc", 4, 2);
        assertNotNull(fr);
        // default line/col values
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());
    }

    /* -------------------------------------------------------------
     *  2. pushback(char) – normal operation
     * ------------------------------------------------------------- */
    @Test
    public void pushback_shouldStoreCharacterAndAdjustLineCol() throws IOException {
        FastReader fr = newFastReader("A\nB", 4, 2);
        // read 'A'
        assertEquals('A', fr.read());
        // pushback 'A'
        fr.pushback('A');
        // line/col should move back (line unchanged, col decreased)
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        // read again, should get the pushed back 'A'
        assertEquals('A', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read newline, line becomes 2, col 0
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // pushback newline, line should decrement
        fr.pushback('\n');
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());
    }

    @Test(expected = IOException.class)
    public void pushback_shouldThrowWhenBufferOverflow() throws IOException {
        FastReader fr = newFastReader("", 4, 1);
        // first pushback fills the buffer
        fr.pushback('x');
        // second pushback overflows
        fr.pushback('y');
    }

    /* -------------------------------------------------------------
     *  3. read() – single character
     * ------------------------------------------------------------- */
    @Test
    public void read_shouldReturnCharactersInOrder() throws IOException {
        FastReader fr = newFastReader("xyz", 2, 2);
        assertEquals('x', fr.read());
        assertEquals('y', fr.read());
        assertEquals('z', fr.read());
        assertEquals(-1, fr.read()); // EOF
    }

    @Test
    public void read_shouldPreferPushbackBufferOverUnderlyingReader() throws IOException {
        FastReader fr = newFastReader("AB", 2, 2);
        // read 'A'
        assertEquals('A', fr.read());
        // pushback 'Z'
        fr.pushback('Z');
        // next read should return 'Z' (pushback)
        assertEquals('Z', fr.read());
        // then continue with 'B'
        assertEquals('B', fr.read());
        assertEquals(-1, fr.read());
    }

    @Test(expected = IOException.class)
    public void read_shouldThrowWhenClosed() throws IOException {
        FastReader fr = newFastReader("data", 4, 2);
        fr.close();
        fr.read(); // should fail
    }

    @Test
    public void read_shouldUpdateLineAndColumnCorrectly() throws IOException {
        FastReader fr = newFastReader("a\nb\nc", 4, 2);
        assertEquals('a', fr.read()); // line 1 col 1
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read()); // line 2 col 0
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('b', fr.read()); // line 2 col 1
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read()); // line 3 col 0
        assertEquals(3, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('c', fr.read()); // line 3 col 1
        assertEquals(3, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    /* -------------------------------------------------------------
     *  4. read(char[], off, len) – bulk reads
     * ------------------------------------------------------------- */
    @Test
    public void readCharArray_shouldFillArrayFromUnderlyingReader() throws IOException {
        FastReader fr = newFastReader("hello world", 5, 2);
        char[] buf = new char[20];
        int n = fr.read(buf, 0, 5);
        assertEquals(5, n);
        assertArrayEquals(new char[]{'h','e','l','l','o','\0','\0','\0','\0','\0',
                '\0','\0','\0','\0','\0','\0','\0','\0','\0','\0'}, buf);
    }

    @Test
    public void readCharArray_shouldReadFromPushbackFirst() throws IOException {
        FastReader fr = newFastReader("XYZ", 3, 3);
        // push back two chars
        fr.pushback('b');
        fr.pushback('a');
        char[] out = new char[4];
        int n = fr.read(out, 0, 4); // should read a,b,X,Y
        assertEquals(4, n);
        assertArrayEquals(new char[]{'a','b','X','Y','\0','\0','\0','\0'}, out);
    }

    @Test
    public void readCharArray_shouldReturnMinusOneWhenAtEofAndNoDataRead() throws IOException {
        FastReader fr = newFastReader("", 4, 2);
        char[] buf = new char[10];
        int n = fr.read(buf, 0, 10);
        assertEquals(-1, n);
    }

    @Test
    public void readCharArray_shouldReturnBytesReadWhenPartialEof() throws IOException {
        FastReader fr = newFastReader("AB", 4, 2);
        char[] buf = new char[5];
        int n = fr.read(buf, 0, 5);
        assertEquals(2, n);
        assertArrayEquals(new char[]{'A','B','\0','\0','\0'}, buf);
    }

    @Test
    public void readCharArray_zeroLengthShouldReturnZero() throws IOException {
        FastReader fr = newFastReader("data", 4, 2);
        char[] buf = new char[4];
        int n = fr.read(buf, 1, 0);
        assertEquals(0, n);
    }

    @Test(expected = IOException.class)
    public void readCharArray_shouldThrowWhenClosed() throws IOException {
        FastReader fr = newFastReader("abc", 4, 2);
        fr.close();
        fr.read(new char[5], 0, 5);
    }

    /* -------------------------------------------------------------
     *  5. getLine() / getCol() – after various operations
     * ------------------------------------------------------------- */
    @Test
    public void getLineAndCol_shouldReflectCurrentPosition() throws IOException {
        FastReader fr = newFastReader("1\n22\n333", 4, 2);
        // read '1'
        fr.read();
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read '\n' -> line 2 col 0
        fr.read();
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // read '2','2'
        fr.read(); fr.read();
        assertEquals(2, fr.getLine());
        assertEquals(2, fr.getCol());

        // read '\n' -> line 3 col 0
        fr.read();
        assertEquals(3, fr.getLine());
        assertEquals(0, fr.getCol());

        // read '3','3','3'
        fr.read(); fr.read(); fr.read();
        assertEquals(3, fr.getLine());
        assertEquals(3, fr.getCol());
    }

    @Test
    public void getLineAndCol_afterPushbackShouldRollback() throws IOException {
        FastReader fr = newFastReader("a\nb", 4, 2);
        fr.read(); // 'a' line1 col1
        fr.read(); // '\n' line2 col0
        fr.read(); // 'b' line2 col1

        // pushback 'b' (col-- -> col0)
        fr.pushback('b');
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // pushback newline (line-- -> line1)
        fr.pushback('\n');
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());
    }

    /* -------------------------------------------------------------
     *  6. getLastSnippet() – content of internal buffer up to position
     * ------------------------------------------------------------- */
    @Test
    public void getLastSnippet_shouldReturnCharactersReadSoFar() throws IOException {
        FastReader fr = newFastReader("abcdef", 4, 2);
        // read first four chars (fills internal buffer)
        for (int i = 0; i < 4; i++) {
            fr.read();
        }
        String snippet = fr.getLastSnippet();
        assertEquals("abcd", snippet);
    }

    @Test
    public void getLastSnippet_shouldReflectCurrentBufferAfterPushback() throws IOException {
        FastReader fr = newFastReader("xy", 2, 2);
        fr.read(); // 'x'
        fr.read(); // 'y'
        // pushback 'z' (does not affect buf content)
        fr.pushback('z');
        // snippet still reflects what is in buf (which is "xy")
        assertEquals("xy", fr.getLastSnippet());
    }

    @Test
    public void getLastSnippet_afterPartialReadAndEof() throws IOException {
        FastReader fr = newFastReader("12", 5, 1);
        fr.read(); // '1'
        fr.read(); // '2'
        assertEquals(-1, fr.read()); // EOF
        assertEquals("12", fr.getLastSnippet());
    }

    /* -------------------------------------------------------------
     *  7. close() – idempotent and proper resource release
     * ------------------------------------------------------------- */
    @Test
    public void close_shouldMakeSubsequentOperationsFail() throws IOException {
        FastReader fr = newFastReader("data", 4, 2);
        fr.close();
        // second close is safe (no exception)
        fr.close();

        try {
            fr.read();
            fail("Expected IOException after close");
        } catch (IOException ignored) {
        }

        try {
            fr.read(new char[1], 0, 1);
            fail("Expected IOException after close");
        } catch (IOException ignored) {
        }

        try {
            fr.pushback('x');
            fail("Expected IOException after close");
        } catch (IOException ignored) {
        }
    }

}
