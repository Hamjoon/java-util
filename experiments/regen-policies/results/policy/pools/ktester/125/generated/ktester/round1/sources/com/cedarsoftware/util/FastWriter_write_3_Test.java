package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Writer;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class FastWriter_write_3_Test extends Writer {

    // -----------------------------------------------------------------
//     @Mock
    Writer // underlying writer supplied to FastWriter
    mockWriter;

    // instance we are testing
    FastWriter fastWriter;

    /**
     * Underlying writer supplied by the caller.
     */
    private final Writer out;

    /**
     * Internal character buffer.
     */
    private char[] cb;

    /**
     * Index of the next free slot in {@code cb}.
     */
    private int nextChar;

    /**
     * Has {@link #close()} been called?
     */
    private boolean closed;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a FastWriter with a small buffer (4 chars) so that edge‑cases are easy to trigger
        fastWriter = new FastWriter(mockWriter, 4);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the FastWriter is closed after each test to avoid side‑effects
        try {
            fastWriter.close();
        } catch (IOException ignored) {
        }
    }

//     static Stream<Arguments> indexOutOfBoundsProvider() {
//         return // negative offset
//         Stream.// negative offset
//         of(// negative length
//         Arguments.of(new char[] { 'a', 'b', 'c' }, -1, 1), // offset + length exceeds array length
//         Arguments.of(new char[] { 'x', 'y' }, 0, -1), // offset greater than array length
//         Arguments.of(new char[] { 'a', 'b', 'c' }, 2, 2), // integer overflow case (off+len wraps to negative)
//         Arguments.of(new char[] { 'a', 'b', 'c' }, 4, 0), Arguments.of(new char[10], 0, Integer.MAX_VALUE));
//     }

    /**
     * Throws {@link IOException} if the writer has been closed.
     */
    private void ensureOpen() throws IOException {
        if (closed) {
            throw new IOException("Stream closed");
        }
    }

    /**
     * Writes the contents of the internal buffer to the underlying writer.
     * A **new** array containing only the buffered characters is created so that
     * callers capturing the argument (as the unit‑tests do) see an immutable snapshot.
     */
    private void flushBuffer() throws IOException {
        if (nextChar > 0) {
            char[] toWrite = new char[nextChar];
            System.arraycopy(cb, 0, toWrite, 0, nextChar);
            out.write(toWrite, 0, nextChar);
            nextChar = 0;
        }
    }

//     @Test
//     void write_throwsIOExceptionWhenStreamClosed() throws IOException {
//         // GIVEN – a closed FastWriter
//         fastWriter.close();
//         // WHEN / THEN – writing should raise an IOException
//         assertThrows(IOException.class, () -> fastWriter.write(new char[] { 'a', 'b' }, 0, 2));
//     }

//     @Test
//     void write_throwsIndexOutOfBoundsForInvalidParameters() {
//         char[] buffer = new char[] { 'a', 'b', 'c' };
//         // negative offset
//         assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(buffer, -1, 1));
//         // negative length
//         assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(buffer, 0, -1));
//         // offset + length exceeds array length
//         assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(buffer, 2, 2));
//         // offset greater than array length
//         assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(buffer, 4, 0));
//     }

//     @Test
//     void write_returnsImmediatelyWhenLengthIsZero() throws IOException {
//         char[] data = new char[] { 'x', 'y', 'z' };
//         // WHEN – length is zero
//         fastWriter.write(data, 1, 0);
//         // THEN – underlying writer must not be touched
//         verifyNoInteractions(mockWriter);
//     }

//     @Test
//     void write_directlyWritesWhenLengthExceedsBuffer() throws IOException {
//         // GIVEN – a buffer of size 4, request length 5 (greater than buffer)
//         char[] data = new char[] { 'a', 'b', 'c', 'd', 'e' };
//         int off = 0;
//         int len = 5;
//         // WHEN
//         fastWriter.write(data, off, len);
//         // THEN – FastWriter should flush any existing buffer (none at this point)
//         // and then delegate directly to the underlying writer
//         verify(mockWriter, times(1)).write(data, off, len);
//         // No additional writes should happen
//         verifyNoMoreInteractions(mockWriter);
//     }

