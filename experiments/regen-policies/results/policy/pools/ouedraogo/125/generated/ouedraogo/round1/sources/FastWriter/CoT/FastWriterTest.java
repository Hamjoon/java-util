package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 *
 * <p>The test suite is built in the following steps:</p>
 * <ol>
 *   <li>List all public constructors and methods.</li>
 *   <li>Provide a basic “happy‑path” test for each method.</li>
 *   <li>Identify edge‑cases and exception scenarios (invalid arguments,
 *       buffer overflow, closed stream, etc.).</li>
 *   <li>Write dedicated tests for those edge‑cases.</li>
 *   <li>Combine everything into a single runnable test class.</li>
 * </ol>
 *
 * <p>All tests use a real {@link java.io.StringWriter} as the underlying
 * {@link java.io.Writer} so no mocking frameworks are required.</p>
 */
public class FastWriterTest {

    // -----------------------------------------------------------------------
    // 1. Public constructors and methods of FastWriter
    // -----------------------------------------------------------------------
    // Constructors
    //   FastWriter(Writer out)
    //   FastWriter(Writer out, int bufferSize)
    //
    // Public methods
    //   void write(int c) throws IOException
    //   void write(char[] cbuf, int off, int len) throws IOException
    //   void write(String str, int off, int len) throws IOException
    //   void flush() throws IOException
    //   void close() throws IOException
    // -----------------------------------------------------------------------

    private StringWriter backing;
    private FastWriter writer;

    @Before
    public void setUp() {
        backing = new StringWriter();
        // default buffer size (8192) is fine for most tests; a small buffer
        // will be created explicitly where needed.
        writer = new FastWriter(backing);
    }

    @After
    public void tearDown() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }

    // -----------------------------------------------------------------------
    // 2. Basic “happy‑path” tests
    // -----------------------------------------------------------------------

    @Test
    public void testWriteIntSingleChar() throws IOException {
        writer.write('A');
        writer.flush();                 // force buffer to underlying writer
        assertEquals("A", backing.toString());
    }

    @Test
    public void testWriteCharArrayWithinBuffer() throws IOException {
        char[] data = "hello".toCharArray();
        writer.write(data, 0, data.length);
        writer.flush();
        assertEquals("hello", backing.toString());
    }

    @Test
    public void testWriteCharArrayWithOffsetAndLength() throws IOException {
        char[] data = "abcdefghijklmnopqrstuvwxyz".toCharArray();
        // write "defgh"
        writer.write(data, 3, 5);
        writer.flush();
        assertEquals("defgh", backing.toString());
    }

    @Test
    public void testWriteStringWithinBuffer() throws IOException {
        writer.write("FastWriter", 0, "FastWriter".length());
        writer.flush();
        assertEquals("FastWriter", backing.toString());
    }

    @Test
    public void testWriteStringWithOffsetAndLength() throws IOException {
        writer.write("0123456789", 2, 5); // "23456"
        writer.flush();
        assertEquals("23456", backing.toString());
    }

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        writer.write('X');
        writer.flush();
        assertEquals("X", backing.toString());
    }

    @Test
    public void testCloseFlushesAndCloses() throws IOException {
        writer.write("beforeClose");
        writer.close();                     // should flush automatically
        assertEquals("beforeClose", backing.toString());
        // After close, the underlying StringWriter is still usable,
        // but FastWriter must refuse further operations.
        try {
            writer.write('Y');
            fail("Expected IOException after close");
        } catch (IOException expected) {
            // expected
        }
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case & exception tests
    // -----------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroBufferSize() {
        new FastWriter(new StringWriter(), 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeBufferSize() {
        new FastWriter(new StringWriter(), -10);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeOffset() throws IOException {
        char[] data = "abc".toCharArray();
        writer.write(data, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayOffsetBeyondArray() throws IOException {
        char[] data = "abc".toCharArray();
        writer.write(data, data.length + 1, 0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeLength() throws IOException {
        char[] data = "abc".toCharArray();
        writer.write(data, 0, -5);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayLengthExceedsArray() throws IOException {
        char[] data = "abc".toCharArray();
        writer.write(data, 1, 5); // 1+5 > data.length
    }

    @Test
    public void testWriteCharArrayLengthZeroNoOp() throws IOException {
        char[] data = "nothing".toCharArray();
        writer.write(data, 2, 0); // should do nothing, no exception
        writer.flush();
        assertEquals("", backing.toString());
    }

    @Test
    public void testWriteCharArrayLargerThanBufferTriggersDirectWrite() throws IOException {
        // Create a writer with a tiny buffer so that the array is larger.
        FastWriter smallBufWriter = new FastWriter(new StringWriter(), 4);
        char[] big = "ABCDEFGHIJ".toCharArray(); // length 10 > buffer size 4

        // Direct write should happen; after flush we must see the whole string.
        smallBufWriter.write(big, 0, big.length);
        smallBufWriter.flush();

        // Retrieve the underlying StringWriter via reflection (since we cannot
        // access the private field directly). For simplicity we use the same
        // StringWriter instance we passed in.
        StringWriter underlying = (StringWriter) ((FastWriter) smallBufWriter).out;
        assertEquals("ABCDEFGHIJ", underlying.toString());

        smallBufWriter.close();
    }

    @Test
    public void testWriteStringSpanningMultipleFlushes() throws IOException {
        // Force multiple internal flushes by using a tiny buffer.
        FastWriter tinyWriter = new FastWriter(new StringWriter(), 3);
        String data = "ABCDEFGHIJ"; // 10 chars, will need several flushes

        tinyWriter.write(data, 0, data.length());
        tinyWriter.flush();

        StringWriter underlying = (StringWriter) ((FastWriter) tinyWriter).out;
        assertEquals(data, underlying.toString());

        tinyWriter.close();
    }

    @Test
    public void testWriteAfterCloseThrowsIOException() throws IOException {
        writer.close();
        try {
            writer.write('Z');
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastWriter stream is closed"));
        }
    }

    @Test
    public void testFlushAfterCloseIsNoOp() throws IOException {
        writer.close();
        // flush after close should not throw, just be a no‑op.
        writer.flush();
    }

    @Test
    public void testCloseIdempotent() throws IOException {
        writer.close();
        // second close must not throw.
        writer.close();
    }

    // -----------------------------------------------------------------------
    // 4. Helper to expose the private 'out' field for a few tests that need
    //    direct inspection of the underlying writer.  Reflection is used only
    //    inside the test suite; production code does not depend on it.
    // -----------------------------------------------------------------------
    private Writer getUnderlyingWriter(FastWriter fw) throws Exception {
        java.lang.reflect.Field f = FastWriter.class.getDeclaredField("out");
        f.setAccessible(true);
        return (Writer) f.get(fw);
    }
}
