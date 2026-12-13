package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringWriter;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>All public constructors and methods.</li>
 *   <li>Typical usage scenarios.</li>
 *   <li>Edge‑case handling (invalid arguments, buffer limits, closed streams).</li>
 *   <li>Exception paths.</li>
 * </ul>
 */
public class FastWriterTest {

    /** Helper to create a FastWriter with a tiny buffer for easier edge‑case testing. */
    private FastWriter createFastWriter(StringWriter backing, int bufferSize) {
        return new FastWriter(backing, bufferSize);
    }

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorWithDefaultBuffer() {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        // No exception means success; write a small amount and flush to ensure it works.
        try {
            fw.write('a');
            fw.flush();
            assertEquals("a", sw.toString());
        } catch (IOException e) {
            fail("Unexpected IOException: " + e.getMessage());
        }
    }

    @Test
    public void testConstructorWithCustomBuffer() {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 16);
        try {
            fw.write("hello".toCharArray(), 0, 5);
            fw.flush();
            assertEquals("hello", sw.toString());
        } catch (IOException e) {
            fail("Unexpected IOException: " + e.getMessage());
        }
    }

    @Test
    public void testConstructorInvalidBufferSize() {
        StringWriter sw = new StringWriter();
        try {
            new FastWriter(sw, 0);
            fail("Expected IllegalArgumentException for buffer size 0");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            new FastWriter(sw, -10);
            fail("Expected IllegalArgumentException for negative buffer size");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    // -------------------------------------------------------------------------
    // write(int) tests
    // -------------------------------------------------------------------------

    @Test
    public void testWriteIntSingleCharacter() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        fw.write('Z');
        fw.flush();
        assertEquals("Z", sw.toString());
    }

    @Test
    public void testWriteIntBufferOverflowTriggersFlush() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // tiny buffer
        // Fill the buffer completely
        fw.write('a');
        fw.write('b');
        fw.write('c');
        fw.write('d'); // buffer now full, not yet flushed
        // Next write should cause an automatic flush before storing the new char
        fw.write('e');
        fw.flush();
        assertEquals("abcde", sw.toString());
    }

    @Test
    public void testWriteIntAfterCloseThrowsIOException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        try {
            fw.write('x');
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            // expected
        }
    }

    // -------------------------------------------------------------------------
    // write(char[], int, int) tests
    // -------------------------------------------------------------------------

    @Test
    public void testWriteCharArraySimple() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        char[] data = "hello".toCharArray();
        fw.write(data, 0, data.length);
        fw.flush();
        assertEquals("hello", sw.toString());
    }

    @Test
    public void testWriteCharArrayZeroLengthDoesNothing() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        char[] data = "world".toCharArray();
        fw.write(data, 0, 0); // len == 0
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test
    public void testWriteCharArrayInvalidOffsets() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        char[] data = "abc".toCharArray();
        // Negative offset
        try {
            fw.write(data, -1, 2);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
        // Offset beyond array length
        try {
            fw.write(data, 4, 1);
            fail("Expected IndexOutOfBoundsException for offset beyond array");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
        // Negative length
        try {
            fw.write(data, 0, -2);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
        // Offset+len exceeds array length
        try {
            fw.write(data, 1, 3);
            fail("Expected IndexOutOfBoundsException for offset+len overflow");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testWriteCharArrayLenGreaterThanBufferDirectWrite() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // buffer size 4
        char[] data = "abcdefgh".toCharArray(); // length 8 > buffer
        fw.write(data, 0, data.length);
        // Since len >= buffer size, FastWriter should have flushed buffer (empty) and
        // written directly to the underlying writer.
        fw.flush(); // ensure any pending data (none) is flushed
        assertEquals("abcdefgh", sw.toString());
    }

    @Test
    public void testWriteCharArraySpanningMultipleBuffers() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5); // small buffer
        char[] data = "123456789".toCharArray(); // 9 chars
        // First write 3 chars, stays in buffer
        fw.write(data, 0, 3);
        // Second write 4 chars, triggers flush because buffer would overflow
        fw.write(data, 3, 4);
        // At this point, "1234567" should have been flushed, 1 char left in buffer ("8")
        fw.write(data, 7, 2); // write remaining "89"
        fw.flush();
        assertEquals("123456789", sw.toString());
    }

    // -------------------------------------------------------------------------
    // write(String, int, int) tests
    // -------------------------------------------------------------------------

    @Test
    public void testWriteStringSimple() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        fw.write("hello world", 0, 11);
        fw.flush();
        assertEquals("hello world", sw.toString());
    }

    @Test
    public void testWriteStringSpanningMultipleBuffers() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // tiny buffer
        fw.write("ABCDEFGHIJ", 0, 10); // 10 chars, will require multiple flushes
        fw.flush();
        assertEquals("ABCDEFGHIJ", sw.toString());
    }

    @Test
    public void testWriteStringPartialUpdates() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write("abcde", 0, 5); // fills buffer exactly, should not flush yet
        fw.write("f", 0, 1);    // causes flush then writes 'f' into empty buffer
        fw.flush();
        assertEquals("abcdef", sw.toString());
    }

    // -------------------------------------------------------------------------
    // flush() tests
    // -------------------------------------------------------------------------

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 6);
        fw.write("123".toCharArray(), 0, 3); // buffered
        fw.flush(); // should push "123" to the underlying writer
        assertEquals("123", sw.toString());
    }

    @Test
    public void testFlushAfterCloseThrowsNullPointerException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        try {
            fw.flush();
            fail("Expected NullPointerException when flushing after close");
        } catch (NullPointerException e) {
            // Expected because out is set to null in close()
        }
    }

    // -------------------------------------------------------------------------
    // close() tests
    // -------------------------------------------------------------------------

    @Test
    public void testCloseFlushesRemainingDataAndPreventsFurtherWrites() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write("XYZ".toCharArray(), 0, 3); // buffered but not yet flushed
        fw.close(); // should flush "XYZ"
        assertEquals("XYZ", sw.toString());

        // Subsequent write attempts must fail
        try {
            fw.write('A');
            fail("Expected IOException after close");
        } catch (IOException e) {
            // expected
        }
    }

    @Test
    public void testCloseIsIdempotent() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close(); // first close
        // second close should be a no‑op and not throw
        fw.close();
    }

    @Test
    public void testCloseWhenOutIsAlreadyNullDoesNothing() throws IOException {
        // Simulate a FastWriter that has already been closed by manually nulling the field via reflection.
        // Since we cannot access private fields directly, we simply call close twice and verify no exception.
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();
        // second close should be safe
        fw.close(); // no exception expected
    }
}
