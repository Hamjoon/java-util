package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>All public constructors and methods</li>
 *   <li>Normal operation (happy path)</li>
 *   <li>Edge‑cases such as buffer boundaries, zero‑length writes, and very small buffers</li>
 *   <li>Exception handling (invalid arguments, closed stream, illegal buffer size)</li>
 * </ul>
 */
public class FastWriterTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities                                                     */
    /* ---------------------------------------------------------------------- */

    private StringWriter newStringWriter() {
        return new StringWriter();
    }

    private FastWriter newFastWriter(StringWriter sw) {
        return new FastWriter(sw);
    }

    private FastWriter newFastWriter(StringWriter sw, int bufferSize) {
        return new FastWriter(sw, bufferSize);
    }

    /* ---------------------------------------------------------------------- */
    /*  Constructor tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_DefaultBuffer_CreatesWriter() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        fw.write('A');
        fw.flush();
        assertEquals("A", sw.toString());
    }

    @Test
    public void constructor_CustomBufferSize_Valid() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 10);
        fw.write("hello", 0, 5);
        fw.flush();
        assertEquals("hello", sw.toString());
    }

    @Test
    public void constructor_BufferSizeZero_ThrowsIllegalArgumentException() {
        StringWriter sw = newStringWriter();
        try {
            newFastWriter(sw, 0);
            fail("Expected IllegalArgumentException for buffer size <= 0");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Buffer size <= 0"));
        }
    }

    @Test
    public void constructor_BufferSizeNegative_ThrowsIllegalArgumentException() {
        StringWriter sw = newStringWriter();
        try {
            newFastWriter(sw, -5);
            fail("Expected IllegalArgumentException for negative buffer size");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Buffer size <= 0"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  write(int) tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void writeInt_SingleChar_WritesCorrectly() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        fw.write('Z');
        fw.flush();
        assertEquals("Z", sw.toString());
    }

    @Test
    public void writeInt_BufferOverflow_FlushesAutomatically() throws IOException {
        StringWriter sw = newStringWriter();
        // small buffer to force overflow quickly
        FastWriter fw = newFastWriter(sw, 4);
        fw.write('a'); // buffer: a
        fw.write('b'); // buffer: a b
        fw.write('c'); // buffer: a b c
        fw.write('d'); // buffer: a b c d (full)
        // next write should trigger flush of previous 4 chars
        fw.write('e'); // buffer now contains only 'e'
        fw.flush();    // flush remaining 'e'
        assertEquals("abcde", sw.toString());
    }

    @Test
    public void writeInt_AfterClose_ThrowsIOException() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        fw.close();
        try {
            fw.write('X');
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  write(char[], int, int) tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void writeCharArray_FitsInBuffer_WritesCorrectly() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 10);
        char[] data = "hello".toCharArray();
        fw.write(data, 0, data.length);
        fw.flush();
        assertEquals("hello", sw.toString());
    }

    @Test
    public void writeCharArray_LengthEqualsBufferSize_DirectWrite() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 5);
        char[] data = "12345".toCharArray(); // length == buffer size
        fw.write(data, 0, data.length);
        fw.flush();
        assertEquals("12345", sw.toString());
    }

    @Test
    public void writeCharArray_LargerThanBuffer_FlushesAndWritesDirectly() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 4);
        char[] data = "abcdefgh".toCharArray(); // length 8 > buffer 4
        fw.write(data, 0, data.length);
        fw.flush();
        assertEquals("abcdefgh", sw.toString());
    }

    @Test
    public void writeCharArray_ZeroLength_NoEffect() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        char[] data = "nothing".toCharArray();
        fw.write(data, 0, 0); // zero length
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test
    public void writeCharArray_InvalidOffset_ThrowsIndexOutOfBoundsException() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        char[] data = "abc".toCharArray();
        try {
            fw.write(data, -1, 2);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }

    @Test
    public void writeCharArray_InvalidLength_ThrowsIndexOutOfBoundsException() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        char[] data = "abc".toCharArray();
        try {
            fw.write(data, 0, 5);
            fail("Expected IndexOutOfBoundsException for length beyond array");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }

    @Test
    public void writeCharArray_AfterClose_ThrowsIOException() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        fw.close();
        try {
            fw.write("test".toCharArray(), 0, 4);
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  write(String, int, int) tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void writeString_FitsInBuffer_WritesCorrectly() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 20);
        fw.write("quick", 0, 5);
        fw.flush();
        assertEquals("quick", sw.toString());
    }

    @Test
    public void writeString_ExactlyFillsBuffer_TriggersFlush() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 5);
        fw.write("hello", 0, 5); // fills buffer exactly, should flush automatically
        // No explicit flush needed; buffer should be empty now
        assertEquals("hello", sw.toString());
    }

    @Test
    public void writeString_MediumLength_UsesAllPaths() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 4);
        // 10 characters => 2 full buffer chunks (4+4) and a final fragment (2)
        fw.write("ABCDEFGHIJ", 0, 10);
        fw.flush(); // flush any remaining fragment
        assertEquals("ABCDEFGHIJ", sw.toString());
    }

    @Test
    public void writeString_LargeMultipleBuffers() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 3);
        String data = "123456789012345"; // 15 chars, 5 full buffers of size 3
        fw.write(data, 0, data.length());
        fw.flush();
        assertEquals(data, sw.toString());
    }

    @Test
    public void writeString_ZeroLength_NoEffect() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        fw.write("", 0, 0);
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test
    public void writeString_AfterClose_ThrowsIOException() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        fw.close();
        try {
            fw.write("oops", 0, 4);
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  flush() tests                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void flush_WritesBufferedData() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 10);
        fw.write("partial", 0, 7); // stays in buffer
        fw.flush();                // should push "partial" to underlying writer
        assertEquals("partial", sw.toString());
    }

    @Test
    public void flush_AfterClose_NoException() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        fw.close();
        // flush after close should be a no‑op (close already flushed)
        fw.flush();
        // No exception means test passes
    }

    /* ---------------------------------------------------------------------- */
    /*  close() tests                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void close_FlushesRemainingDataAndClosesUnderlyingWriter() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 10);
        fw.write("still buffered", 0, 14);
        fw.close(); // should flush the buffered data
        assertEquals("still buffered", sw.toString());

        // Subsequent close should be safe and idempotent
        fw.close(); // no exception expected
    }

    @Test
    public void close_MultipleCalls_Idempotent() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        fw.close();
        // second close must not throw
        fw.close();
    }

    @Test
    public void close_AfterAlreadyClosed_WritesNoFurtherData() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw);
        fw.close();
        try {
            fw.write('X');
            fail("Expected IOException after close");
        } catch (IOException ignored) {
        }
        // The underlying writer should remain unchanged
        assertEquals("", sw.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional edge case: very small buffer (size = 1)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void tinyBuffer_SequentialWrites_AllDataPreserved() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 1); // buffer can hold only one char
        fw.write('a');
        fw.write('b');
        fw.write('c');
        fw.flush();
        assertEquals("abc", sw.toString());
    }

    @Test
    public void tinyBuffer_WriteString_MultipleFlushes() throws IOException {
        StringWriter sw = newStringWriter();
        FastWriter fw = newFastWriter(sw, 1);
        fw.write("xyz", 0, 3); // each char forces a flush
        fw.flush();
        assertEquals("xyz", sw.toString());
    }
}
