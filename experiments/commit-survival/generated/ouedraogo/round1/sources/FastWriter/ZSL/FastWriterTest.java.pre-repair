package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (default & custom buffer size, illegal size)</li>
 *   <li>All overloads of {@code write}</li>
 *   <li>Boundary conditions (buffer overflow, zero‑length writes, invalid indices)</li>
 *   <li>Flush and close semantics</li>
 *   <li>Exception handling after the writer has been closed</li>
 * </ul>
 */
public class FastWriterTest {

    /** Helper that creates a FastWriter wrapping a fresh StringWriter. */
    private FastWriter createFastWriter(int bufferSize) {
        Writer underlying = new StringWriter();
        return new FastWriter(underlying, bufferSize);
    }

    /** Helper that extracts the accumulated string from the underlying StringWriter. */
    private String getWrittenContent(FastWriter fw) throws IOException {
        // Use reflection to retrieve the private 'out' field (which is a StringWriter)
        // Since we are not supposed to use reflection for production code, we instead
        // keep a reference to the StringWriter when we create the FastWriter.
        // This helper is therefore unused; each test keeps its own StringWriter reference.
        return null;
    }

    /* --------------------------------------------------------------
     * Constructor validation
     * -------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesWriter() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write('A');
        fw.flush();
        assertEquals("A", sw.toString());
    }

    @Test
    public void testCustomBufferSizeIsHonoured() throws IOException {
        StringWriter sw = new StringWriter();
        int bufferSize = 5;
        FastWriter fw = new FastWriter(sw, bufferSize);
        // Write exactly bufferSize characters – they should be buffered, not yet written.
        for (int i = 0; i < bufferSize; i++) {
            fw.write('x');
        }
        assertEquals("", sw.toString()); // still empty
        fw.flush(); // now they are written
        assertEquals("xxxxx", sw.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNonPositiveBufferSize() {
        new FastWriter(new StringWriter(), 0);
    }

    /* --------------------------------------------------------------
     * write(int) tests
     * -------------------------------------------------------------- */

    @Test
    public void testWriteIntSingleCharacter() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        fw.write('Z');
        fw.flush();
        assertEquals("Z", sw.toString());
    }

    @Test(expected = IOException.class)
    public void testWriteIntAfterCloseThrowsIOException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        fw.write('X'); // should fail because underlying stream is null
    }

    /* --------------------------------------------------------------
     * write(char[], off, len) tests
     * -------------------------------------------------------------- */

    @Test
    public void testWriteCharArrayWithinBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        char[] data = "hello".toCharArray();
        fw.write(data, 0, data.length);
        // not flushed yet
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("hello", sw.toString());
    }

    @Test
    public void testWriteCharArrayZeroLengthDoesNothing() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        char[] data = "unused".toCharArray();
        fw.write(data, 2, 0); // length zero
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test
    public void testWriteCharArrayLargerThanBufferFlushesDirectly() throws IOException {
        StringWriter sw = new StringWriter();
        int bufferSize = 4;
        FastWriter fw = new FastWriter(sw, bufferSize);
        char[] data = "abcdefgh".toCharArray(); // length 8 > bufferSize
        fw.write(data, 0, data.length);
        // The implementation writes directly after flushing any pending data.
        // Since there was no pending data, the whole array should be written.
        assertEquals("abcdefgh", sw.toString());
    }

    @Test
    public void testWriteCharArrayTriggersBufferFlushWhenNeeded() throws IOException {
        StringWriter sw = new StringWriter();
        int bufferSize = 5;
        FastWriter fw = new FastWriter(sw, bufferSize);
        // Fill buffer partially
        fw.write("123".toCharArray(), 0, 3); // buffer now has 3 chars
        // Next write needs 4 chars, which does not fit (5 - 3 = 2). Should flush first.
        char[] more = "abcd".toCharArray();
        fw.write(more, 0, more.length);
        // After the second write, the first three chars must have been flushed,
        // and the last four chars are buffered.
        assertEquals("123", sw.toString());
        fw.flush();
        assertEquals("123abcd", sw.toString());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayInvalidOffsetThrowsException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "test".toCharArray();
        fw.write(data, -1, 2); // invalid offset
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayInvalidLengthThrowsException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "test".toCharArray();
        fw.write(data, 1, 10); // length exceeds array bounds
    }

    /* --------------------------------------------------------------
     * write(String, off, len) tests
     * -------------------------------------------------------------- */

    @Test
    public void testWriteStringWithinSingleBufferChunk() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        fw.write("abcde", 0, 5);
        // Still buffered
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("abcde", sw.toString());
    }

    @Test
    public void testWriteStringSpansMultipleBufferFlushes() throws IOException {
        StringWriter sw = new StringWriter();
        int bufferSize = 4;
        FastWriter fw = new FastWriter(sw, bufferSize);
        // String length 10 => will cause multiple flushes
        fw.write("0123456789", 0, 10);
        // After the call, all data must be flushed because the loop flushes when full.
        assertEquals("0123456789", sw.toString());
    }

    @Test
    public void testWriteStringPartialAndFlushLater() throws IOException {
        StringWriter sw = new StringWriter();
        int bufferSize = 6;
        FastWriter fw = new FastWriter(sw, bufferSize);
        fw.write("HELLO", 0, 5); // fits, not flushed yet
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("HELLO", sw.toString());
    }

    /* --------------------------------------------------------------
     * flush() tests
     * -------------------------------------------------------------- */

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        fw.write("data".toCharArray(), 0, 4);
        // Buffer not yet flushed
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("data", sw.toString());
    }

    /* --------------------------------------------------------------
     * close() tests
     * -------------------------------------------------------------- */

    @Test
    public void testCloseFlushesRemainingBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        fw.write("partial".toCharArray(), 0, 7);
        fw.close(); // should flush "partial"
        assertEquals("partial", sw.toString());
    }

    @Test
    public void testCloseMakesFurtherWritesFail() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        try {
            fw.write('A');
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    @Test
    public void testCloseIdempotent() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close(); // first close
        // second close should be a no‑op and not throw
        fw.close();
        // underlying StringWriter should still be usable for reading its content
        assertEquals("", sw.toString());
    }
}