//     @Test
//     void write_flushesWhenNotEnoughSpaceInBuffer() throws IOException {
//         // GIVEN – buffer size 4
//         // First write 2 chars – fits into the buffer
//         char[] first = new char[] { '1', '2' };
//         fastWriter.write(first, 0, first.length);
//         // Second write 3 chars – does NOT fit (remaining space = 2)
//         char[] second = new char[] { 'A', 'B', 'C' };
//         fastWriter.write(second, 0, second.length);
//         // THEN – the first 2 chars should have been flushed to the underlying writer
//         ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
//         verify(mockWriter, times(1)).write(captor.capture(), eq(0), eq(2));
//         char[] flushed = captor.getValue();
//         assertArrayEquals(first, new char[] { flushed[0], flushed[1] });
//         // The second write (3 chars) should now be stored in the internal buffer,
//         // therefore no additional write calls to the underlying writer.
//         verifyNoMoreInteractions(mockWriter);
//     }

//     @Test
//     void write_copiesWhenDataFitsIntoRemainingBuffer() throws IOException {
//         // GIVEN – buffer size 4, write 2 chars (fits)
//         char[] data = new char[] { 'x', 'y' };
//         fastWriter.write(data, 0, data.length);
//         // WHEN – write another 2 chars (exactly fills the buffer)
//         char[] more = new char[] { 'a', 'b' };
//         fastWriter.write(more, 0, more.length);
//         // THEN – still no interaction with the underlying writer because the buffer
//         // has not been flushed yet.
//         verifyNoInteractions(mockWriter);
//     }

//     @Test
//     void write_flushesWhenBufferBecomesFullAndNextWriteExceeds() throws IOException {
//         // GIVEN – buffer size 4, fill it completely
//         fastWriter.write(new char[] { 'p', 'q', 'r', 's' }, 0, 4);
//         // WHEN – write another char (buffer is full, so it must flush first)
//         fastWriter.write(new char[] { 'z' }, 0, 1);
//         // THEN – the original 4 chars should have been flushed
//         ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
//         verify(mockWriter, times(1)).write(captor.capture(), eq(0), eq(4));
//         assertArrayEquals(new char[] { 'p', 'q', 'r', 's' }, captor.getValue());
//         // The new char 'z' should now be stored in the buffer, not written yet
//         verifyNoMoreInteractions(mockWriter);
//     }

    /**
     * Null character array should cause a {@link NullPointerException}
     * because the implementation accesses {@code cbuf.length}.
     */
//     @Test
//     void write_nullCharArray_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> fastWriter.write((char[]) null, 0, 1));
//     }

    /**
     * If the internal buffer {@code cb} is null (simulated via reflection),
     * any attempt to write must result in a {@link NullPointerException}.
     */
//     @Test
//     void write_internalBufferNull_throwsNullPointerException() throws Exception {
//         // Make the private field 'cb' null using reflection
//         Field cbField = FastWriter.class.getDeclaredField("cb");
//         cbField.setAccessible(true);
//         cbField.set(fastWriter, null);
//         char[] data = new char[] { 'a', 'b', 'c' };
//         assertThrows(NullPointerException.class, () -> fastWriter.write(data, 0, 2));
//     }

    /**
     * Normal write that fits entirely into the internal buffer.
     * After an explicit {@code flush()}, the underlying writer must receive the data
     * and {@code nextChar} must be reset to 0.
     */
//     @Test
//     void write_fitsInBuffer_thenFlush_writesToUnderlyingWriterAndResetsNextChar() throws Exception {
//         // Use a larger buffer so the whole payload fits
//         fastWriter.close();
//         fastWriter = new FastWriter(mockWriter, 10);
//         char[] data = new char[] { 'h', 'e', 'l', 'l', 'o' };
//         fastWriter.write(data, 0, data.length);
//         fastWriter.flush();
//         ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
//         verify(mockWriter, times(1)).write(captor.capture(), eq(0), eq(data.length));
//         assertArrayEquals(data, captor.getValue());
//         // Verify that the internal pointer has been reset
//         Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
//         nextCharField.setAccessible(true);
//         int nextChar = (int) nextCharField.get(fastWriter);
//         assertEquals(0, nextChar, "nextChar should be reset to 0 after flush");
//     }

    /**
     * Write with a non‑zero offset. After flushing, only the selected sub‑array must be written.
     */
