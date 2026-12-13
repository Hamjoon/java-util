package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.io.Writer;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

@ExtendWith(MockitoExtension.class)
class FastWriter_write_Test {

    /**
     * Small buffer size used to trigger automatic flushing quickly.
     */
    private static final int SMALL_BUFFER_SIZE = 3;

    /**
     * Writer that records what is written to it.
     */
    private MockWriter mockWriter;

    /**
     * FastWriter instance under test.
     */
    private FastWriter fastWriter;

    /* --------------------------------------------------------------------- *
     *  Helper class – a very small Writer implementation that records data.
     * --------------------------------------------------------------------- */
    private static class MockWriter extends Writer {

        private final StringBuilder sb = new StringBuilder();

        private boolean closed = false;

        @Override
        public void write(char[] cbuf, int off, int len) {
            sb.append(cbuf, off, len);
        }

        @Override
        public void flush() {
            // No-op – the FastWriter explicitly calls the underlying writer's flush()
            // only when its own flush() method is invoked.
        }

        @Override
        public void close() {
            closed = true;
        }

        String getOutput() {
            return sb.toString();
        }

        boolean isClosed() {
            return closed;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        mockWriter = new MockWriter();
        // Use a small buffer so that we can test the flush‑on‑full behaviour easily.
        fastWriter = new FastWriter(mockWriter, SMALL_BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastWriter != null) {
            fastWriter.close();
        }
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to get a private field via reflection.
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void writeSingleCharIsBufferedUntilFlush() throws IOException {
        // buffer now contains 'a'
        fastWriter.write('a');
        assertEquals("", mockWriter.getOutput(), "Writer should not be flushed yet");
        // explicit flush
        fastWriter.flush();
        assertEquals("a", mockWriter.getOutput(), "Writer should contain the flushed character");
    }

    @Test
    void writeMultipleCharsTriggersAutomaticFlushWhenBufferFull() throws IOException {
        // Fill the buffer partially – no flush should happen yet.
        // nextChar = 1
        fastWriter.write('a');
        // nextChar = 2
        fastWriter.write('b');
        assertEquals("", mockWriter.getOutput(), "No automatic flush before buffer is full");
        // This write causes (nextChar + 1) >= buffer length, therefore an automatic flush.
        // flushes "ab", then stores 'c' in the now‑empty buffer
        fastWriter.write('c');
        assertEquals("ab", mockWriter.getOutput(), "Automatic flush should have written the first two chars");
        // Final explicit flush should write the remaining buffered character.
        fastWriter.flush();
        assertEquals("abc", mockWriter.getOutput(), "After final flush all characters must be written");
    }

    @Test
    void writeAfterCloseThrowsIOException() throws IOException {
        // closes underlying stream and sets out to null
        fastWriter.close();
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write('x'));
        assertTrue(ex.getMessage().contains("FastWriter stream is closed"));
    }

    @Test
    void constructorWithNullWriterResultsInIOExceptionOnWrite() {
        FastWriter writerWithNull = new FastWriter(null, SMALL_BUFFER_SIZE);
        IOException ex = assertThrows(IOException.class, () -> writerWithNull.write('z'));
        assertTrue(ex.getMessage().contains("FastWriter stream is closed"));
    }

    @Test
    void writeIntBeyondCharRangeIsTruncatedToChar() throws IOException {
        // 0x12345 = 74565 decimal -> low 16 bits = 0x2345 (9029)
        int largeInt = 0x12345;
        fastWriter.write(largeInt);
        fastWriter.flush();
        char expectedChar = (char) largeInt;
        assertEquals(String.valueOf(expectedChar), mockWriter.getOutput(), "The int should be truncated to a char before being written");
    }

    /**
     * 1. Branch: out == null – should throw IOException.
     */
    @Test
    void writeWhenOutIsNullThrowsIOException() throws Exception {
        // Simulate a FastWriter whose internal Writer is null.
        setPrivateField(fastWriter, "out", null);
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write('A'));
        assertTrue(ex.getMessage().contains("FastWriter stream is closed"));
    }

    /**
     * 2. Normal path: buffer has space – character stored, no flush.
     */
    @Test
    void writeWhenBufferHasSpaceStoresCharWithoutFlush() throws Exception {
        // Ensure buffer is empty and has room.
        setPrivateField(fastWriter, "nextChar", 0);
        // 'a' == 97
        fastWriter.write('a');
        // Verify internal buffer content via reflection.
        char[] cb = (char[]) getPrivateField(fastWriter, "cb");
        int nextChar = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals('a', cb[0]);
        assertEquals(1, nextChar);
        // No data should have been sent to the underlying writer yet.
        assertEquals("", mockWriter.getOutput());
    }

    /**
     * 3. Buffer‑full path – automatic flush before storing the new char.
     */
    @Test
    void writeWhenBufferIsFullTriggersFlushAndStoresChar() throws Exception {
        // Prepare a buffer that is one slot away from being full.
        char[] cb = new char[SMALL_BUFFER_SIZE];
        setPrivateField(fastWriter, "cb", cb);
        // nextChar = length-1
        setPrivateField(fastWriter, "nextChar", cb.length - 1);
        // Pre‑fill the buffer with a known character so we can verify the flush output.
        cb[0] = 'X';
        cb[1] = 'Y';
        // The next write should cause a flush of "XY" then store 'Z'.
        fastWriter.write('Z');
        // After the write, the underlying writer must have received the two flushed chars.
        assertEquals("XY", mockWriter.getOutput());
        // Verify that the new char is now at index 0 (buffer was cleared by flushBuffer()).
        // Since we don't have the real implementation of flushBuffer, we only assert that
        // nextChar has been incremented to 1 and that cb[0] holds 'Z'.
        char[] afterCb = (char[]) getPrivateField(fastWriter, "cb");
        int nextChar = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals('Z', afterCb[0]);
        assertEquals(1, nextChar);
    }

