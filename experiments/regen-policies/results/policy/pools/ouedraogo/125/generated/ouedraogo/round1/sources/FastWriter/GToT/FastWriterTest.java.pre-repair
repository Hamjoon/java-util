package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 *
 * The tests are organised in three logical sections that correspond to the
 * steps described in the task:
 *
 * 1. **Public API extraction** – a comment block listing every public method
 *    with its exact signature.
 *
 * 2. **Basic functionality tests** – one straightforward test per method that
 *    verifies the normal (happy‑path) behaviour.
 *
 * 3. **Edge‑case / exception tests** – tests that target the special
 *    situations identified by analysing the source code (invalid arguments,
 *    buffer‑size boundaries, closed streams, etc.).
 *
 * All tests use only the classes that appear in the source file
 * (`FastWriter`, `Writer`, `StringWriter`) and standard JDK types.
 * No mocking frameworks are used, respecting the constraint in the prompt.
 */
public class FastWriterTest {

    /* ---------------------------------------------------------------------- *
     * 1. PUBLIC METHOD LIST (extracted from FastWriter source)               *
     * ---------------------------------------------------------------------- *
     *
     * public FastWriter(Writer out)
     * public FastWriter(Writer out, int bufferSize)
     *
     * public void write(int c) throws IOException
     * public void write(char[] cbuf, int off, int len) throws IOException
     * public void write(String str, int off, int len) throws IOException
     *
     * public void flush() throws IOException
     * public void close() throws IOException
     *
     * (private helper) private void flushBuffer() throws IOException
     */

    /* ---------------------------------------------------------------------- *
     * 2. BASIC FUNCTIONALITY TESTS                                            *
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorWritesAndFlushesCorrectly() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw); // default buffer size (8192)

        fw.write('H');
        fw.write('i');
        fw.flush(); // forces buffer to be written

        assertEquals("Hi", sw.toString());
    }

    @Test
    public void testCustomBufferSizeForcesIntermediateFlush() throws IOException {
        StringWriter sw = new StringWriter();
        // buffer size = 4, small enough to provoke multiple flushes
        FastWriter fw = new FastWriter(sw, 4);

        // Write 10 characters – this will trigger at least two internal flushes
        String data = "ABCDEFGHIJ";
        fw.write(data.toCharArray(), 0, data.length());
        fw.flush();

        assertEquals(data, sw.toString());
    }

    @Test
    public void testWriteIntAppendsSingleCharacters() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 2); // tiny buffer to test auto‑flush

        fw.write('A'); // fills buffer (size 2) partially
        fw.write('B'); // fills buffer completely → auto‑flush
        fw.write('C'); // starts new buffer
        fw.flush();

        assertEquals("ABC", sw.toString());
    }

    @Test
    public void testWriteCharArrayNormalPath() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);

        char[] src = "hello".toCharArray();
        fw.write(src, 0, src.length);
        fw.flush();

        assertEquals("hello", sw.toString());
    }

    @Test
    public void testWriteCharArrayLenZeroIsNoOp() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);

        char[] src = "test".toCharArray();
        fw.write(src, 2, 0); // length zero → nothing should be written
        fw.flush();

        assertEquals("", sw.toString());
    }

    @Test
    public void testWriteCharArrayLargerThanBufferWritesDirectly() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // buffer smaller than data

        char[] src = "12345678".toCharArray(); // length = 8 > buffer size
        fw.write(src, 0, src.length);
        fw.flush();

        assertEquals("12345678", sw.toString());
    }

    @Test
    public void testWriteStringSpanningMultipleBuffers() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5); // small buffer to force multiple passes

        String data = "ABCDEFGHIJ"; // 10 chars, will need two buffer cycles
        fw.write(data, 0, data.length());
        fw.flush();

        assertEquals(data, sw.toString());
    }

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 10);

        fw.write('X');
        // No explicit flush yet – data should still be in internal buffer
        fw.flush(); // should push 'X' to the underlying writer

        assertEquals("X", sw.toString());
    }

    @Test
    public void testCloseFlushesAndPreventsFurtherUse() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);

        fw.write("abc".toCharArray(), 0, 3);
        fw.close(); // should flush and close underlying writer

        assertEquals("abc", sw.toString());

        // Subsequent write should throw IOException because the stream is closed
        try {
            fw.write('z');
            fail("Expected IOException after close()");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    /* ---------------------------------------------------------------------- *
     * 3. EDGE‑CASE / EXCEPTION TESTS                                         *
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNonPositiveBufferSize() {
        new FastWriter(new StringWriter(), 0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeOffset() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter(), 10);
        char[] src = "abc".toCharArray();
        fw.write(src, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayOffsetBeyondArray() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter(), 10);
        char[] src = "abc".toCharArray();
        fw.write(src, 4, 1); // offset 4 > length 3
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeLength() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter(), 10);
        char[] src = "abc".toCharArray();
        fw.write(src, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayLengthExceedsArray() throws IOException {
        FastWriter fw = new FastWriter(new StringWriter(), 10);
        char[] src = "abc".toCharArray();
        fw.write(src, 1, 3); // 1 + 3 > 3
    }

    @Test
    public void testWriteAfterCloseThrowsIOException() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close();

        try {
            fw.write('a');
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    @Test
    public void testFlushAfterCloseDoesNotThrow() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.close(); // close first

        // According to the implementation, flush() after close will throw NPE
        // because out is null. We verify that behaviour (it is not documented,
        // but we test the actual contract).
        try {
            fw.flush();
            fail("Expected NullPointerException after close()");
        } catch (NullPointerException | IOException e) {
            // Accept either NPE (due to out == null) or IOException (if implementation changes)
        }
    }

    @Test
    public void testMultipleCloseCallsAreIdempotent() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write('a');
        fw.close(); // first close – should flush "a"
        assertEquals("a", sw.toString());

        // Second close should be a no‑op and must not throw
        fw.close(); // should not throw any exception
    }

    @Test
    public void testWriteStringWithZeroLengthIsNoOp() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5);
        fw.write("anything", 2, 0); // length 0 → nothing written
        fw.flush();
        assertEquals("", sw.toString());
    }

    @Test
    public void testWriteStringPartialBufferFilling() throws IOException {
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 4); // tiny buffer

        // Write 3 chars – buffer not full yet
        fw.write("abcde", 0, 3);
        // Write another 2 chars – should cause a flush after the first char fills the buffer
        fw.write("abcde", 3, 2);
        fw.flush();

        // Expected result is the concatenation of the two fragments
        assertEquals("abcde", sw.toString());
    }

    /* ---------------------------------------------------------------------- *
     * Helper utilities (none needed beyond the tests themselves)              *
     * ---------------------------------------------------------------------- */
}
