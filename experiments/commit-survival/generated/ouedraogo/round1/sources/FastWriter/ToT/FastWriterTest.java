package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Constructor validation (default size, custom size, illegal size)</li>
 *   <li>{@code write(int)}</li>
 *   <li>{@code write(char[], int, int)} – normal, large, zero‑length and out‑of‑bounds cases</li>
 *   <li>{@code write(String, int, int)} – spanning multiple buffers and edge offsets</li>
 *   <li>{@code flush()} – buffer is correctly flushed to the underlying writer</li>
 *   <li>{@code close()} – flushes, releases resources and prevents further writes</li>
 * </ul>
 *
 * Only standard JDK classes and the allowed imports are used.
 */
public class FastWriterTest {

    /** Helper that creates a FastWriter wrapping a fresh StringWriter. */
    private static FastWriter newFastWriter(int bufferSize) {
        return new FastWriter(new StringWriter(), bufferSize);
    }

    @Test
    public void constructor_DefaultBufferSize_ShouldCreateWriter() {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        // No exception means success; we also verify that a write works.
        try {
            fw.write('a');
            fw.flush();
        } catch (IOException e) {
            fail("Unexpected IOException: " + e.getMessage());
        }
        assertEquals("a", sw.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_NonPositiveBufferSize_ShouldThrow() {
        new FastWriter(new StringWriter(), 0);
    }

    @Test
    public void writeInt_SingleChar_ShouldBufferAndFlushOnDemand() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // small buffer to force flush
        fw.write('h');
        fw.write('e');
        fw.write('l');
        // At this point buffer not yet flushed
        assertEquals("", sw.toString());

        fw.write('l'); // buffer reaches capacity, should auto‑flush
        // The first four chars should now be in the underlying writer
        assertEquals("hell", sw.toString());

        fw.write('o'); // starts new buffer
        fw.flush();
        assertEquals("hello", sw.toString());
    }

    @Test
    public void writeCharArray_SmallChunk_ShouldBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        char[] data = "abc".toCharArray();
        fw.write(data, 0, data.length);
        // Not flushed yet
        assertEquals("", sw.toString());

        fw.flush();
        assertEquals("abc", sw.toString());
    }

    @Test
    public void writeCharArray_LargeChunk_ShouldBypassBuffer() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5); // buffer smaller than data
        char[] data = "ABCDEFGHIJ".toCharArray(); // length 10 > buffer size
        fw.write(data, 0, data.length);
        // Direct write should have occurred; buffer is empty
        assertEquals("ABCDEFGHIJ", sw.toString());
    }

    @Test
    public void writeCharArray_ZeroLength_ShouldDoNothing() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        char[] data = "xyz".toCharArray();
        fw.write(data, 1, 0); // length 0
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeCharArray_InvalidOffsets_ShouldThrow() throws IOException {
        FastWriter fw = newFastWriter(10);
        char[] data = "test".toCharArray();
        fw.write(data, -1, 2); // negative offset
    }

    @Test
    public void writeString_SpanningMultipleBuffers_ShouldFlushCorrectly() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // very small buffer
        String source = "ABCDEFGHIJ"; // 10 chars
        fw.write(source, 0, source.length());
        // At this point the writer may have flushed several times; verify final output
        fw.flush();
        assertEquals(source, sw.toString());
    }

    @Test
    public void writeString_PartialOffsets_ShouldWriteSubset() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);
        String source = "HelloWorld";
        fw.write(source, 5, 5); // write "World"
        fw.flush();
        assertEquals("World", sw.toString());
    }

    @Test
    public void flush_ShouldWriteBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        fw.write('X');
        fw.write('Y');
        // Not flushed yet
        assertEquals("", sw.toString());

        fw.flush();
        assertEquals("XY", sw.toString());
    }

    @Test
    public void close_ShouldFlushAndPreventFurtherWrites() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4);
        fw.write('a');
        fw.write('b');
        fw.close(); // should flush "ab"
        assertEquals("ab", sw.toString());

        // Subsequent close is a no‑op
        fw.close();
        assertEquals("ab", sw.toString());

        // Any further write must fail with IOException
        try {
            fw.write('c');
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    @Test
    public void writeAfterClose_ShouldThrowIOException() throws IOException {
        FastWriter fw = newFastWriter(10);
        fw.close();
        try {
            fw.write('z');
            fail("Expected IOException because writer is closed");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    @Test
    public void writeCharArray_ExactBufferFit_ShouldTriggerFlushOnNextWrite() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 3);
        char[] data = "abc".toCharArray(); // fills buffer exactly
        fw.write(data, 0, data.length);
        // Buffer is full but not yet flushed
        assertEquals("", sw.toString());

        // Next write forces flush of previous content
        fw.write('d');
        assertEquals("abcd", sw.toString());
    }
}
