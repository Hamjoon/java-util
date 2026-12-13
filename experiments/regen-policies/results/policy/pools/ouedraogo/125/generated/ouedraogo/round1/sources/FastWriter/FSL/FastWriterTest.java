package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

public class FastWriterTest {

    // ------------------------------------------------------------
    // Constructor validation
    // ------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithZeroBufferSize() {
        new FastWriter(new StringWriter(), 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeBufferSize() {
        new FastWriter(new StringWriter(), -10);
    }

    @Test
    public void testDefaultConstructorCreatesWriter() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write('a');
        fw.flush(); // forces buffer to underlying writer
        assertEquals("a", sw.toString());
        fw.close();
    }

    // ------------------------------------------------------------
    // write(int) tests
    // ------------------------------------------------------------
    @Test
    public void testWriteIntSingleChar() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        fw.write('x');
        fw.flush();
        assertEquals("x", sw.toString());
        fw.close();
    }

    @Test
    public void testWriteIntBufferOverflowTriggersFlush() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 3); // tiny buffer
        fw.write('a'); // 1
        fw.write('b'); // 2
        fw.write('c'); // 3 -> buffer full
        fw.write('d'); // triggers flush of "abc", then stores 'd'
        fw.flush();
        assertEquals("abcd", sw.toString());
        fw.close();
    }

    @Test
    public void testWriteIntAfterCloseThrowsIOException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        try {
            fw.write('z');
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }

    // ------------------------------------------------------------
    // write(char[], off, len) tests
    // ------------------------------------------------------------
    @Test
    public void testWriteCharArrayExactBufferSize() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        char[] data = "hello".toCharArray(); // length == buffer size
        fw.write(data, 0, data.length);
        // buffer not flushed yet
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("hello", sw.toString());
        fw.close();
    }

    @Test
    public void testWriteCharArrayLargerThanBufferFlushesDirectly() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        char[] data = "abcdefgh".toCharArray(); // length 8 > buffer size 4
        fw.write(data, 0, data.length);
        // Because len >= buffer size, FastWriter should flush any existing buffer (empty) and write directly.
        assertEquals("abcdefgh", sw.toString());
        fw.close();
    }

    @Test
    public void testWriteCharArrayPartialFitThenFlush() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        // Fill buffer partially
        fw.write('1');
        fw.write('2'); // buffer now has 2 chars, 3 slots left
        char[] data = "3456".toCharArray(); // length 4 > remaining 3, should cause flush then copy
        fw.write(data, 0, data.length);
        // At this point, buffer contained "12" flushed, then "3456" partially stored (3 chars) and flushed on next write/flush
        fw.flush();
        assertEquals("123456", sw.toString());
        fw.close();
    }

    @Test
    public void testWriteCharArrayZeroLengthDoesNothing() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "test".toCharArray();
        fw.write(data, 1, 0); // len == 0
        fw.flush();
        assertEquals("", sw.toString());
        fw.close();
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeOffset() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "abc".toCharArray();
        fw.write(data, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayOffsetBeyondArray() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "abc".toCharArray();
        fw.write(data, 4, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeLength() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "abc".toCharArray();
        fw.write(data, 0, -1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayLengthExceedsArray() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "abc".toCharArray();
        fw.write(data, 1, 3); // 1+3 > 3
    }

    // ------------------------------------------------------------
    // write(String, off, len) tests
    // ------------------------------------------------------------
    @Test
    public void testWriteStringWithinBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        fw.write("hello", 0, 5);
        fw.flush();
        assertEquals("hello", sw.toString());
        fw.close();
    }

    @Test
    public void testWriteStringSpanningMultipleFlushes() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // tiny buffer to force multiple flushes
        String data = "ABCDEFGHIJ"; // 10 chars
        fw.write(data, 0, data.length());
        // At this point the writer may have flushed automatically; ensure all data is present
        fw.flush();
        assertEquals("ABCDEFGHIJ", sw.toString());
        fw.close();
    }

    @Test
    public void testWriteStringPartialAndRemaining() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        // Fill buffer partially with a single char
        fw.write('X');
        // Now write a string that will exceed the remaining space (4 chars left, we write 6)
        fw.write("123456", 0, 6);
        // Expected sequence: "X" + first 4 chars "1234" fill buffer -> flush -> remaining "56" stay in buffer
        fw.flush();
        assertEquals("X123456", sw.toString());
        fw.close();
    }

    @Test(expected = IOException.class)
    public void testWriteStringAfterCloseThrowsIOException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        fw.write("oops", 0, 4);
    }

    // ------------------------------------------------------------
    // flush() tests
    // ------------------------------------------------------------
    @Test
    public void testFlushWritesBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        fw.write("abc".toCharArray(), 0, 3);
        // not flushed yet
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("abc", sw.toString());
        fw.close();
    }

    // ------------------------------------------------------------
    // close() tests
    // ------------------------------------------------------------
    @Test
    public void testCloseFlushesRemainingData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write("xyz".toCharArray(), 0, 3);
        // close should flush "xyz"
        fw.close();
        assertEquals("xyz", sw.toString());
    }

    @Test
    public void testCloseIdempotentAndSubsequentWriteFails() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close(); // first close
        // second close should be a no‑op, no exception
        fw.close();
        try {
            fw.write('a');
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }
}
