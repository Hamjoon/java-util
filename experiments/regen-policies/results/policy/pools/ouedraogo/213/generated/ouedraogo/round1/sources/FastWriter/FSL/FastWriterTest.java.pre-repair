package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.StringWriter;

public class FastWriterTest {

    /** Helper to create a FastWriter with a given buffer size */
    private FastWriter createWriter(StringWriter underlying, int bufferSize) {
        return new FastWriter(underlying, bufferSize);
    }

    /** Helper to create a FastWriter with the default buffer size */
    private FastWriter createWriter(StringWriter underlying) {
        return new FastWriter(underlying);
    }

    /* -------------------------------------------------------------
     * Constructor & basic write(int) – buffer not full
     * ------------------------------------------------------------- */
    @Test
    public void testWriteIntWithinBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 10); // small buffer for test

        fw.write('a');
        fw.write('b');
        fw.write('c');          // still inside buffer, nothing flushed yet
        assertEquals("", sw.toString());

        fw.flush();             // forces flush
        assertEquals("abc", sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * write(int) – buffer overflow triggers automatic flush
     * ------------------------------------------------------------- */
    @Test
    public void testWriteIntBufferOverflow() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 4); // buffer size = 4

        // Fill the buffer completely
        fw.write('1');
        fw.write('2');
        fw.write('3');
        fw.write('4'); // buffer now full, still not flushed

        // Next write should cause flush of previous 4 chars
        fw.write('5');

        // At this point only the '5' is in the internal buffer, previous 4 flushed
        assertEquals("1234", sw.toString());

        fw.flush();
        assertEquals("12345", sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * write(char[], off, len) – normal copy
     * ------------------------------------------------------------- */
    @Test
    public void testWriteCharArrayNormal() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 8);
        char[] data = "hello".toCharArray();

        fw.write(data, 0, data.length);
        fw.flush();

        assertEquals("hello", sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * write(char[], off, len) – zero length (no-op)
     * ------------------------------------------------------------- */
    @Test
    public void testWriteCharArrayZeroLength() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 8);
        char[] data = "world".toCharArray();

        fw.write(data, 2, 0); // len = 0
        fw.flush();

        assertEquals("", sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * write(char[], off, len) – length >= buffer size (direct write)
     * ------------------------------------------------------------- */
    @Test
    public void testWriteCharArrayLargerThanBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 4); // tiny buffer
        char[] data = "abcdefgh".toCharArray(); // length 8 > buffer

        fw.write(data, 0, data.length); // should flush buffer (empty) then write directly
        fw.flush();

        assertEquals("abcdefgh", sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * write(char[], off, len) – invalid indices
     * ------------------------------------------------------------- */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayInvalidIndices() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 8);
        char[] data = "test".toCharArray();

        // off is negative
        fw.write(data, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayInvalidIndices2() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 8);
        char[] data = "test".toCharArray();

        // len extends beyond array
        fw.write(data, 1, 10);
    }

    /* -------------------------------------------------------------
     * write(char[], off, len) – writer already closed
     * ------------------------------------------------------------- */
    @Test(expected = IOException.class)
    public void testWriteCharArrayAfterClose() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 8);
        fw.close();
        char[] data = "abc".toCharArray();
        fw.write(data, 0, data.length);
    }

    /* -------------------------------------------------------------
     * write(String, off, len) – fits entirely in buffer
     * ------------------------------------------------------------- */
    @Test
    public void testWriteStringFitsInBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 10);
        String src = "xyz";

        fw.write(src, 0, src.length()); // fits, no immediate flush
        assertEquals("", sw.toString());

        fw.flush();
        assertEquals("xyz", sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * write(String, off, len) – zero length (early return)
     * ------------------------------------------------------------- */
    @Test
    public void testWriteStringZeroLength() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 10);
        fw.write("nothing", 0, 0); // len = 0
        fw.flush();
        assertEquals("", sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * write(String, off, len) – medium/large string spanning multiple buffers
     * ------------------------------------------------------------- */
    @Test
    public void testWriteStringSpanningBuffers() throws IOException {
        // Buffer size = 5, string length = 13 (> 2 buffers)
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 5);
        String src = "ABCDEFGHIJKLM"; // 13 chars

        fw.write(src, 0, src.length()); // triggers medium/large path
        fw.flush();

        assertEquals(src, sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * write(String, off, len) – with offset and partial length
     * ------------------------------------------------------------- */
    @Test
    public void testWriteStringWithOffset() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 6);
        String src = "0123456789";

        // Write from index 2, length 5 => "23456"
        fw.write(src, 2, 5);
        fw.flush();

        assertEquals("23456", sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * flush – ensures buffered data is written
     * ------------------------------------------------------------- */
    @Test
    public void testFlushWritesBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 8);
        fw.write('A');
        fw.write('B');
        // Not yet flushed
        assertEquals("", sw.toString());

        fw.flush();
        assertEquals("AB", sw.toString());
        fw.close();
    }

    /* -------------------------------------------------------------
     * close – idempotent and prevents further writes
     * ------------------------------------------------------------- */
    @Test
    public void testCloseIdempotentAndRejectsFurtherWrites() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 8);
        fw.write("before".toCharArray(), 0, 6);
        fw.close();

        // Second close should be harmless
        fw.close();

        // Any further write should throw IOException
        try {
            fw.write('X');
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("FastWriter stream is closed"));
        }

        // Content written before close should be present after flush
        // (close already flushed)
        assertEquals("before", sw.toString());
    }

    /* -------------------------------------------------------------
     * Constructor validation – buffer size <= 0 throws IllegalArgumentException
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroBufferSize() {
        new FastWriter(new StringWriter(), 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeBufferSize() {
        new FastWriter(new StringWriter(), -5);
    }

    /* -------------------------------------------------------------
     * write(int) – after close throws IOException
     * ------------------------------------------------------------- */
    @Test(expected = IOException.class)
    public void testWriteIntAfterClose() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 8);
        fw.close();
        fw.write('Z');
    }

    /* -------------------------------------------------------------
     * write(String, off, len) – after close throws IOException
     * ------------------------------------------------------------- */
    @Test(expected = IOException.class)
    public void testWriteStringAfterClose() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createWriter(sw, 8);
        fw.close();
        fw.write("test", 0, 4);
    }

    /* -------------------------------------------------------------
     * write(char[], off, len) – after close throws IOException (already covered)
     * ------------------------------------------------------------- */
}
