package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.Writer;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FastWriter_write_3_Test{

    private static final int CUSTOM_BUFFER_SIZE = 8;   // small size to trigger flushes easily
    private MockWriter mockWriter;
    private FastWriter fastWriter;

    /* -------------------------------------------------------------
     *  Lifecycle methods
     * ------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        mockWriter = new MockWriter();
        fastWriter = new FastWriter(mockWriter, CUSTOM_BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastWriter != null) {
            fastWriter.close();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    /* -------------------------------------------------------------
     *  Test cases for write(char[], int, int)
     * ------------------------------------------------------------- */

    @Test
    void writeCharArrayFitsInBuffer_NoFlushUntilExplicitFlush() throws IOException {
        char[] data = "abcd".toCharArray(); // length 4 < buffer size 8
        fastWriter.write(data, 0, data.length);
        // No data should have been written to the underlying writer yet
        assertEquals("", mockWriter.getOutput());

        // Explicit flush should push buffered data to the underlying writer
        fastWriter.flush();
        assertEquals("abcd", mockWriter.getOutput());
    }

    @Test
    void writeCharArrayLengthEqualsBuffer_DirectWriteAfterFlush() throws IOException {
        // Fill the buffer partially first
        fastWriter.write("123".toCharArray(), 0, 3); // buffer now contains "123"
        // Write a char array whose length is exactly the buffer size
        char[] data = "ABCDEFGH".toCharArray(); // length == CUSTOM_BUFFER_SIZE
        fastWriter.write(data, 0, data.length);

        // The first three chars should have been flushed before the direct write
        // because the implementation flushes the buffer when len >= cb.length.
        assertEquals("123ABCDEFGH", mockWriter.getOutput());

        // The internal buffer should now be empty; another flush must not change output
        fastWriter.flush();
        assertEquals("123ABCDEFGH", mockWriter.getOutput());
    }

    @Test
    void writeCharArrayCausesBufferOverflow_FlushThenCopy() throws IOException {
        // Fill buffer almost completely
        fastWriter.write("12345".toCharArray(), 0, 5); // 5/8 used
        // Now write a char array that would overflow the remaining space (needs 4 chars)
        char[] data = "WXYZ".toCharArray(); // length 4, buffer remaining = 3 -> overflow
        fastWriter.write(data, 0, data.length);

        // The first 5 chars should have been flushed before copying the new 4 chars
        assertEquals("12345", mockWriter.getOutput());

        // The new chars are still in the internal buffer; flush to expose them
        fastWriter.flush();
        assertEquals("12345WXYZ", mockWriter.getOutput());
    }

    @Test
    void writeCharArrayInvalidParameters_throwsIndexOutOfBounds() {
        char[] buffer = new char[10];

        // off < 0
        assertThrows(IndexOutOfBoundsException.class,
                () -> fastWriter.write(buffer, -1, 5));

        // len < 0
        assertThrows(IndexOutOfBoundsException.class,
                () -> fastWriter.write(buffer, 0, -2));

        // off + len > buffer.length
        assertThrows(IndexOutOfBoundsException.class,
                () -> fastWriter.write(buffer, 5, 6));

        // off > buffer.length
        assertThrows(IndexOutOfBoundsException.class,
                () -> fastWriter.write(buffer, 11, 0));

        // overflow case: off + len overflows to negative
        int off = 5;
        int len = Integer.MAX_VALUE; // off + len wraps around to negative
        assertThrows(IndexOutOfBoundsException.class,
                () -> fastWriter.write(buffer, off, len));
    }

    @Test
    void writeAfterClose_throwsIOException() throws IOException {
        fastWriter.close();
        char[] data = "test".toCharArray();
        assertThrows(IOException.class,
                () -> fastWriter.write(data, 0, data.length));
    }

    /* -------------------------------------------------------------
     *  Helper mock writer – records what is written to it.
     * ------------------------------------------------------------- */
    private static class MockWriter extends Writer {
        private final StringBuilder sb = new StringBuilder();
        private int writeCount = 0;
        private boolean closed = false;

        @Override
        public void write(char[] cbuf, int off, int len) {
            writeCount++;
            sb.append(cbuf, off, len);
        }

        @Override
        public void flush() {
            // No-op for mock
        }

        @Override
        public void close() {
            closed = true;
        }

        String getOutput() {
            return sb.toString();
        }

        int getWriteCount() {
            return writeCount;
        }

        boolean isClosed() {
            return closed;
        }
    }
}