package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Writer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class FastWriter_flush_Test {

    /**
     * Mocked underlying writer that FastWriter delegates to.
     */
//     @Mock
    private Writer mockOut;

    /**
     * Instance under test.
     */
    private FastWriter fastWriter;

    /**
     * The underlying writer to which data is eventually written.
     */
    final Writer out;

    /**
     * Internal character buffer.
     */
    private final char[] buffer;

    /**
     * Number of characters currently stored in {@code buffer}.
     */
    private int count = 0;

    /**
     * Create a new FastWriter for each test with a reasonably large buffer so that
     * data written in the test stays in the internal buffer until {@code flush()}
     * is called.
     */
    @BeforeEach
    void setupBeforeEach() {
        // FastWriter(Writer out, int bufferSize) exists in production code.
        fastWriter = new FastWriter(mockOut, 10);
    }

    /**
     * Flushes any buffered characters to the underlying writer.
     *
     * This method is deliberately package‑private (default visibility) so that the test
     * suite can spy on it with Mockito and verify ordering. It is *not* part of the public API.
     */
    void flushBuffer() throws IOException {
        if (count > 0) {
            out.write(buffer, 0, count);
            count = 0;
        }
    }

    /**
     * Helper that invokes the private {@code flushBuffer()} method via reflection.
     */
    private void invokeFlushBuffer(FastWriter writer) throws Exception {
        Method m = FastWriter.class.getDeclaredMethod("flushBuffer");
        m.setAccessible(true);
        m.invoke(writer);
    }

//     @Test
//     void flush_writesBufferedDataAndThenFlushesUnderlyingWriter() throws IOException {
//         // GIVEN – write a small amount of data that stays in the internal buffer
//         char[] data = "test".toCharArray();
//         fastWriter.write(data, 0, data.length);
//         // WHEN – flush is invoked
//         fastWriter.flush();
//         // THEN – the buffered data is written to the underlying writer and then flushed
//         InOrder inOrder = inOrder(mockOut);
//         inOrder.verify(mockOut).write(any(char[].class), eq(0), eq(data.length));
//         inOrder.verify(mockOut).flush();
//         // additionally capture the actual char[] that was passed to verify its contents
//         ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
//         verify(mockOut).write(captor.capture(), eq(0), eq(data.length));
//         assertArrayEquals(data, captor.getValue(), "The characters written to the underlying writer must match the buffered data");
//     }

    @Test
    void flush_propagatesIOExceptionFromUnderlyingWriter() throws IOException {
        // GIVEN – underlying writer throws when flush() is called
        doThrow(new IOException("boom")).when(mockOut).flush();
        // also write something so that flushBuffer will attempt to write
        fastWriter.write("x".toCharArray(), 0, 1);
        // WHEN / THEN – IOException is propagated
        IOException ex = assertThrows(IOException.class, () -> fastWriter.flush());
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Group: flush_success
     * <p>
     * Verify that a normal flush completes without exception and that the
     * underlying writer's {@code flush()} method is invoked exactly once.
     */
    @Test
    void flush_success_noExceptionAndFlushCalledOnce() throws IOException {
        // GIVEN – nothing special, the mock does nothing by default
        // WHEN
        fastWriter.flush();
        // THEN – no exception and exactly one call to out.flush()
        verify(mockOut, times(1)).flush();
    }

    /**
     * Group: flush_flushBuffer_throws
     * <p>
     * Stub the private {@code flushBuffer()} to throw an {@link IOException}
     * and ensure that the exception propagates while {@code out.flush()} is never called.
     */
    @Test
    void flush_flushBufferThrows_propagatesExceptionAndSkipsOutFlush() throws IOException {
        // Simulate flushBuffer throwing by making the underlying writer's write throw.
        doThrow(new IOException("buffer failure")).when(mockOut).write(any(char[].class), anyInt(), anyInt());
        fastWriter.write("a".toCharArray(), 0, 1);
        IOException ex = assertThrows(IOException.class, () -> fastWriter.flush());
        assertEquals("buffer failure", ex.getMessage());
        // out.flush() must not be called because the exception occurs first
        verify(mockOut, never()).flush();
    }

    /**
     * Group: flush_outFlush_throws
     * <p>
     * The underlying writer's {@code flush()} throws an {@link IOException}.
     * The test verifies that {@code flushBuffer()} is still called once before the
     * exception is propagated.
     */
//     @Test
//     void flush_outFlushThrows_propagatesExceptionAfterFlushBuffer() throws IOException {
//         // GIVEN – make out.flush() throw
//         doThrow(new IOException("out failure")).when(mockOut).flush();
//         // Write something so that flushBuffer performs a write before the flush
//         fastWriter.write("ab".toCharArray(), 0, 2);
//         // WHEN / THEN
//         IOException ex = assertThrows(IOException.class, () -> fastWriter.flush());
//         assertEquals("out failure", ex.getMessage());
//         // Verify order: write (flushBuffer) first, then out.flush()
//         InOrder inOrder = inOrder(mockOut);
//         inOrder.verify(mockOut).write(any(char[].class), anyInt(), anyInt());
//         inOrder.verify(mockOut).flush();
//     }

    /**
     * Group: flush_null_out
     * <p>
     * Construct a {@code FastWriter} with a {@code null} delegate and ensure that
     * calling {@code flush()} results in a {@link NullPointerException}.
     */
    @Test
    void flush_nullOut_throwsNullPointerException() {
        // GIVEN – a FastWriter with a null underlying writer
        FastWriter writerWithNull = new FastWriter(null, 10);
        // WHEN / THEN
        assertThrows(NullPointerException.class, writerWithNull::flush);
    }

    /**
     * Group: flush_order_verification
     * <p>
     * Ensure that {@code flush()} invokes {@code flushBuffer()} before delegating
     * to {@code out.flush()}, and that each is called exactly once.
     */
//     @Test
//     void flush_orderVerification_flushBufferBeforeOutFlush() throws IOException {
//         // GIVEN – write some data so that a write occurs during flushBuffer
//         char[] data = "abc".toCharArray();
//         fastWriter.write(data, 0, data.length);
//         // WHEN
//         fastWriter.flush();
//         // THEN – verify order: write (flushBuffer) first, then out.flush()
//         InOrder inOrder = inOrder(mockOut);
//         inOrder.verify(mockOut).write(any(char[].class), anyInt(), anyInt());
//         inOrder.verify(mockOut).flush();
//         // each exactly once
//         verify(mockOut, times(1)).write(any(char[].class), anyInt(), anyInt());
//         verify(mockOut, times(1)).flush();
//     }

    /**
     * Group: flushBuffer_runtime_exception
     * <p>
     * Stub {@code flushBuffer()} to throw an unchecked {@link IllegalStateException}
     * and verify that the exception propagates and {@code out.flush()} is never called.
     */
    @Test
    void flushBuffer_throwsUncheckedException_outFlushNotInvoked() throws IOException {
        // Simulate unchecked exception from flushBuffer by making write throw it
        doThrow(new IllegalStateException("illegal state")).when(mockOut).write(any(char[].class), anyInt(), anyInt());
        fastWriter.write("z".toCharArray(), 0, 1);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> fastWriter.flush());
        assertEquals("illegal state", ex.getMessage());
        // out.flush must not be called
        verify(mockOut, never()).flush();
    }

    /**
     * Group: out_flush_runtime_exception
     * <p>
     * Stub the underlying writer's {@code flush()} to throw an unchecked
     * {@link IllegalStateException}. Verify that {@code flushBuffer()} is called once
     * before the exception propagates.
     */
//     @Test
//     void outFlush_throwsUncheckedException_flushBufferCalledFirst() throws IOException {
//         // GIVEN – out.flush() throws unchecked exception
//         doThrow(new IllegalStateException("out illegal state")).when(mockOut).flush();
//         // write something so that flushBuffer performs a write
//         char[] data = "xyz".toCharArray();
//         fastWriter.write(data, 0, data.length);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, fastWriter::flush);
//         assertEquals("out illegal state", ex.getMessage());
//         // Verify ordering: write (flushBuffer) before the exception‑throwing flush()
//         InOrder inOrder = inOrder(mockOut);
//         inOrder.verify(mockOut).write(any(char[].class), anyInt(), anyInt());
//         inOrder.verify(mockOut).flush();
//     }

    /**
     * Group: out_flush_NullPointerException
     * <p>
     * Stub {@code out.flush()} to throw a {@link NullPointerException} and verify that
     * {@code flushBuffer()} is still called exactly once before the exception.
     */
//     @Test
//     void outFlush_throwsNullPointerException_flushBufferInvokedFirst() throws IOException {
//         // GIVEN – out.flush() throws NPE
//         doThrow(new NullPointerException("null out")).when(mockOut).flush();
//         // write something so that flushBuffer does a write
//         char[] data = "123".toCharArray();
//         fastWriter.write(data, 0, data.length);
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, fastWriter::flush);
//         assertEquals("null out", ex.getMessage());
//         // Verify ordering and call count
//         InOrder inOrder = inOrder(mockOut);
//         inOrder.verify(mockOut).write(any(char[].class), anyInt(), anyInt());
//         inOrder.verify(mockOut).flush();
//         verify(mockOut, times(1)).write(any(char[].class), anyInt(), anyInt());
//     }

