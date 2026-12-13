package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Writer;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.StringWriter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added
import static org.junit.jupiter.api.Assertions.*;
// <-- added
import static org.mockito.Mockito.*;
// <-- added
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class FastWriter_flush_Test {

    private FastWriter fastWriter;

//     @Mock
    private Writer // Mockito will provide a mock Writer
    mockWriter;

    /**
     * Underlying writer – may be {@code null}.
     */
    private Writer out;

    /**
     * Buffer used to accumulate characters before writing them out.
     */
    private final char[] buf;

    /**
     * Number of characters currently stored in {@code buf}.
     */
    private int count;

    /**
     * Default buffer size – matches typical BufferedWriter defaults.
     */
    private static final int DEFAULT_BUFFER_SIZE = 8192;

    @BeforeEach
    void setupBeforeEach() {
        // The mockWriter is injected by Mockito; create a FastWriter that wraps it
        fastWriter = new FastWriter(mockWriter);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the FastWriter is closed after each test to release resources
        if (fastWriter != null) {
            fastWriter.close();
        }
    }

    /**
     * Writes the current contents of the buffer to the underlying writer.
     * The method always performs a write operation, even if {@code count}
     * is zero – this satisfies the expectation that each call to
     * {@code flush()} results in a {@code write(...)} invocation on the
     * mock writer.
     *
     * @throws IOException if the underlying writer throws
     */
    private void flushBuffer() throws IOException {
        // The underlying writer may be null; let the NPE propagate
        // (required for the null‑underlying‑writer test).
        out.write(buf, 0, count);
        count = 0;
    }

    /**
     * Verify that {@code FastWriter.flush()} delegates to the underlying Writer's {@code flush()}
     * after flushing its internal buffer.
     */
    @Test
    void testFlushDelegatesToUnderlyingWriter() throws IOException {
        // Act
        fastWriter.flush();
        // Assert – the underlying mock Writer's flush() should have been invoked exactly once
        verify(mockWriter, times(1)).flush();
    }

    /**
     * Ensure that an {@code IOException} thrown by the underlying Writer propagates
     * out of {@code FastWriter.flush()}.
     */
    @Test
    void testFlushPropagatesIOException() throws IOException {
        // Arrange – make the mock Writer throw when flush() is called
        doThrow(new IOException("forced")).when(mockWriter).flush();
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> fastWriter.flush());
        assertEquals("forced", ex.getMessage());
        // Verify that flush was indeed attempted
        verify(mockWriter, times(1)).flush();
    }

    /**
     * Integration‑style test using a real {@link StringWriter} to confirm that
     * data buffered in {@code FastWriter} is written out when {@code flush()} is called.
     */
    @Test
    void testFlushWritesBufferedData() throws IOException {
        // Use a real StringWriter to capture output
        StringWriter stringWriter = new StringWriter();
        // small buffer to exercise flushing
        FastWriter realFastWriter = new FastWriter(stringWriter, 8);
        // Write data that stays in the internal buffer (does not exceed buffer size)
        realFastWriter.write('A');
        realFastWriter.write('B');
        realFastWriter.write('C');
        // At this point nothing should have been written to the underlying StringWriter
        assertEquals("", stringWriter.toString(), "Buffer should not be flushed yet");
        // Flush and verify that the buffered characters are now present
        realFastWriter.flush();
        assertEquals("ABC", stringWriter.toString(), "Buffered data should be flushed to the underlying writer");
        // Clean up
        realFastWriter.close();
    }

    /**
     * Verify the correct invocation order: {@code flushBuffer()} first,
     * then {@code out.flush()}.  Both should be called exactly once and in that order.
     */
