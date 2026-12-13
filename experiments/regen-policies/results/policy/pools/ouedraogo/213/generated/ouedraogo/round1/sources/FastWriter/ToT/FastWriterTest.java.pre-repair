package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringWriter;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (default and custom buffer size, illegal buffer size)</li>
 *   <li>{@code write(int)}</li>
 *   <li>{@code write(char[],int,int)} – normal, large, zero‑length and out‑of‑bounds cases</li>
 *   <li>{@code write(String,int,int)} – short, medium, large strings, empty string</li>
 *   <li>{@code flush()} – ensures buffered data is pushed</li>
 *   <li>{@code close()} – proper resource release and behavior after close</li>
 * </ul>
 *
 * All tests use a real {@link java.io.StringWriter} as the underlying
 * {@link java.io.Writer} to avoid mocking and to verify the exact output.
 */
public class FastWriterTest {

    // ----------------------------------------------------------------------
    // Constructor tests
    // ----------------------------------------------------------------------

    @Test
    public void testDefaultConstructorCreatesDefaultBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        // Write exactly the default buffer size (8192) characters and verify no premature flush.
        for (int i = 0; i < 8192; i++) {
            fw.write('a');
        }
        // At this point nothing should have been written to the underlying writer yet.
        assertEquals("", sw.toString());

        // Writing one more char forces a flush.
        fw.write('b');
        fw.flush(); // ensure any remaining data is flushed
        assertEquals(8193, sw.toString().length());
        assertEquals('b', sw.toString().charAt(8192));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNonPositiveBufferSize() {
        new FastWriter(new StringWriter(), 0);
    }

    @Test
    public void testCustomBufferSizeBehaviour() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // tiny buffer to trigger frequent flushes

        // Fill buffer without overflow
        fw.write('x');
        fw.write('y');
        assertEquals("", sw.toString());

        // This write exceeds the buffer and forces a flush
        fw.write('z');
        fw.write('w'); // now buffer is full (4 chars)
        fw.write('q'); // triggers flush of previous 4 chars
        fw.flush();

        assertEquals("xyzw", sw.toString());
    }

    // ----------------------------------------------------------------------
    // write(int) tests
    // ----------------------------------------------------------------------

    @Test
    public void testWriteIntSingleCharacters() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write('H');
        fw.write('i');
        fw.flush();
        assertEquals("Hi", sw.toString());
    }

    @Test(expected = IOException.class)
    public void testWriteIntAfterCloseThrows() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        fw.write('X'); // should raise IOException because stream is closed
    }

    // ----------------------------------------------------------------------
    // write(char[],int,int) tests
    // ----------------------------------------------------------------------

    @Test
    public void testWriteCharArrayNormalPath() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        char[] data = "HelloWorld".toCharArray(); // length 10
        fw.write(data, 0, data.length);
        // Buffer is exactly full, but not yet flushed
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("HelloWorld", sw.toString());
    }

    @Test
    public void testWriteCharArrayLargeChunkDirectWrite() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        char[] data = "ABCDEFGHIJ".toCharArray(); // length 10 > buffer size
        fw.write(data, 0, data.length);
        // Large write should bypass the buffer entirely
        assertEquals("ABCDEFGHIJ", sw.toString());
    }

    @Test
    public void testWriteCharArrayZeroLengthIsNoOp() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "test".toCharArray();
        fw.write(data, 2, 0); // length zero
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayInvalidParameters() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        char[] data = "abc".toCharArray();
        fw.write(data, -1, 2); // illegal offset
    }

    // ----------------------------------------------------------------------
    // write(String,int,int) tests
    // ----------------------------------------------------------------------

    @Test
    public void testWriteStringShortFitsInBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        fw.write("Hi", 0, 2);
        // Not flushed yet
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("Hi", sw.toString());
    }

    @Test
    public void testWriteStringExactBufferFillTriggersFlush() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write("Hello", 0, 5); // fills buffer exactly
        // Still not flushed until next operation or explicit flush
        assertEquals("", sw.toString());
        fw.write('!'); // causes flush of previous "Hello"
        fw.flush();
        assertEquals("Hello!", sw.toString());
    }

    @Test
    public void testWriteStringMediumPathMultipleChunks() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        String longStr = "ABCDEFGHIJ"; // length 10
        fw.write(longStr, 0, longStr.length());
        // Expected behavior:
        // - first 4 chars fill buffer, then flush
        // - next 4 chars written directly in the while‑loop
        // - remaining 2 chars end up in buffer
        fw.flush(); // flush remaining 2 chars
        assertEquals("ABCDEFGHIJ", sw.toString());
    }

    @Test
    public void testWriteStringEmptyLengthIsNoOp() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write("anything", 0, 0);
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test(expected = IOException.class)
    public void testWriteStringAfterCloseThrows() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        fw.write("oops", 0, 4);
    }

    // ----------------------------------------------------------------------
    // flush() tests
    // ----------------------------------------------------------------------

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 6);
        fw.write("abc".toCharArray(), 0, 3);
        // No data yet in underlying writer
        assertEquals("", sw.toString());
        fw.flush();
        assertEquals("abc", sw.toString());
    }

    // ----------------------------------------------------------------------
    // close() tests
    // ----------------------------------------------------------------------

    @Test
    public void testCloseFlushesAndPreventsFurtherUse() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write("1234".toCharArray(), 0, 4);
        fw.close(); // should flush "1234"
        assertEquals("1234", sw.toString());

        // Subsequent close is a no‑op (should not throw)
        fw.close();

        // Any further write attempts must fail
        try {
            fw.write('5');
            fail("Expected IOException after close");
        } catch (IOException e) {
            // expected
        }
    }

    @Test
    public void testCloseWhenWriterAlreadyNullIsSafe() throws IOException {
        // Directly instantiate FastWriter and then null out the underlying writer via close,
        // then call close again – should simply return.
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close(); // first close
        // second close must not throw
        fw.close();
    }
}