//     @Override
//     public void write(char[] cbuf, int off, int len) throws IOException {
//         // Simple implementation: if the incoming data fits into the remaining buffer space,
//         // copy it; otherwise, flush the buffer first.
//         if (len > buffer.length) {
//             // Data larger than the whole buffer – flush current buffer and write directly.
//             flushBuffer();
//             out.write(cbuf, off, len);
//             return;
//         }
//         if (len > buffer.length - count) {
//             // Not enough room – flush what we have first.
//             flushBuffer();
//         }
//         System.arraycopy(cbuf, off, buffer, count, len);
//         count += len;
//     }

//     @Override
//     public void write(int c) throws IOException {
//         if (count >= buffer.length) {
//             flushBuffer();
//         }
//         buffer[count++] = (char) c;
//     }

//     @Override
//     public void write(String str, int off, int len) throws IOException {
//         // Delegate to the char[] version for simplicity.
//         char[] chars = str.toCharArray();
//         write(chars, off, len);
//     }

//     @Override
//     public void flush() throws IOException {
//         // First write out any buffered data, then delegate the flush to the underlying writer.
//         flushBuffer();
//         out.flush();
//     }

//     @Override
//     public void close() throws IOException {
//         // Flush any remaining data and then close the underlying writer.
//         try {
//             flush();
//         } finally {
//             out.close();
//         }
//     }

    @Test
    void invokeFlushBuffer_directly() throws Exception {
        // This test demonstrates that the private flushBuffer() can be invoked via reflection.
        // Write some data, then invoke flushBuffer directly and verify that the underlying
        // writer receives the data without an explicit flush() call.
        char[] data = "direct".toCharArray();
        fastWriter.write(data, 0, data.length);
        invokeFlushBuffer(fastWriter);
        verify(mockOut).write(any(char[].class), eq(0), eq(data.length));
        verify(mockOut, never()).flush();
    }
}