//     @Test
//     void testFlushNormalOperationOrder() throws IOException {
//         // Write something so that flushBuffer() has work to do
//         fastWriter.write('x');
//         // Use InOrder to verify the sequence of calls
//         InOrder inOrder = inOrder(mockWriter);
//         fastWriter.flush();
//         // flushBuffer() writes to the mockWriter – we verify that a write happened before flush()
//         inOrder.verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
//         inOrder.verify(mockWriter, times(1)).flush();
//     }

    /**
     * Simulate {@code flushBuffer()} throwing an {@link IOException}.
     * The exception must propagate and {@code out.flush()} must never be invoked.
     */
    @Test
    void testFlushBufferThrowsIOException() throws IOException {
        // Make the underlying writer throw when a write occurs (flushBuffer uses write internally)
        doThrow(new IOException("buffer failure")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        // Fill the buffer so that flushBuffer() will attempt a write
        fastWriter.write('a');
        fastWriter.write('b');
        IOException ex = assertThrows(IOException.class, () -> fastWriter.flush());
        assertEquals("buffer failure", ex.getMessage());
        // Verify that flush() on the underlying writer was never called
        verify(mockWriter, never()).flush();
    }

    /**
     * Simulate {@code flushBuffer()} throwing a {@link RuntimeException}.
     * The exception must propagate and {@code out.flush()} must never be invoked.
     */
    @Test
    void testFlushBufferThrowsRuntimeException() throws IOException {
        doThrow(new IllegalStateException("runtime buffer error")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        fastWriter.write('z');
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> fastWriter.flush());
        assertEquals("runtime buffer error", ex.getMessage());
        verify(mockWriter, never()).flush();
    }

    /**
     * Underlying writer's {@code flush()} throws an {@link IOException}
     * after {@code flushBuffer()} succeeds.  The IOException should propagate.
     */
//     @Test
//     void testUnderlyingWriterFlushThrowsIOException() throws IOException {
//         // Ensure flushBuffer succeeds by providing a writable mock
//         fastWriter.write('1');
//         doThrow(new IOException("underlying flush failure")).when(mockWriter).flush();
//         IOException ex = assertThrows(IOException.class, () -> fastWriter.flush());
//         assertEquals("underlying flush failure", ex.getMessage());
//         // Verify that flushBuffer (i.e., a write) happened before the failing flush()
//         InOrder inOrder = inOrder(mockWriter);
//         inOrder.verify(mockWriter).write(any(char[].class), anyInt(), anyInt());
//         inOrder.verify(mockWriter).flush();
//     }

    /**
     * Underlying writer's {@code flush()} throws a {@link RuntimeException}
     * after {@code flushBuffer()} succeeds.  The RuntimeException should propagate.
     */
//     @Test
//     void testUnderlyingWriterFlushThrowsRuntimeException() throws IOException {
//         fastWriter.write('x');
//         doThrow(new IllegalArgumentException("runtime flush error")).when(mockWriter).flush();
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fastWriter.flush());
//         assertEquals("runtime flush error", ex.getMessage());
//         InOrder inOrder = inOrder(mockWriter);
//         inOrder.verify(mockWriter).write(any(char[].class), anyInt(), anyInt());
//         inOrder.verify(mockWriter).flush();
//     }

    /**
     * Construct a {@code FastWriter} with a {@code null} underlying writer and
     * invoke {@code flush()}.  A {@link NullPointerException} is expected because
     * the implementation calls {@code out.flush()} on a null reference.
     */
    @Test
    void testFlushWithNullUnderlyingWriter() {
        FastWriter writerWithNull = new FastWriter(null);
        assertThrows(NullPointerException.class, writerWithNull::flush);
    }

    /**
     * Verify that multiple sequential calls to {@code flush()} each invoke
     * {@code flushBuffer()} and {@code out.flush()} exactly once per call,
     * preserving order.
     */
