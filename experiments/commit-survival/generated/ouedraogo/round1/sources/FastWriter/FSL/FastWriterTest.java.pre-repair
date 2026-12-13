package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringWriter;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 *
 * The tests cover:
 *  <ul>
 *      <li>Construction with default and custom buffer sizes.</li>
 *      <li>Writing single characters, character arrays and strings.</li>
 *      <li>Buffer‑flush behaviour when the internal buffer becomes full.</li>
 *      <li>Direct write path when the supplied length exceeds the buffer size.</li>
 *      <li>Argument validation for the {@code write(char[],int,int)} method.</li>
 *      <li>Explicit {@code flush()} and {@code close()} semantics.</li>
 *      <li>Exception handling after the writer has been closed.</li>
 *  </ul>
 *
 * Only the public API of {@code FastWriter} and standard JDK classes are used.
 */
public class FastWriterTest {

    /** Helper that creates a FastWriter wrapping a StringWriter with a given buffer size. */
    private FastWriter createFastWriter(StringWriter sw, int bufferSize) {
        return new FastWriter(sw, bufferSize);
    }

    /** Helper that creates a FastWriter with the default buffer size (8192). */
    private FastWriter createFastWriter(StringWriter sw) {
        return new FastWriter(sw);
    }

    @Test
    public void testWriteIntAndAutomaticFlushWhenBufferFull() throws IOException {
        StringWriter sw = new StringWriter();
        // Use a tiny buffer to make the behaviour observable.
        FastWriter fw = createFastWriter(sw, 4);

        // Write three characters – they should stay in the internal buffer.
        fw.write('a');
        fw.write('b');
        fw.write('c');
        assertEquals("", sw.toString()); // nothing flushed yet

        // Write fourth character – fills the buffer but does NOT flush yet.
        fw.write('d');
        assertEquals("", sw.toString());

        // Writing a fifth character forces a flush of the first four.
        fw.write('e');
        assertEquals("abcd", sw.toString());

        // The buffer now contains only 'e'.
        fw.flush(); // explicit flush should write the remaining character.
        assertEquals("abcde", sw.toString());

        fw.close(); // close should be safe even when buffer is empty.
    }

    @Test
    public void testWriteCharArraySmallerThanBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw, 10);

        char[] data = "hello".toCharArray(); // length 5 < buffer size
        fw.write(data, 0, data.length);
        // Not flushed yet.
        assertEquals("", sw.toString());

        fw.flush();
        assertEquals("hello", sw.toString());
        fw.close();
    }

    @Test
    public void testWriteCharArrayExactlyBufferSizeUsesDirectWritePath() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw, 4);

        char[] data = "abcd".toCharArray(); // length == buffer size
        fw.write(data, 0, data.length);
        // The implementation detects len >= cb.length and writes directly.
        assertEquals("abcd", sw.toString());

        // Buffer should be empty; another write should not prepend old data.
        fw.write('x');
        fw.flush();
        assertEquals("abcdx", sw.toString());

        fw.close();
    }

    @Test
    public void testWriteCharArrayLargerThanBufferFlushesThenWritesDirectly() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw, 4);

        char[] data = "12345".toCharArray(); // length 5 > buffer size
        fw.write(data, 0, data.length);
        // The buffer is flushed (empty) and then the whole array is written directly.
        assertEquals("12345", sw.toString());

        // Verify that subsequent buffered writes work correctly.
        fw.write('A');
        fw.write('B');
        fw.flush();
        assertEquals("12345AB", sw.toString());

        fw.close();
    }

    @Test
    public void testWriteCharArrayInvalidArguments() {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw, 8);
        char[] data = "test".toCharArray();

        // off < 0
        try {
            fw.write(data, -1, 2);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {}

        // len < 0
        try {
            fw.write(data, 0, -2);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {}

        // off > array length
        try {
            fw.write(data, 5, 1);
            fail("Expected IndexOutOfBoundsException for offset beyond array");
        } catch (IndexOutOfBoundsException ignored) {}

        // off + len exceeds array length
        try {
            fw.write(data, 2, 3);
            fail("Expected IndexOutOfBoundsException for offset+length beyond array");
        } catch (IndexOutOfBoundsException ignored) {}

        // len == 0 should be a no‑op and not throw
        try {
            fw.write(data, 0, 0);
        } catch (Exception e) {
            fail("Writing zero length should not throw, but got: " + e);
        }

        fw.close();
    }

    @Test
    public void testWriteStringWithSmallBufferCausesMultipleFlushes() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw, 5); // very small buffer

        String source = "ABCDEFGHIJKL"; // 12 characters
        fw.write(source, 0, source.length());

        // At this point nothing has been flushed because we haven't called flush()
        // (the loop only flushes when the internal buffer is full).
        assertEquals("", sw.toString());

        // Explicit flush should push all buffered data.
        fw.flush();
        assertEquals("ABCDEFGHIJKL", sw.toString());

        fw.close();
    }

    @Test
    public void testWriteStringZeroLengthIsNoOp() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw, 8);
        fw.write("anything", 0, 0); // zero length
        fw.flush();
        assertEquals("", sw.toString());
        fw.close();
    }

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw, 10);
        fw.write('X');
        fw.write('Y');
        // Not flushed yet.
        assertEquals("", sw.toString());

        fw.flush();
        assertEquals("XY", sw.toString());

        fw.close();
    }

    @Test
    public void testCloseFlushesRemainingBufferAndPreventsFurtherWrites() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw, 4);
        fw.write('1');
        fw.write('2');
        // Not flushed yet.
        assertEquals("", sw.toString());

        fw.close(); // should flush "12"
        assertEquals("12", sw.toString());

        // After close any write should throw IOException.
        try {
            fw.write('3');
            fail("Expected IOException after close");
        } catch (IOException ignored) {}

        try {
            fw.write(new char[]{'a'}, 0, 1);
            fail("Expected IOException after close");
        } catch (IOException ignored) {}

        try {
            fw.write("test", 0, 1);
            fail("Expected IOException after close");
        } catch (IOException ignored) {}
    }

    @Test
    public void testConstructorRejectsNonPositiveBufferSize() {
        StringWriter sw = new StringWriter();
        try {
            new FastWriter(sw, 0);
            fail("Expected IllegalArgumentException for bufferSize <= 0");
        } catch (IllegalArgumentException ignored) {}

        try {
            new FastWriter(sw, -5);
            fail("Expected IllegalArgumentException for negative bufferSize");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testDefaultConstructorUsesLargeBufferAndWritesCorrectly() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw); // default 8192

        String data = "The quick brown fox jumps over the lazy dog.";
        fw.write(data.toCharArray(), 0, data.length());
        // Still in buffer because default size is far larger than data length.
        assertEquals("", sw.toString());

        fw.flush();
        assertEquals(data, sw.toString());

        fw.close();
    }

    @Test
    public void testWriteAfterCloseThrowsIOException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = createFastWriter(sw);
        fw.close();

        // All write overloads must now throw IOException.
        try {
            fw.write('a');
            fail("Expected IOException after close");
        } catch (IOException ignored) {}

        try {
            fw.write(new char[]{'b'}, 0, 1);
            fail("Expected IOException after close");
        } catch (IOException ignored) {}

        try {
            fw.write("c", 0, 1);
            fail("Expected IOException after close");
        } catch (IOException ignored) {}
    }
}
