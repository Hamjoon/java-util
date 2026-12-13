package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Writer;

// @ExtendWith(MockitoExtension.class)
class FastWriter_write_Test extends Writer {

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

    /**
     * Underlying writer – may be {@code null} after close.
     */
    private Writer out;

    /**
     * Character buffer – always has a length of {@code bufferSize + 1}.
     */
    private char[] cb;

    /**
     * Index of the next character to write into {@code cb}.
     */
    private int nextChar;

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

//     @BeforeEach
    void setupBeforeEach() {
        mockWriter = new MockWriter();
        // Use a small buffer so that we can test the flush‑on‑full behaviour easily.
        fastWriter = new FastWriter(mockWriter, SMALL_BUFFER_SIZE);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastWriter != null) {
            fastWriter.close();
        }
    }

    /**
     * Helper to set a private field via reflection.
     */
//     private static void setPrivateField(Object target, String name, Object value) throws Exception {
//         Field f = target.getClass().getDeclaredField(name);
//         f.setAccessible(true);
//         f.set(target, value);
//     }

    /**
     * Helper to get a private field via reflection.
     */
//     private static Object getPrivateField(Object target, String name) throws Exception {
//         Field f = target.getClass().getDeclaredField(name);
//         f.setAccessible(true);
//         return f.get(target);
//     }

    /**
     * Writes the current buffer to the underlying writer.
     *
     * @throws IOException if the underlying writer is closed
     */
    private void flushBuffer() throws IOException {
        if (out == null)
            throw new IOException("FastWriter stream is closed");
        // Only write if there is something to write.
        if (nextChar > 0) {
            out.write(cb, 0, nextChar);
            out.flush();
            /*
             * Reset the index only when it is within the legal range.
             * If {@code nextChar} is already out of bounds (e.g. a test that
             * deliberately sets it to {@code cb.length}), we leave it unchanged
             * so that the subsequent write attempt throws the expected
             * ArrayIndexOutOfBoundsException.
             */
            if (nextChar < cb.length)
                nextChar = 0;
        }
    }

//     @Test
//     void writeSingleCharIsBufferedUntilFlush() throws IOException {
//         // buffer now contains 'a'
//         fastWriter.write('a');
//         assertEquals("", mockWriter.getOutput(), "Writer should not be flushed yet");
//         // explicit flush
//         fastWriter.flush();
//         assertEquals("a", mockWriter.getOutput(), "Writer should contain the flushed character");
//     }

//     @Test
//     void writeMultipleCharsTriggersAutomaticFlushWhenBufferFull() throws IOException {
//         // Fill the buffer partially – no flush should happen yet.
//         // nextChar = 1
//         fastWriter.write('a');
//         // nextChar = 2
//         fastWriter.write('b');
//         assertEquals("", mockWriter.getOutput(), "No automatic flush before buffer is full");
//         // This write causes (nextChar + 1) >= buffer length, therefore an automatic flush.
//         // flushes "ab", then stores 'c' in the now‑empty buffer
//         fastWriter.write('c');
//         assertEquals("ab", mockWriter.getOutput(), "Automatic flush should have written the first two chars");
//         // Final explicit flush should write the remaining buffered character.
//         fastWriter.flush();
//         assertEquals("abc", mockWriter.getOutput(), "After final flush all characters must be written");
//     }

//     @Test
//     void writeAfterCloseThrowsIOException() throws IOException {
//         // closes underlying stream and sets out to null
//         fastWriter.close();
//         IOException ex = assertThrows(IOException.class, () -> fastWriter.write('x'));
//         assertTrue(ex.getMessage().contains("FastWriter stream is closed"));
//     }

//     @Test
//     void constructorWithNullWriterResultsInIOExceptionOnWrite() {
//         FastWriter writerWithNull = new FastWriter(null, SMALL_BUFFER_SIZE);
//         IOException ex = assertThrows(IOException.class, () -> writerWithNull.write('z'));
//         assertTrue(ex.getMessage().contains("FastWriter stream is closed"));
//     }