    /**
     * 4. Exception propagation from flushBuffer – simulated via underlying writer throwing.
     */
//     @Test
//     void writePropagatesIOExceptionFromFlushBuffer() throws Exception {
//         // Mock a Writer that throws IOException on write().
//         Writer throwingWriter = mock(Writer.class);
//         doThrow(new IOException("flush failed")).when(throwingWriter).write(any(char[].class), anyInt(), anyInt());
//         FastWriter writer = new FastWriter(throwingWriter, SMALL_BUFFER_SIZE);
//         // Fill the buffer so that the next write triggers flushBuffer().
//         setPrivateField(writer, "nextChar", SMALL_BUFFER_SIZE - 1);
//         // The buffer content does not matter for this test.
//         IOException ex = assertThrows(IOException.class, () -> writer.write('A'));
//         assertEquals("flush failed", ex.getMessage());
//     }

    /**
     * 5. Runtime exception propagation from flushBuffer – simulated via underlying writer throwing.
     */
//     @Test
//     void writePropagatesRuntimeExceptionFromFlushBuffer() throws Exception {
//         // Mock a Writer that throws IllegalStateException on write().
//         Writer throwingWriter = mock(Writer.class);
//         doThrow(new IllegalStateException("flush failed")).when(throwingWriter).write(any(char[].class), anyInt(), anyInt());
//         FastWriter writer = new FastWriter(throwingWriter, SMALL_BUFFER_SIZE);
//         // Force a flush by making the buffer appear full.
//         setPrivateField(writer, "nextChar", SMALL_BUFFER_SIZE - 1);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> writer.write('B'));
//         assertEquals("flush failed", ex.getMessage());
//     }

    /**
     * 6. High Unicode code point – truncates to low 16 bits.
     */
    @Test
    void writeHighUnicodeCodePointIsTruncated() throws Exception {
        // 1114111 decimal
        int maxCodePoint = 0x10FFFF;
        fastWriter.write(maxCodePoint);
        fastWriter.flush();
        // low 16 bits = 0xFFFF
        char expected = (char) maxCodePoint;
        assertEquals(String.valueOf(expected), mockWriter.getOutput(), "The high Unicode code point should be truncated to '\\uFFFF'");
    }

    /**
     * 7. Negative int value – also truncated to char (resulting in '\\uFFFF').
     */
    @Test
    void writeNegativeIntIsTruncatedToChar() throws Exception {
        fastWriter.write(-1);
        fastWriter.flush();
        // -1 cast to char yields 0xFFFF
        char expected = (char) -1;
        assertEquals(String.valueOf(expected), mockWriter.getOutput(), "Negative int should be truncated to '\\uFFFF'");
    }

    /**
     * 8. Zero‑length buffer – should result in ArrayIndexOutOfBoundsException.
     */
    @Test
    void writeWithZeroLengthBufferThrowsAIOOBE() throws Exception {
        // Replace internal buffer with a zero‑length array.
        setPrivateField(fastWriter, "cb", new char[0]);
        setPrivateField(fastWriter, "nextChar", 0);
        // The condition forces flushBuffer() then attempts cb[0] -> AIOOBE.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastWriter.write('a'));
    }

    /**
     * 9. Null buffer – NullPointerException when evaluating cb.length.
     */
    @Test
    void writeWithNullBufferThrowsNPE() throws Exception {
        setPrivateField(fastWriter, "cb", null);
        // The first line in write(int) accesses cb.length → NPE.
        assertThrows(NullPointerException.class, () -> fastWriter.write('a'));
    }

    /**
     * 10. nextChar out of bounds – after flushBuffer still out of range, causes AIOOBE.
     */
    @Test
    void writeWhenNextCharOutOfBoundsThrowsAIOOBE() throws Exception {
        // Set nextChar equal to buffer length (out of range) but keep buffer non‑null.
        char[] cb = new char[SMALL_BUFFER_SIZE];
        setPrivateField(fastWriter, "cb", cb);
        // out of bounds
        setPrivateField(fastWriter, "nextChar", cb.length);
        // The condition triggers flushBuffer (which does nothing in our test) then write at cb[nextChar].
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastWriter.write('a'));
    }

    /**
     * 11. Multiple sequential writes without flush – verify buffer indices.
     */
    @Test
    void multipleSequentialWritesFillBufferWithoutFlush() throws Exception {
        // Ensure a clean buffer.
        setPrivateField(fastWriter, "nextChar", 0);
        // 65
        fastWriter.write('A');
        // 66
        fastWriter.write('B');
        // 67
        fastWriter.write('C');
        char[] cb = (char[]) getPrivateField(fastWriter, "cb");
        int nextChar = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals('A', cb[0]);
        assertEquals('B', cb[1]);
        assertEquals('C', cb[2]);
        assertEquals(3, nextChar);
        // No flush yet.
        assertEquals("", mockWriter.getOutput());
    }
}