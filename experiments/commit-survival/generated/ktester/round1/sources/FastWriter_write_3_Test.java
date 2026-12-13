package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Writer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class FastWriter_write_3_Test {

    // small size to trigger edge cases
    private static final int BUFFER_SIZE = 4;

    @Mock
    private Writer // mocked underlying Writer
    mockWriter;

    // instance under test
    private FastWriter fastWriter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a FastWriter that uses the mocked Writer and a small buffer.
        fastWriter = new FastWriter(mockWriter, BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the FastWriter is closed after each test to avoid side‑effects.
        try {
            fastWriter.close();
        } catch (IOException ignored) {
        }
    }

    /**
     * Sets the private fields {@code cb} and {@code nextChar} of a {@link FastWriter}
     * instance via reflection.
     *
     * @param fw        the FastWriter instance
     * @param buffer    the buffer to set (may be null)
     * @param nextChar  the cursor position to set
     */
    private static void setInternalState(FastWriter fw, char[] buffer, int nextChar) throws Exception {
        setInternalBuffer(fw, buffer);
        Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
        nextCharField.setAccessible(true);
        nextCharField.setInt(fw, nextChar);
    }

    /**
     * Replaces the private {@code cb} buffer of a {@link FastWriter} instance.
     *
     * @param fw     the FastWriter instance
     * @param buffer the new buffer (may be {@code null})
     */
    private static void setInternalBuffer(FastWriter fw, char[] buffer) throws Exception {
        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(fw, buffer);
    }

    /**
     * 1. Normal write that fits into the internal buffer and is flushed later **
     */
    @Test
    void writeFitsInBuffer_thenFlushWritesToUnderlyingWriter() throws IOException {
        // length 2 < BUFFER_SIZE
        char[] data = "AB".toCharArray();
        // buffer now contains "AB"
        fastWriter.write(data, 0, data.length);
        // At this point no interaction with the underlying writer should have happened.
        verifyNoInteractions(mockWriter);
        // Flushing should cause the buffered data to be written out.
        fastWriter.flush();
        // Verify that the underlying writer received exactly the buffered characters.
        verify(mockWriter, times(1)).write(data, 0, data.length);
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * 2. Write with length zero – should be a no‑op **
     */
    @Test
    void writeZeroLengthDoesNothing() throws IOException {
        char[] data = "XYZ".toCharArray();
        // len == 0
        fastWriter.write(data, 0, 0);
        // No interaction with the underlying writer and buffer state unchanged.
        verifyNoInteractions(mockWriter);
    }

    /**
     * 3. Write that exceeds the buffer size – buffer is flushed and data written directly **
     */
    @Test
    void writeExceedsBuffer_flushesBufferAndWritesDirectly() throws IOException {
        // Step 1: fill the buffer partially.
        // length 2
        char[] firstChunk = "12".toCharArray();
        fastWriter.write(firstChunk, 0, firstChunk.length);
        // still buffered
        verifyNoInteractions(mockWriter);
        // Step 2: write a chunk larger than the buffer size.
        // length 9 > BUFFER_SIZE
        char[] largeChunk = "ABCDEFGHI".toCharArray();
        fastWriter.write(largeChunk, 0, largeChunk.length);
        // Verify order: first the buffered data is flushed, then the large chunk is written directly.
        InOrder inOrder = inOrder(mockWriter);
        // flush of previous buffer
        inOrder.verify(mockWriter).write(firstChunk, 0, firstChunk.length);
        // direct write
        inOrder.verify(mockWriter).write(largeChunk, 0, largeChunk.length);
        // No further interactions should have occurred.
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * 4. Invalid offset / length parameters – should throw IndexOutOfBoundsException **
     */
    @Test
    void writeInvalidParametersThrowsIndexOutOfBoundsException() {
        char[] data = "12345".toCharArray();
        // off < 0
        assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(data, -1, 2));
        // len < 0
        assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(data, 1, -2));
        // off + len exceeds array length
        assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(data, 3, 5));
        // off > array length
        assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(data, 6, 0));
    }

    /**
     * 5. Underlying writer is null (FastWriter considered closed) – should throw IOException **
     */
    @Test
    void writeWhenUnderlyingWriterIsNullThrowsIOException() {
        // Construct a FastWriter with a null Writer – this mimics a closed stream.
        FastWriter writerWithNull = new FastWriter(null, BUFFER_SIZE);
        char[] data = "abc".toCharArray();
        IOException ex = assertThrows(IOException.class, () -> writerWithNull.write(data, 0, data.length));
        assertEquals("FastWriter stream is closed.", ex.getMessage());
    }

    /**
     * NullCharArray – passing null as the source array **
     */
    @Test
    void writeNullCharArray_throwsNullPointerException() {
        char[] nullArray = null;
        assertThrows(NullPointerException.class, () -> fastWriter.write(nullArray, 0, 1));
    }

    /**
     * OffsetLengthOverflow – off+len overflows to negative **
     */
    @Test
    void writeOffsetLengthOverflow_throwsIndexOutOfBoundsException() {
        char[] buffer = new char[10];
        // 2147483646
        int off = Integer.MAX_VALUE - 1;
        // off + len overflows to negative
        int len = 2;
        assertThrows(IndexOutOfBoundsException.class, () -> fastWriter.write(buffer, off, len));
    }

    /**
     * ExactFitNoFlush – write exactly fills remaining buffer space **
     */
    @Test
    void writeExactFitNoFlush_noFlushDuringWrite() throws Exception {
        // Prepare internal state: nextChar = 5, buffer size = 8
        setInternalState(fastWriter, new char[BUFFER_SIZE], 5);
        // len = 3, fits exactly
        char[] data = { 'x', 'y', 'z' };
        fastWriter.write(data, 0, data.length);
        // No interaction with underlying writer during the write.
        verifyNoInteractions(mockWriter);
        // After flushing we should see a single write of the whole 8‑char buffer.
        fastWriter.flush();
        InOrder inOrder = inOrder(mockWriter);
        // The flushed buffer consists of the 5 previous (unknown) chars + the new 3.
        // Since we cannot know the first 5 chars, we verify the call signature only.
        inOrder.verify(mockWriter).write(any(char[].class), eq(0), eq(BUFFER_SIZE));
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * ExactBufferSizeDirectWrite – len == buffer size triggers direct write **
     */
    @Test
    void writeExactBufferSizeDirectWrite_flushesThenWritesDirectly() throws IOException {
        // length == BUFFER_SIZE
        char[] data = "abcdefgh".toCharArray();
        // No prior data in buffer, so flushBuffer should be a no‑op.
        fastWriter.write(data, 0, data.length);
        // Verify that the underlying writer was called exactly once with the whole array.
        verify(mockWriter, times(1)).write(data, 0, data.length);
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * OffNonZeroBoundaryWrite – valid non‑zero offset **
     */
    @Test
    void writeWithNonZeroOffset_copiesCorrectSlice() throws IOException {
        char[] source = { 'a', 'b', 'c', 'd' };
        // should copy 'c' and 'd'
        fastWriter.write(source, 2, 2);
        // No write yet – data is buffered.
        verifyNoInteractions(mockWriter);
        // Flush and verify the exact characters were written.
        fastWriter.flush();
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter).write(captor.capture(), eq(0), eq(2));
        char[] written = captor.getValue();
        assertArrayEquals(new char[] { 'c', 'd' }, new char[] { written[0], written[1] });
    }

    /**
     * MultipleSequentialWrites – first fits, second overflows **
     */
    @Test
    void writeMultipleSequentialWrites_handlesOverflowBetweenCalls() throws IOException {
        // length 5
        char[] first = "12345".toCharArray();
        // length 5
        char[] second = "ABCDE".toCharArray();
        // First write fits (buffer size 8, remaining 8 after init)
        fastWriter.write(first, 0, first.length);
        verifyNoInteractions(mockWriter);
        // Second write exceeds remaining space (8 - 5 = 3)
        fastWriter.write(second, 0, second.length);
        // Expected order: flush of first chunk, then copy of second chunk into empty buffer.
        InOrder inOrder = inOrder(mockWriter);
        // flush from first write
        inOrder.verify(mockWriter).write(first, 0, first.length);
        // No direct write for the second chunk – it stays buffered.
        verify(mockWriter, never()).write(second, 0, second.length);
        // Flush after both writes – should write the second chunk.
        fastWriter.flush();
        inOrder.verify(mockWriter).write(second, 0, second.length);
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * UnderlyingWriterIOException_DirectWrite – out.write throws **
     */
    @Test
    void writeDirectlyWhenUnderlyingWriterThrows_propagatesIOException() throws IOException {
        // length 10 > BUFFER_SIZE
        char[] data = "ABCDEFGHIJ".toCharArray();
        doThrow(new IOException("boom")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write(data, 0, data.length));
        assertEquals("boom", ex.getMessage());
        // Ensure that no further interactions occur after the exception.
        verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * FlushBufferIOException_OnOverflow – flushBuffer throws before copying **
     */
    @Test
    void writeWhenFlushBufferThrows_propagatesIOException() throws Exception {
        // Fill buffer partially so that the next write triggers a flush.
        // nextChar = 6, remaining = 2
        setInternalState(fastWriter, new char[BUFFER_SIZE], 6);
        // Configure the underlying writer to throw when the buffer is flushed.
        doThrow(new IOException("flush-fail")).when(mockWriter).write(any(char[].class), eq(0), eq(6));
        // len = 4 > remaining (2)
        char[] data = { '1', '2', '3', '4' };
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write(data, 0, data.length));
        assertEquals("flush-fail", ex.getMessage());
        // Verify that the direct write never happened.
        verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * FlushBufferIOException_DirectWrite – flush fails before direct write **
     */
    @Test
    void writeExactBufferSizeWhenFlushFails_propagatesIOExceptionAndDoesNotWrite() throws Exception {
        // Buffer is empty; we will write exactly BUFFER_SIZE chars.
        // Make the flushBuffer (which writes the empty buffer) throw.
        doThrow(new IOException("flush‑error")).when(mockWriter).write(any(char[].class), eq(0), eq(0));
        // length == BUFFER_SIZE
        char[] data = "abcdefgh".toCharArray();
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write(data, 0, data.length));
        assertEquals("flush‑error", ex.getMessage());
        // The underlying writer should never receive the direct write.
        // only the flush attempt
        verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * NullInternalBuffer – cb is null via reflection **
     */
    @Test
    void writeWithNullInternalBuffer_throwsNullPointerException() throws Exception {
        // Replace the internal buffer with null.
        setInternalBuffer(fastWriter, null);
        char[] data = { 'x', 'y', 'z' };
        assertThrows(NullPointerException.class, () -> fastWriter.write(data, 0, data.length));
    }
}