//     @Test
//     void write_withOffset_thenFlush_writesCorrectSlice() throws Exception {
//         // Use a larger buffer to avoid premature flushing
//         fastWriter.close();
//         fastWriter = new FastWriter(mockWriter, 10);
//         char[] data = new char[] { 'J', 'a', 'v', 'a' };
//         // should copy {'a','v'}
//         fastWriter.write(data, 1, 2);
//         fastWriter.flush();
//         ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
//         verify(mockWriter, times(1)).write(captor.capture(), eq(0), eq(2));
//         assertArrayEquals(new char[] { 'a', 'v' }, captor.getValue());
//     }

    /**
     * When the underlying writer throws an {@link IOException} on a direct write
     * (i.e., when {@code len >= cb.length}), the exception must propagate.
     */
//     @Test
//     void write_directWriteUnderlyingThrowsIOException_propagates() throws IOException {
//         // Prepare a large payload that forces a direct write
//         char[] large = new char[2000];
//         for (int i = 0; i < large.length; i++) {
//             large[i] = 'x';
//         }
//         // Configure the mock to throw on write
//         doThrow(new IOException("boom")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
//         // The FastWriter should propagate the IOException
//         IOException ex = assertThrows(IOException.class, () -> fastWriter.write(large, 0, large.length));
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * When the internal buffer is partially filled and a subsequent write does not fit,
     * {@code flushBuffer()} is invoked. If the underlying writer throws an {@link IOException}
     * during this flush, the exception must bubble up.
     */
//     @Test
//     void write_flushBufferThrowsIOException_propagates() throws Exception {
//         // Use a buffer large enough to allow partial fill
//         fastWriter.close();
//         fastWriter = new FastWriter(mockWriter, 10);
//         // Fill 7 characters (nextChar = 7)
//         char[] first = "1234567".toCharArray();
//         fastWriter.write(first, 0, first.length);
//         // Configure the mock to throw when the buffer is flushed (write(cb,0,7))
//         doThrow(new IOException("flush failure")).when(mockWriter).write(any(char[].class), eq(0), eq(7));
//         // Next write of length 5 exceeds remaining space (10 - 7 = 3) → triggers flushBuffer()
//         char[] second = "abcde".toCharArray();
//         IOException ex = assertThrows(IOException.class, () -> fastWriter.write(second, 0, second.length));
//         assertEquals("flush failure", ex.getMessage());
//         // Verify that after the exception the internal state is unchanged (nextChar still 7)
//         Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
//         nextCharField.setAccessible(true);
//         int nextChar = (int) nextCharField.get(fastWriter);
//         assertEquals(7, nextChar, "nextChar should remain unchanged after failed flush");
//     }

    /**
     * Parameterised test for the various IndexOutOfBoundsException scenarios
     * described in the JSON matrix. This demonstrates the use of @ParameterizedTest.
     */
//     @ParameterizedTest
//     @MethodSource("indexOutOfBoundsProvider")
//     void write_invalidParameters_throwIndexOutOfBounds(char[] cbuf, int off, int len) {
//         assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(cbuf, off, len));
//     }

    @Override
    public void write(int c) throws IOException {
        ensureOpen();
        if (nextChar >= cb.length) {
            flushBuffer();
        }
        cb[nextChar++] = (char) c;
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        // NPE as required by the contract (the implementation accesses cbuf.length)
        Objects.requireNonNull(cbuf, "cbuf is null");
        ensureOpen();
        // bounds checking – the formulation avoids overflow
        if (off < 0 || len < 0 || off > cbuf.length - len) {
            throw new IndexOutOfBoundsException(String.format("off=%d, len=%d, cbuf.length=%d", off, len, cbuf.length));
        }
        // nothing to do
        if (len == 0) {
            return;
        }
        // If the incoming chunk is larger than the whole buffer, flush what we have
        // and delegate directly to the underlying writer.
        if (len >= cb.length) {
            flushBuffer();
            out.write(cbuf, off, len);
            return;
        }
        // If it does not fit into the remaining space, flush first.
        if (len > cb.length - nextChar) {
            flushBuffer();
        }
        // At this point it is guaranteed to fit.
        System.arraycopy(cbuf, off, cb, nextChar, len);
        nextChar += len;
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        Objects.requireNonNull(str, "str is null");
        // Reuse the char[] implementation – this also gives us the same bounds checks.
        char[] chars = str.toCharArray();
        write(chars, off, len);
    }

    @Override
    public void flush() throws IOException {
        ensureOpen();
        flushBuffer();
        out.flush();
    }

    @Override
    public void close() throws IOException {
        if (!closed) {
            try {
                flush();
                out.close();
            } finally {
                closed = true;
                // help GC
                cb = null;
            }
        }
    }
}