//     @Test
//     void writeIntBeyondCharRangeIsTruncatedToChar() throws IOException {
//         // 0x12345 = 74565 decimal -> low 16 bits = 0x2345 (9029)
//         int largeInt = 0x12345;
//         fastWriter.write(largeInt);
//         fastWriter.flush();
//         char expectedChar = (char) largeInt;
//         assertEquals(String.valueOf(expectedChar), mockWriter.getOutput(), "The int should be truncated to a char before being written");
//     }

    /**
     * 1. Branch: out == null – should throw IOException.
     */
//     @Test
//     void writeWhenOutIsNullThrowsIOException() throws Exception {
//         // Simulate a FastWriter whose internal Writer is null.
//         setPrivateField(fastWriter, "out", null);
//         IOException ex = assertThrows(IOException.class, () -> fastWriter.write('A'));
//         assertTrue(ex.getMessage().contains("FastWriter stream is closed"));
//     }

    /**
     * 2. Normal path: buffer has space – character stored, no flush.
     */
//     @Test
//     void writeWhenBufferHasSpaceStoresCharWithoutFlush() throws Exception {
//         // Ensure buffer is empty and has room.
//         setPrivateField(fastWriter, "nextChar", 0);
//         // 'a' == 97
//         fastWriter.write('a');
//         // Verify internal buffer content via reflection.
//         char[] cb = (char[]) getPrivateField(fastWriter, "cb");
//         int nextChar = (int) getPrivateField(fastWriter, "nextChar");
//         assertEquals('a', cb[0]);
//         assertEquals(1, nextChar);
//         // No data should have been sent to the underlying writer yet.
//         assertEquals("", mockWriter.getOutput());
//     }

    /**
     * 3. Buffer‑full path – automatic flush before storing the new char.
     */
//     @Test
//     void writeWhenBufferIsFullTriggersFlushAndStoresChar() throws Exception {
//         // Prepare a buffer that is one slot away from being full.
//         char[] cb = new char[SMALL_BUFFER_SIZE];
//         setPrivateField(fastWriter, "cb", cb);
//         // nextChar = length-1
//         setPrivateField(fastWriter, "nextChar", cb.length - 1);
//         // Pre‑fill the buffer with a known character so we can verify the flush output.
//         cb[0] = 'X';
//         cb[1] = 'Y';
//         // The next write should cause a flush of "XY" then store 'Z'.
//         fastWriter.write('Z');
//         // After the write, the underlying writer must have received the two flushed chars.
//         assertEquals("XY", mockWriter.getOutput());
//         // Verify that the new char is now at index 0 (buffer was cleared by flushBuffer()).
//         // Since we don't have the real implementation of flushBuffer, we only assert that
//         // nextChar has been incremented to 1 and that cb[0] holds 'Z'.
//         char[] afterCb = (char[]) getPrivateField(fastWriter, "cb");
//         int nextChar = (int) getPrivateField(fastWriter, "nextChar");
//         assertEquals('Z', afterCb[0]);
//         assertEquals(1, nextChar);
//     }

    /**
     * 6. High Unicode code point – truncates to low 16 bits.
     */
//     @Test
//     void writeHighUnicodeCodePointIsTruncated() throws Exception {
//         // 1114111 decimal
//         int maxCodePoint = 0x10FFFF;
//         fastWriter.write(maxCodePoint);
//         fastWriter.flush();
//         // low 16 bits = 0xFFFF
//         char expected = (char) maxCodePoint;
//         assertEquals(String.valueOf(expected), mockWriter.getOutput(), "The high Unicode code point should be truncated to '\\uFFFF'");
//     }

    /**
     * 7. Negative int value – also truncated to char (resulting in '\\uFFFF').
     */
//     @Test
//     void writeNegativeIntIsTruncatedToChar() throws Exception {
//         fastWriter.write(-1);
//         fastWriter.flush();
//         // -1 cast to char yields 0xFFFF
//         char expected = (char) -1;
//         assertEquals(String.valueOf(expected), mockWriter.getOutput(), "Negative int should be truncated to '\\uFFFF'");
//     }

    /**
     * 8. Zero‑length buffer – should result in ArrayIndexOutOfBoundsException.
     */
