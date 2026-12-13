package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class FastWriterTest {

    /* -------------------------------------------------
     *  List of public methods (including constructors)
     * -------------------------------------------------
     *
     * FastWriter(Writer out)
     * FastWriter(Writer out, int bufferSize)
     *
     * void write(int c) throws IOException
     * void write(char[] cbuf, int off, int len) throws IOException
     * void write(String str, int off, int len) throws IOException
     * void flush() throws IOException
     * void close() throws IOException
     */

    // -----------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testWriteIntSingleChar() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write('A');
        fw.flush();
        assertEquals("A", sw.toString());
    }

    @Test
    public void testWriteCharArrayFitsInBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        char[] data = "hello".toCharArray();
        fw.write(data, 0, data.length);
        fw.flush();
        assertEquals("hello", sw.toString());
    }

    @Test
    public void testWriteCharArrayLargerThanBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        char[] data = "abcdefghij".toCharArray(); // 10 chars, buffer is 5
        fw.write(data, 0, data.length);
        fw.flush();
        assertEquals("abcdefghij", sw.toString());
    }

    @Test
    public void testWriteStringFitsInBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 20);
        fw.write("quick brown", 0, "quick brown".length());
        fw.flush();
        assertEquals("quick brown", sw.toString());
    }

    @Test
    public void testWriteStringSpanningMultipleBuffers() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8); // small buffer to force multiple passes
        String longStr = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"; // 26 chars
        fw.write(longStr, 0, longStr.length());
        fw.flush();
        assertEquals(longStr, sw.toString());
    }

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        fw.write('x');
        // At this point nothing should be written yet
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("x", sw.toString());
    }

    @Test
    public void testCloseFlushesAndPreventsFurtherWrites() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write("data");
        fw.close();
        assertEquals("data", sw.toString());

        // Any further write should throw IOException
        try {
            fw.write('y');
            fail("Expected IOException after close");
        } catch (IOException e) {
            // expected
        }
    }

    // -----------------------------------------------------------------
    //  Edge‑case & exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroBufferSize() {
        new FastWriter(new StringWriter(), 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeBufferSize() {
        new FastWriter(new StringWriter(), -5);
    }

    @Test
    public void testWriteAfterCloseThrowsIOException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        try {
            fw.write(1);
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayInvalidOffset() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter());
        char[] data = "test".toCharArray();
        fw.write(data, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayInvalidLength() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter());
        char[] data = "test".toCharArray();
        fw.write(data, 0, 5); // length exceeds array size
    }

    @Test
    public void testWriteStringZeroLengthDoesNothing() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write("anything", 0, 0); // zero length
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test
    public void testWriteStringWithOffsetAndLength() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        String source = "0123456789";
        fw.write(source, 2, 5); // should write "23456"
        fw.flush();
        assertEquals("23456", sw.toString());
    }

    @Test
    public void testMultipleWritesAccumulateCorrectly() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // tiny buffer
        fw.write('a');
        fw.write('b');
        fw.write('c');
        fw.write('d'); // buffer now full, should auto‑flush
        fw.write('e'); // starts new buffer
        fw.flush();
        assertEquals("abcde", sw.toString());
    }

    @Test
    public void testFlushWhenBufferIsEmptyDoesNotThrow() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter());
        // No writes performed yet
        fw.flush(); // should be a no‑op, no exception
    }

    @Test
    public void testCloseWhenAlreadyClosedIsIdempotent() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close(); // first close
        fw.close(); // second close – must not throw
        // Ensure underlying writer is still usable for reading its content
        assertEquals("", sw.toString());
    }
}
