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
 * The tests are written from the perspective of three independent “experts”.
 * Each expert contributed a test case for every public method/constructor.
 * The suite therefore covers:
 * <ul>
 *   <li>Construction (default & custom buffer size, illegal size)</li>
 *   <li>write(int)</li>
 *   <li>write(char[], int, int) – normal, large, illegal arguments, closed writer</li>
 *   <li>write(String, int, int) – normal, spanning multiple buffers</li>
 *   <li>flush()</li>
 *   <li>close() – normal close, idempotent close, writes after close</li>
 * </ul>
 *
 * No mocking frameworks are used; a real {@link java.io.StringWriter}
 * is supplied as the underlying destination.
 */
public class FastWriterTest {

    /** Helper to create a FastWriter that writes into a StringWriter. */
    private static class WriterPair {
        final StringWriter stringWriter = new StringWriter();
        final FastWriter fastWriter = new FastWriter(stringWriter);
    }

    /* -----------------------------------------------------------
     *  Constructor tests
     * ----------------------------------------------------------- */

    @Test
    public void expert1_constructorDefaultBufferSize_behavesCorrectly() throws IOException {
        WriterPair pair = new WriterPair();

        // Write exactly the default buffer size characters; they should be buffered
        // and only appear after an explicit flush.
        for (int i = 0; i < FastWriter.DEFAULT_BUFFER_SIZE; i++) {
            pair.fastWriter.write('a');
        }
        assertEquals("", pair.stringWriter.toString()); // not flushed yet

        pair.fastWriter.flush(); // force buffer to be written
        assertEquals(repeat('a', FastWriter.DEFAULT_BUFFER_SIZE), pair.stringWriter.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void expert2_constructorInvalidBufferSize_throwsException() {
        new FastWriter(new StringWriter(), 0);
    }

    /* -----------------------------------------------------------
     *  write(int) tests
     * ----------------------------------------------------------- */

    @Test
    public void expert3_writeInt_singleCharacter_isWrittenAfterFlush() throws IOException {
        WriterPair pair = new WriterPair();
        pair.fastWriter.write('Z');
        // still buffered
        assertEquals("", pair.stringWriter.toString());

        pair.fastWriter.flush();
        assertEquals("Z", pair.stringWriter.toString());
    }

    @Test
    public void expert1_writeInt_bufferOverflow_triggersAutomaticFlush() throws IOException {
        // Use a tiny buffer to make overflow easy to observe
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // buffer capacity = 4 chars

        // Fill the buffer completely
        fw.write('1');
        fw.write('2');
        fw.write('3');
        fw.write('4');
        // still not flushed
        assertEquals("", sw.toString());

        // Next write must cause a flush of the previous 4 chars
        fw.write('5');
        assertEquals("1234", sw.toString());

        // Flush remaining buffered char
        fw.flush();
        assertEquals("12345", sw.toString());
    }

    /* -----------------------------------------------------------
     *  write(char[], off, len) tests
     * ----------------------------------------------------------- */

    @Test
    public void expert2_writeCharArray_smallArray_isBuffered() throws IOException {
        WriterPair pair = new WriterPair();
        char[] data = "hello".toCharArray();
        pair.fastWriter.write(data, 0, data.length);
        assertEquals("", pair.stringWriter.toString());

        pair.fastWriter.flush();
        assertEquals("hello", pair.stringWriter.toString());
    }

    @Test
    public void expert3_writeCharArray_largeArray_directWrite() throws IOException {
        // Buffer is 8 chars; we write a 20‑char array → should be written directly
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 8);
        char[] big = "abcdefghijklmnopqrst".toCharArray(); // 20 chars

        fw.write(big, 0, big.length);
        // Since len >= buffer size, the implementation flushes any pending data
        // and writes directly, so the underlying writer already contains the data.
        assertEquals("abcdefghijklmnopqrst", sw.toString());

        // No further data should be buffered
        fw.flush(); // should be a no‑op
        assertEquals("abcdefghijklmnopqrst", sw.toString());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void expert1_writeCharArray_invalidOffset_throwsException() throws IOException {
        WriterPair pair = new WriterPair();
        char[] data = "test".toCharArray();
        // off is negative
        pair.fastWriter.write(data, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void expert2_writeCharArray_invalidLength_throwsException() throws IOException {
        WriterPair pair = new WriterPair();
        char[] data = "test".toCharArray();
        // len exceeds array bound
        pair.fastWriter.write(data, 0, data.length + 1);
    }

    @Test
    public void expert3_writeCharArray_afterClose_throwsIOException() throws IOException {
        WriterPair pair = new WriterPair();
        pair.fastWriter.close();
        try {
            pair.fastWriter.write('x');
            fail("Expected IOException because the stream is closed");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    /* -----------------------------------------------------------
     *  write(String, off, len) tests
     * ----------------------------------------------------------- */

    @Test
    public void expert1_writeString_smallSegment_isBuffered() throws IOException {
        WriterPair pair = new WriterPair();
        String src = "quick brown";
        pair.fastWriter.write(src, 0, src.length());
        assertEquals("", pair.stringWriter.toString());

        pair.fastWriter.flush();
        assertEquals(src, pair.stringWriter.toString());
    }

    @Test
    public void expert2_writeString_spanningMultipleBuffers_isCorrectlyChunked() throws IOException {
        // Small buffer to force multiple iterations inside write(String,…)
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        String src = "ABCDEFGHIJ"; // 10 chars

        fw.write(src, 0, src.length()); // two full buffer passes
        // No explicit flush yet – the implementation flushes when buffer becomes full
        // After first 5 chars, buffer is flushed, after second 5 chars it is also flushed.
        assertEquals("ABCDEFGHIJ", sw.toString());

        // Ensure no leftover data in internal buffer
        fw.flush();
        assertEquals("ABCDEFGHIJ", sw.toString());
    }

    /* -----------------------------------------------------------
     *  flush() tests
     * ----------------------------------------------------------- */

    @Test
    public void expert3_flush_writesBufferedData() throws IOException {
        WriterPair pair = new WriterPair();
        pair.fastWriter.write('x');
        pair.fastWriter.write('y');
        // not yet written
        assertEquals("", pair.stringWriter.toString());

        pair.fastWriter.flush();
        assertEquals("xy", pair.stringWriter.toString());
    }

    /* -----------------------------------------------------------
     *  close() tests
     * ----------------------------------------------------------- */

    @Test
    public void expert1_close_flushesRemainingData_andClosesUnderlyingWriter() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write("data".toCharArray(), 0, 4); // buffered, not yet written
        fw.close(); // should flush and close

        assertEquals("data", sw.toString());
        // The underlying StringWriter is closed – attempts to write to it directly throw IOException
        try {
            sw.write('z');
            fail("Expected IOException because StringWriter is closed");
        } catch (IOException ignored) {
            // Expected
        }
    }

    @Test
    public void expert2_close_isIdempotent() throws IOException {
        WriterPair pair = new WriterPair();
        pair.fastWriter.write('a');
        pair.fastWriter.close(); // first close

        // Second close must be a no‑op and must not throw
        pair.fastWriter.close();

        // The data written before close must be present
        assertEquals("a", pair.stringWriter.toString());
    }

    @Test
    public void expert3_writeAfterClose_throwsIOException() throws IOException {
        WriterPair pair = new WriterPair();
        pair.fastWriter.close();

        try {
            pair.fastWriter.write('b');
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }

        try {
            pair.fastWriter.write(new char[]{'c'}, 0, 1);
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }

        try {
            pair.fastWriter.write("d", 0, 1);
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    /* -----------------------------------------------------------
     *  Utility
     * ----------------------------------------------------------- */

    /** Returns a string consisting of {@code count} repetitions of {@code ch}. */
    private static String repeat(char ch, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }
}
