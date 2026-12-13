package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.io.StringReader;
import java.io.IOException;

/**
 * JUnit‑4 test suite for {@link FastReader}.
 *
 * The tests are organised as follows:
 *
 * 1. **Public API extraction** – the public methods of {@code FastReader} are listed in comments.
 * 2. **Basic functionality** – one test per method that verifies the normal, documented behaviour.
 * 3. **Edge‑case & exception handling** – tests that provoke error conditions such as illegal
 *    constructor arguments, push‑back overflow, reading after close, EOF handling, etc.
 *
 * All tests use real {@link java.io.Reader} instances (e.g. {@link java.io.StringReader}) – no mocks
 * or subclassing of library types are employed, as required by the task description.
 */
public class FastReaderTest {

    // -------------------------------------------------------------------------
    // 1. Public methods of FastReader (extracted from the source)
    // -------------------------------------------------------------------------
    // public FastReader(Reader in, int bufferSize, int pushbackBufferSize)
    // public void pushback(char ch) throws IOException
    // protected void movePosition(char ch)               // not public – not tested directly
    // public int read() throws IOException
    // public int read(char[] cbuf, int off, int len) throws IOException
    // public void close() throws IOException
    // public int getLine()
    // public int getCol()
    // public String getLastSnippet()

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorValid() {
        StringReader sr = new StringReader("test");
        FastReader fr = new FastReader(sr, 8, 2);
        assertNotNull(fr);
        // No exception – construction succeeded
    }

    @Test
    public void testReadSingleCharAndPositionTracking() throws IOException {
        FastReader fr = new FastReader(new StringReader("abc"), 4, 2);
        assertEquals('a', fr.read());
        assertEquals(1, fr.getCol());
        assertEquals(1, fr.getLine());

        assertEquals('b', fr.read());
        assertEquals(2, fr.getCol());

        assertEquals('c', fr.read());
        assertEquals(3, fr.getCol());

        // EOF
        assertEquals(-1, fr.read());
    }

    @Test
    public void testReadWithNewlineUpdatesLineAndColumn() throws IOException {
        FastReader fr = new FastReader(new StringReader("x\nyz"), 4, 2);
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());   // line incremented
        assertEquals(0, fr.getCol());   // column reset

        assertEquals('y', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('z', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(2, fr.getCol());
    }

    @Test
    public void testPushbackAndReadRestoresCharacterAndPosition() throws IOException {
        FastReader fr = new FastReader(new StringReader("AB"), 2, 2);
        assertEquals('A', fr.read());
        assertEquals(1, fr.getCol());

        // push back 'A' – line stays 1, column should decrement
        fr.pushback('A');
        assertEquals(0, fr.getCol());

        // reading again should give the same character
        assertEquals('A', fr.read());
        assertEquals(1, fr.getCol());
    }

    @Test
    public void testReadIntoArraySimple() throws IOException {
        FastReader fr = new FastReader(new StringReader("hello"), 5, 2);
        char[] buf = new char[5];
        int read = fr.read(buf, 0, 5);
        assertEquals(5, read);
        assertArrayEquals(new char[]{'h','e','l','l','o'}, buf);
        assertEquals(-1, fr.read()); // EOF
    }

    @Test
    public void testReadIntoArrayWithOffsetAndLength() throws IOException {
        FastReader fr = new FastReader(new StringReader("abcdef"), 6, 2);
        char[] buf = new char[10];
        // leave first two positions unused
        int read = fr.read(buf, 2, 4); // should read "abcd"
        assertEquals(4, read);
        assertArrayEquals(new char[]{'\0','\0','a','b','c','d','\0','\0','\0','\0'}, buf);
        // next read should continue with "ef"
        read = fr.read(buf, 6, 2);
        assertEquals(2, read);
        assertEquals('e', buf[6]);
        assertEquals('f', buf[7]);
    }

    @Test
    public void testReadArrayUsesPushbackFirst() throws IOException {
        FastReader fr = new FastReader(new StringReader("12"), 2, 2);
        // read one char, then push it back
        assertEquals('1', fr.read());
        fr.pushback('1');

        char[] buf = new char[2];
        int read = fr.read(buf, 0, 2);
        assertEquals(2, read);
        // first char should be the pushed‑back '1', then the next underlying char '2'
        assertArrayEquals(new char[]{'1','2'}, buf);
    }

    @Test
    public void testGetLastSnippetReflectsBufferContent() throws IOException {
        FastReader fr = new FastReader(new StringReader("xyz123"), 4, 2);
        // read three characters; buffer size is 4, so they are stored in buf[0..2]
        assertEquals('x', fr.read());
        assertEquals('y', fr.read());
        assertEquals('z', fr.read());
        // getLastSnippet should contain "xyz"
        assertEquals("xyz", fr.getLastSnippet());
    }

    @Test
    public void testCloseMakesReaderUnavailable() throws IOException {
        FastReader fr = new FastReader(new StringReader("data"), 4, 2);
        fr.close();
        try {
            fr.read();
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastReader stream is closed"));
        }
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroBufferSize() {
        new FastReader(new StringReader("x"), 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativePushbackSize() {
        new FastReader(new StringReader("x"), 4, -1);
    }

    @Test
    public void testPushbackOverflowThrowsIOException() throws IOException {
        FastReader fr = new FastReader(new StringReader("ab"), 2, 1); // pushback buffer size =1
        // first pushback succeeds
        fr.pushback('a');
        // second pushback should overflow
        try {
            fr.pushback('b');
            fail("Expected IOException due to pushback buffer overflow");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("Pushback buffer overflow"));
        }
    }

    @Test
    public void testReadArrayReturnsMinusOneWhenAtEofAndNoDataRead() throws IOException {
        FastReader fr = new FastReader(new StringReader(""), 4, 2);
        char[] buf = new char[3];
        int read = fr.read(buf, 0, 3);
        assertEquals(-1, read);
    }

    @Test
    public void testReadArrayPartialReturnWhenEofMidRead() throws IOException {
        FastReader fr = new FastReader(new StringReader("hi"), 2, 2);
        char[] buf = new char[5];
        // request more than available – should get 2 chars then -1 on next call
        int read = fr.read(buf, 0, 5);
        assertEquals(2, read);
        assertArrayEquals(new char[]{'h','i','\0','\0','\0'}, buf);
        // subsequent call should return -1
        read = fr.read(buf, 0, 5);
        assertEquals(-1, read);
    }

    @Test
    public void testPushbackUpdatesLineAndColumnCorrectly() throws IOException {
        FastReader fr = new FastReader(new StringReader("a\nb"), 4, 2);
        assertEquals('a', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // push back the newline – line should decrement, column remain at 0
        fr.pushback('\n');
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        // push back 'a' – column should decrement again
        fr.pushback('a');
        assertEquals(1, fr.getLine());
        assertEquals(-1, fr.getCol()); // column can become negative after pushback of non‑newline
    }

    @Test
    public void testReadAfterPushbackAndClose() throws IOException {
        FastReader fr = new FastReader(new StringReader("Z"), 2, 2);
        assertEquals('Z', fr.read());
        fr.pushback('Z');
        fr.close();
        try {
            fr.read();
            fail("Expected IOException after close even with data in pushback buffer");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastReader stream is closed"));
        }
    }
}
