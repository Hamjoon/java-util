package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Test suite for {@link FastWriter}.
 * The tests cover normal behaviour, edge‑cases and the exception
 * handling defined in the source code.
 */
public class FastWriterTest {

    /* ---------- Constructor tests ---------- */

    @Test
    public void testConstructorWithDefaultBufferSize() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);          // uses DEFAULT_BUFFER_SIZE
        fw.write('A');
        fw.flush();
        assertEquals("A", sw.toString());
    }

    @Test
    public void testConstructorWithCustomBufferSize() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);      // small buffer for easier overflow testing
        fw.write('B');
        fw.flush();
        assertEquals("B", sw.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithInvalidBufferSize() {
        new FastWriter(new StringWriter(), 0);
    }

    /* ---------- write(int) tests ---------- */

    @Test
    public void testWriteIntSingleChar() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write('x');
        fw.flush();
        assertEquals("x", sw.toString());
    }

    @Test
    public void testWriteIntTriggersFlushWhenBufferFull() throws IOException {
        // Use a tiny buffer so the second write forces a flush
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 2);
        fw.write('a');   // buffer: a
        fw.write('b');   // buffer: a b (full)
        fw.write('c');   // should flush "ab" then buffer contains 'c'
        fw.flush();      // flush remaining 'c'
        assertEquals("abc", sw.toString());
    }

    @Test(expected = IOException.class)
    public void testWriteIntAfterCloseThrowsIOException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        fw.write('z');   // should throw because out == null
    }

    /* ---------- write(char[],int,int) tests ---------- */

    @Test
    public void testWriteCharArraySimple() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "hello".toCharArray();
        fw.write(data, 1, 3); // "ell"
        fw.flush();
        assertEquals("ell", sw.toString());
    }

    @Test
    public void testWriteCharArrayZeroLengthDoesNothing() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "abc".toCharArray();
        fw.write(data, 0, 0); // no data
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeOffset() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter());
        fw.write(new char[]{'a','b'}, -1, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayLengthBeyondArray() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter());
        fw.write(new char[]{'a','b'}, 0, 3);
    }

    @Test
    public void testWriteCharArrayLengthGreaterThanBuffer() throws IOException {
        // Buffer size 4, write 5 chars -> should bypass buffer
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        char[] data = "12345".toCharArray(); // length 5
        fw.write(data, 0, 5);
        fw.flush();
        assertEquals("12345", sw.toString());
    }

    @Test
    public void testWriteCharArrayCausesIntermediateFlush() throws IOException {
        // Buffer size 4, write 3 chars, then 3 more (second write forces flush)
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        char[] first = "AB".toCharArray();   // 2 chars
        char[] second = "CDEF".toCharArray(); // 4 chars
        fw.write(first, 0, 2);   // buffer: AB
        fw.write(second, 0, 4);   // flush AB, write CDEF directly (len == buffer size)
        fw.flush();
        assertEquals("ABCDEF", sw.toString());
    }

    /* ---------- write(String,int,int) tests ---------- */

    @Test
    public void testWriteStringSimple() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write("hello world", 0, 5); // "hello"
        fw.flush();
        assertEquals("hello", sw.toString());
    }

    @Test
    public void testWriteStringSpanningMultipleFlushes() throws IOException {
        // Buffer size 4, write 10 chars -> should loop internally
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        fw.write("ABCDEFGHIJ", 0, 10);
        fw.flush();
        assertEquals("ABCDEFGHIJ", sw.toString());
    }

    /* ---------- flush() tests ---------- */

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        fw.write("XYZ".toCharArray(), 0, 3); // not yet flushed
        assertEquals("", sw.toString());    // nothing written yet
        fw.flush();
        assertEquals("XYZ", sw.toString());
    }

    /* ---------- close() tests ---------- */

    @Test
    public void testCloseFlushesRemainingData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write('1');
        fw.write('2');
        fw.close();               // should flush "12"
        assertEquals("12", sw.toString());
    }

    @Test
    public void testCloseIdempotentAndSubsequentWritesFail() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();               // first close
        // second close should be a no‑op, not throw
        fw.close();
        // any further write must throw IOException
        try {
            fw.write('x');
            fail("Expected IOException after close()");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }
}
