package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.Writer;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastWriter}.
 * The tests cover construction, all overloads of {@code write},
 * buffer flushing behaviour, and proper handling of close/exception cases.
 */
public class FastWriterTest {

    /**
     * Simple {@link Writer} implementation that records written characters
     * and whether {@code close()} has been invoked.  Used to verify that
     * {@code FastWriter} forwards data correctly and respects the closed state.
     */
    private static class TestWriter extends Writer {
        private final StringBuilder sb = new StringBuilder();
        private boolean closed = false;

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            if (closed) {
                throw new IOException("Underlying writer is closed");
            }
            sb.append(cbuf, off, len);
        }

        @Override
        public void flush() throws IOException {
            if (closed) {
                throw new IOException("Underlying writer is closed");
            }
            // No-op for StringBuilder based writer
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }

        public String getContent() {
            return sb.toString();
        }

        public boolean isClosed() {
            return closed;
        }
    }

    // -----------------------------------------------------------------
    // Constructor validation
    // -----------------------------------------------------------------

    @Test
    public void testDefaultConstructorCreatesWriter() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw);
        fw.write('A');
        fw.flush();
        assertEquals("A", tw.getContent());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNonPositiveBufferSize() {
        new FastWriter(new TestWriter(), 0);
    }

    // -----------------------------------------------------------------
    // write(int) – single character handling
    // -----------------------------------------------------------------

    @Test
    public void testWriteIntSingleChar() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 4); // small buffer to force flush later
        fw.write('x');
        // not flushed yet – underlying writer should still be empty
        assertEquals("", tw.getContent());

        fw.flush(); // explicit flush
        assertEquals("x", tw.getContent());
    }

    @Test
    public void testWriteIntBufferOverflowTriggersFlush() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 3); // buffer size 3
        fw.write('a');
        fw.write('b');
        fw.write('c'); // buffer now full
        // next write forces a flush of the previous three chars
        fw.write('d');
        // At this point the first three chars have been flushed
        assertEquals("abc", tw.getContent());
        fw.flush();
        assertEquals("abcd", tw.getContent());
    }

    @Test
    public void testWriteIntAfterCloseThrowsIOException() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw);
        fw.close();
        try {
            fw.write('z');
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    // write(char[], int, int) – array handling
    // -----------------------------------------------------------------

    @Test
    public void testWriteCharArrayNormal() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 10);
        char[] data = "hello".toCharArray();
        fw.write(data, 0, data.length);
        fw.flush();
        assertEquals("hello", tw.getContent());
    }

    @Test
    public void testWriteCharArrayZeroLengthDoesNothing() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw);
        char[] data = "nothing".toCharArray();
        fw.write(data, 2, 0); // len == 0
        fw.flush();
        assertEquals("", tw.getContent());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayNegativeOffset() throws IOException {
        FastWriter fw = new FastWriter(new TestWriter());
        char[] data = "abc".toCharArray();
        fw.write(data, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayOffsetBeyondLength() throws IOException {
        FastWriter fw = new FastWriter(new TestWriter());
        char[] data = "abc".toCharArray();
        fw.write(data, 4, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteCharArrayLengthBeyondArray() throws IOException {
        FastWriter fw = new FastWriter(new TestWriter());
        char[] data = "abc".toCharArray();
        fw.write(data, 1, 5);
    }

    @Test
    public void testWriteCharArrayLenGreaterThanBufferWritesDirectly() throws IOException {
        // Buffer size 4, array length 6 → should bypass internal buffer
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 4);
        char[] data = "123456".toCharArray();
        fw.write(data, 0, data.length);
        // Because len >= buffer size, FastWriter writes directly without buffering
        assertEquals("123456", tw.getContent());
    }

    @Test
    public void testWriteCharArraySpillsWhenNotEnoughSpace() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 5);
        fw.write("abc".toCharArray(), 0, 3); // buffer now has 3 chars
        fw.write("defg".toCharArray(), 0, 4); // len (4) > remaining space (2) → flush first
        // After flush, "abc" should be in writer, and "defg" buffered
        assertEquals("abc", tw.getContent());
        fw.flush();
        assertEquals("abcdefg", tw.getContent());
    }

    // -----------------------------------------------------------------
    // write(String, int, int) – string handling
    // -----------------------------------------------------------------

    @Test
    public void testWriteStringFitsInBuffer() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 10);
        fw.write("world", 0, 5);
        fw.flush();
        assertEquals("world", tw.getContent());
    }

    @Test
    public void testWriteStringSpansMultipleBuffers() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 4); // tiny buffer forces many flushes
        String src = "ABCDEFGHIJ"; // 10 chars
        fw.write(src, 0, src.length());
        // At this point the writer may have partially flushed; force final flush
        fw.flush();
        assertEquals(src, tw.getContent());
    }

    @Test
    public void testWriteStringPartialOffsets() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 5);
        String src = "0123456789";
        fw.write(src, 2, 5); // expects "23456"
        fw.flush();
        assertEquals("23456", tw.getContent());
    }

    @Test
    public void testWriteStringAfterCloseThrowsIOException() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw);
        fw.close();
        try {
            fw.write("oops", 0, 4);
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    // flush() – explicit flushing
    // -----------------------------------------------------------------

    @Test
    public void testFlushWritesBufferedData() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 8);
        fw.write("abc".toCharArray(), 0, 3);
        // No flush yet – underlying writer should be empty
        assertEquals("", tw.getContent());
        fw.flush();
        assertEquals("abc", tw.getContent());
    }

    // -----------------------------------------------------------------
    // close() – finalization and idempotence
    // -----------------------------------------------------------------

    @Test
    public void testCloseFlushesRemainingDataAndClosesUnderlyingWriter() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 5);
        fw.write("1234".toCharArray(), 0, 4); // stays in buffer
        fw.close(); // should flush "1234" and close underlying writer
        assertEquals("1234", tw.getContent());
        assertTrue(tw.isClosed());
    }

    @Test
    public void testCloseIsIdempotent() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw);
        fw.close(); // first close
        // Second close should be a no‑op and not throw
        fw.close();
        assertTrue(tw.isClosed());
    }

    @Test
    public void testWriteAfterCloseThrowsIOExceptionEvenIfBufferWasEmpty() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw);
        fw.close();
        try {
            fw.write('x');
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    // Integration style test: mix of writes, flushes and close
    // -----------------------------------------------------------------

    @Test
    public void testMixedOperationsProduceCorrectSequence() throws IOException {
        TestWriter tw = new TestWriter();
        FastWriter fw = new FastWriter(tw, 3); // small buffer to trigger many flushes

        fw.write('A');               // buffer: A
        fw.write("BCDE".toCharArray(), 0, 4); // triggers flush of A, then buffer: BC
        fw.flush();                 // flush BC -> writer now: ABC
        fw.write("FG", 0, 2);        // buffer: FG
        fw.write('H');               // buffer now full (FGH) -> auto flush
        // At this point writer should contain "ABCFGH"
        assertEquals("ABCFGH", tw.getContent());

        fw.close(); // should flush any remaining (none) and close
        assertTrue(tw.isClosed());
        assertEquals("ABCFGH", tw.getContent());
    }
}
