package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 */
public class FastWriterTest {

    // -------------------------------------------------------------------------
    // Constructor validation
    // -------------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNonPositiveBufferSize() {
        new FastWriter(new StringWriter(), 0);
    }

    // -------------------------------------------------------------------------
    // write(int) – basic and overflow behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testWriteIntSimpleFlush() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10); // generous buffer

        fw.write('A');
        fw.write('B');
        // nothing flushed yet
        assertEquals("", sw.toString());

        fw.flush(); // explicit flush
        assertEquals("AB", sw.toString());
    }

    @Test
    public void testWriteIntTriggersAutomaticFlushWhenBufferFull() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // tiny buffer

        // Fill buffer completely (4 chars)
        fw.write('1');
        fw.write('2');
        fw.write('3');
        fw.write('4');
        // buffer not yet flushed
        assertEquals("", sw.toString());

        // Next write forces a flush of the previous 4 chars
        fw.write('5');

        // After the overflow write, the underlying writer should contain the first 4 chars
        assertEquals("1234", sw.toString());

        // The buffer now holds the last character ('5')
        fw.flush();
        assertEquals("12345", sw.toString());
    }

    // -------------------------------------------------------------------------
    // write(char[], off, len) – normal, large, and error cases
    // -------------------------------------------------------------------------

    @Test
    public void testWriteCharArrayFitsInBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        char[] data = "hello".toCharArray();

        fw.write(data, 0, data.length);
        // Not flushed yet
        assertEquals("", sw.toString());

        fw.flush();
        assertEquals("hello", sw.toString());
    }

    @Test
    public void testWriteCharArrayLargerThanBufferWritesDirectly() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        char[] data = "ABCDEFG".toCharArray(); // length 7 > buffer size 4

        fw.write(data, 0, data.length);
        // Direct write, buffer should be empty afterwards
        assertEquals("ABCDEFG", sw.toString());

        // further flush should not change output
        fw.flush();
        assertEquals("ABCDEFG", sw.toString());
    }

    @Test
    public void testWriteCharArrayWithOffsetAndLength() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        char[] data = "0123456789".toCharArray();

        // Write a slice "3456"
        fw.write(data, 3, 4);
        fw.flush();

        assertEquals("3456", sw.toString());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeOffset() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter(), 8);
        fw.write(new char[]{'a', 'b'}, -1, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeLength() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter(), 8);
        fw.write(new char[]{'a', 'b'}, 0, -1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayOffsetPlusLengthBeyondArray() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter(), 8);
        fw.write(new char[]{'a', 'b', 'c'}, 1, 3); // 1+3 > 3
    }

    @Test
    public void testWriteCharArrayZeroLengthDoesNothing() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        fw.write(new char[]{'x', 'y'}, 0, 0);
        fw.flush();
        assertEquals("", sw.toString());
    }

    // -------------------------------------------------------------------------
    // write(String, off, len) – short, exact, medium and long strings
    // -------------------------------------------------------------------------

    @Test
    public void testWriteStringFitsExactlyInBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write("abcde", 0, 5); // fills buffer completely
        // Should auto‑flush because buffer reached capacity
        assertEquals("abcde", sw.toString());
        // Buffer is empty now
        fw.flush();
        assertEquals("abcde", sw.toString());
    }

    @Test
    public void testWriteStringShorterThanBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        fw.write("hi", 0, 2);
        // Not flushed yet
        assertEquals("", sw.toString());

        fw.flush();
        assertEquals("hi", sw.toString());
    }

    @Test
    public void testWriteStringLongerThanBufferMultipleChunks() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // small buffer to force multiple cycles
        String src = "ABCDEFGHIJ"; // length 10

        fw.write(src, 0, src.length());

        // At this point the writer may have flushed some chunks but the last partial
        // chunk could still be buffered. Explicit flush ensures everything is written.
        fw.flush();

        assertEquals(src, sw.toString());
    }

    @Test
    public void testWriteStringWithOffsetAndLength() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 6);
        String src = "0123456789";

        // Write substring "3456" (offset 3, length 4)
        fw.write(src, 3, 4);
        fw.flush();

        assertEquals("3456", sw.toString());
    }

    @Test
    public void testWriteStringZeroLengthDoesNothing() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        fw.write("", 0, 0);
        fw.flush();
        assertEquals("", sw.toString());
    }

    // -------------------------------------------------------------------------
    // flush() – ensures buffered data reaches the underlying writer
    // -------------------------------------------------------------------------

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        fw.write("partial", 0, 7); // stays in buffer
        fw.flush();
        assertEquals("partial", sw.toString());
    }

    // -------------------------------------------------------------------------
    // close() – flushes, closes underlying writer and disallows further use
    // -------------------------------------------------------------------------

    @Test
    public void testCloseFlushesAndPreventsFurtherWrites() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        fw.write("before", 0, 6);
        fw.close(); // should flush "before"

        assertEquals("before", sw.toString());

        // Any subsequent write must fail with IOException
        try {
            fw.write('X');
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }

        // Flush after close should be a no‑op (but must not throw)
        fw.flush();
    }

    @Test
    public void testCloseIdempotent() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        fw.close(); // first close
        // second close must not throw
        fw.close();
    }

    // -------------------------------------------------------------------------
    // Additional behaviour – writing after automatic flush
    // -------------------------------------------------------------------------

    @Test
    public void testWriteAfterAutomaticFlushContinuesCorrectly() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 3);
        // Fill and overflow to trigger auto‑flush
        fw.write('a');
        fw.write('b');
        fw.write('c'); // buffer full now
        fw.write('d'); // causes flush of "abc"

        assertEquals("abc", sw.toString());

        // Write more data, then explicit flush
        fw.write('e');
        fw.write('f');
        fw.flush();

        assertEquals("abcdef", sw.toString());
    }
}