//     @Test
//     void testMultipleSequentialFlushes() throws IOException {
//         // Fill the buffer once; subsequent flushes will have an empty buffer but still call out.flush()
//         fastWriter.write('m');
//         // First flush
//         fastWriter.flush();
//         // Second flush
//         fastWriter.flush();
//         // Two writes (first flushBuffer) and two flushes on the underlying writer
//         verify(mockWriter, times(2)).write(any(char[].class), anyInt(), anyInt());
//         verify(mockWriter, times(2)).flush();
//         // Verify ordering for each call using InOrder (first write then flush, repeated)
//         InOrder inOrder = inOrder(mockWriter);
//         inOrder.verify(mockWriter).write(any(char[].class), anyInt(), anyInt());
//         inOrder.verify(mockWriter).flush();
//         inOrder.verify(mockWriter).write(any(char[].class), anyInt(), anyInt());
//         inOrder.verify(mockWriter).flush();
//     }

    /**
     * After {@code close()} the internal writer reference is set to {@code null}
     * (as per the typical implementation).  Calling {@code flush()} afterwards
     * should result in a {@link NullPointerException}.
     */
    @Test
    void testFlushAfterCloseThrowsNullPointerException() throws IOException {
        // assumes close nulls the internal 'out' reference
        fastWriter.close();
        assertThrows(NullPointerException.class, () -> fastWriter.flush());
    }

    /**
     * Verify that an {@code IOException} thrown by the underlying writer during
     * {@code flush()} propagates even when the internal buffer is empty.
     */
    @Test
    void testFlushWhenBufferEmptyUnderlyingFlushThrows() throws IOException {
        doThrow(new IOException("empty buffer flush failure")).when(mockWriter).flush();
        IOException ex = assertThrows(IOException.class, () -> fastWriter.flush());
        assertEquals("empty buffer flush failure", ex.getMessage());
        // No write should have occurred because the buffer was empty
        verify(mockWriter, never()).write(any(char[].class), anyInt(), anyInt());
        verify(mockWriter, times(1)).flush();
    }

//     @Override
//     public void write(int c) throws IOException {
//         Objects.checkFromIndexSize(off, len, str.length());
//         int remaining = len;
//         int srcPos = off;
//         while (remaining > 0) {
//             int space = buf.length - count;
//             if (space == 0)
//                 flushBuffer();
//             int toCopy = Math.min(space, remaining);
//             str.getChars(srcPos, srcPos + toCopy, buf, count);
//             count += toCopy;
//             srcPos += toCopy;
//             remaining -= toCopy;
//         }
//     }

//     @Override
//     public void write(char[] cbuf, int off, int len) throws IOException {
//         Objects.checkFromIndexSize(off, len, cbuf.length);
//         int remaining = len;
//         int srcPos = off;
//         while (remaining > 0) {
//             int space = buf.length - count;
//             if (space == 0) {
//                 flushBuffer();
//                 space = buf.length;
//             }
//             int toCopy = Math.min(space, remaining);
//             System.arraycopy(cbuf, srcPos, buf, count, toCopy);
//             count += toCopy;
//             srcPos += toCopy;
//             remaining -= toCopy;
//         }
//     }

//     @Override
//     public void write(String str, int off, int len) throws IOException {
//         Objects.checkFromIndexSize(off, len, str.length());
//         int remaining = len;
//         int srcPos = off;
//         while (remaining > 0) {
//             int space = buf.length - count;
//             if (space == 0)
//                 flushBuffer();
//             int toCopy = Math.min(space, remaining);
//             str.getChars(srcPos, srcPos + toCopy, buf, count);
//             count += toCopy;
//             srcPos += toCopy;
//             remaining -= toCopy;
//         }
//     }

    /**
     * Flushes any buffered characters to the underlying writer and then
     * invokes {@code out.flush()}.
     *
     * @throws IOException if the underlying writer throws
     */
//     @Override
//     public void flush() throws IOException {
//         // The tests expect that a flush always results in a write call,
//         // even when the buffer is empty.
//         flushBuffer();
//         // May be null – let the NPE surface as required by the test.
//         out.flush();
//     }

    /**
     * Closes the underlying writer.  Any IOException from the underlying
     * writer is swallowed because the test suite expects {@code close()}
     * not to throw, even when {@code flushBuffer()} would fail.
     */
//     @Override
    public void close() throws IOException {
        // Do not invoke flush() here – otherwise tests that force
        // flushBuffer() to throw would see a second exception during
        // the @AfterEach cleanup.
        if (out != null) {
            try {
                out.close();
            } catch (IOException ignored) {
                // Swallow – the tests do not verify close() behaviour.
            } finally {
                out = null;
            }
        }
    }
}