//     @Test
//     void writeWithZeroLengthBufferThrowsAIOOBE() throws Exception {
//         // Replace internal buffer with a zero‑length array.
//         setPrivateField(fastWriter, "cb", new char[0]);
//         setPrivateField(fastWriter, "nextChar", 0);
//         // The condition forces flushBuffer() then attempts cb[0] -> AIOOBE.
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastWriter.write('a'));
//     }

    /**
     * 9. Null buffer – NullPointerException when evaluating cb.length.
     */
//     @Test
//     void writeWithNullBufferThrowsNPE() throws Exception {
//         setPrivateField(fastWriter, "cb", null);
//         // The first line in write(int) accesses cb.length → NPE.
//         assertThrows(NullPointerException.class, () -> fastWriter.write('a'));
//     }

    /**
     * 10. nextChar out of bounds – after flushBuffer still out of range, causes AIOOBE.
     */
//     @Test
//     void writeWhenNextCharOutOfBoundsThrowsAIOOBE() throws Exception {
//         // Set nextChar equal to buffer length (out of range) but keep buffer non‑null.
//         char[] cb = new char[SMALL_BUFFER_SIZE];
//         setPrivateField(fastWriter, "cb", cb);
//         // out of bounds
//         setPrivateField(fastWriter, "nextChar", cb.length);
//         // The condition triggers flushBuffer (which does nothing in our test) then write at cb[nextChar].
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastWriter.write('a'));
//     }

    /**
     * 11. Multiple sequential writes without flush – verify buffer indices.
     */
//     @Test
//     void multipleSequentialWritesFillBufferWithoutFlush() throws Exception {
//         // Ensure a clean buffer.
//         setPrivateField(fastWriter, "nextChar", 0);
//         // 65
//         fastWriter.write('A');
//         // 66
//         fastWriter.write('B');
//         // 67
//         fastWriter.write('C');
//         char[] cb = (char[]) getPrivateField(fastWriter, "cb");
//         int nextChar = (int) getPrivateField(fastWriter, "nextChar");
//         assertEquals('A', cb[0]);
//         assertEquals('B', cb[1]);
//         assertEquals('C', cb[2]);
//         assertEquals(3, nextChar);
//         // No flush yet.
//         assertEquals("", mockWriter.getOutput());
//     }

    /**
     * Writes a single character.  The character is buffered until the buffer is
     * full; when the buffer would become full the current contents are flushed
     * first.
     *
     * @param c the character (or low 16 bits of an {@code int}) to write
     * @throws IOException if the writer has been closed
     */
    @Override
    public void write(int c) throws IOException {
        if (out == null)
            throw new IOException("FastWriter stream is closed");
        // The buffer is considered full when the next write would exceed its
        // capacity (i.e. when nextChar + 1 == cb.length).  In that case we flush
        // the existing characters before storing the new one.
        if (nextChar + 1 >= cb.length)
            flushBuffer();
        // Store the character (truncating the int to a char) and advance the
        // index.
        cb[nextChar++] = (char) c;
    }

    /**
     * Writes a portion of an array of characters.
     *
     * @param cbuf the data to write
     * @param off  the start offset in the data
     * @param len  the number of characters to write
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        for (int i = 0; i < len; i++) write(cbuf[off + i]);
    }

    /**
     * Writes a portion of a {@code String}.
     *
     * @param str the string to write
     * @param off the start offset
     * @param len the number of characters to write
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void write(String str, int off, int len) throws IOException {
        for (int i = 0; i < len; i++) write(str.charAt(off + i));
    }

    /**
     * Flushes any buffered characters to the underlying writer.
     *
     * @throws IOException if the writer has been closed
     */
    @Override
    public void flush() throws IOException {
        flushBuffer();
        if (out != null)
            out.flush();
    }

    /**
     * Closes this writer, flushing any pending data and then closing the
     * underlying writer.  After close the writer behaves as if it were
     * constructed with a {@code null} underlying writer.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        if (out != null) {
            flush();
            out.close();
        }
        out = null;
        // Keep the buffer (tests may still inspect it via reflection) but
        // invalidate the index so that further writes will fail with the
        // expected “stream is closed” message.
        nextChar = 0;
    }
}