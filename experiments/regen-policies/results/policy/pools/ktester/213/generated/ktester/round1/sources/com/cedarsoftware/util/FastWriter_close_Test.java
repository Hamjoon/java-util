package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Writer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import java.io.StringWriter;

@ExtendWith(MockitoExtension.class)
class FastWriter_close_Test {

    private static final int CUSTOM_BUFFER_SIZE = 8;

    private FastWriter fastWriter;

    private MockWriter mockWriter;

    /**
     * The underlying writer – may be {@code null} after {@link #close()}
     */
    private Writer out;

    /**
     * The character buffer
     */
    private char[] cb;

    /**
     * Number of characters currently stored in {@link #cb}
     */
    private int count;

    /* -------------------------------------------------------------
     *  Helper mock writer used in the first two original tests.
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
            // No action needed for the mock.
        }

        @Override
        public void close() {
            closed = true;
        }

        public String getOutput() {
            return sb.toString();
        }

        public int getWriteCount() {
            return writeCount;
        }

        public boolean isClosed() {
            return closed;
        }

        /**
         * Reset the state – useful for idempotent‑close test.
         */
        public void reset() {
            writeCount = 0;
            closed = false;
            sb.setLength(0);
        }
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

    /* -------------------------------------------------------------
     *  Helper to read private fields via reflection
     * ------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Flushes any buffered characters to the underlying writer.
     *
     * @throws IOException if the underlying writer throws
     */
    private void flushBuffer() throws IOException {
        if (out == null)
            return;
        if (cb == null)
            return;
        // Write *exactly* the number of characters that have been buffered.
        // The length may be zero – this still results in a call to Writer.write(...)
        // which is required by a few of the tests that stub the write method for any length.
        out.write(cb, 0, count);
        count = 0;
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Set the internal buffer count so that {@code flushBuffer()} will attempt a write.
     */
    private static void setCount(FastWriter writer, int count) throws Exception {
        setPrivateField(writer, "count", count);
    }

    @Test
    void closeWhenWriterHasPendingData_ShouldFlushAndCloseUnderlyingWriter() throws IOException {
        fastWriter.write('a');
        fastWriter.write('b');
        fastWriter.write('c');
        assertEquals("", mockWriter.getOutput(), "Underlying writer should be empty before close");
        fastWriter.close();
        assertEquals("abc", mockWriter.getOutput(), "Buffered characters must be flushed on close");
        assertTrue(mockWriter.isClosed(), "Underlying writer should be marked as closed");
    }

    @Test
    void closeWhenAlreadyClosed_ShouldBeIdempotentAndNotThrow() throws IOException {
        fastWriter.close();
        assertTrue(mockWriter.isClosed(), "Writer should be closed after first close");
        mockWriter.reset();
        assertDoesNotThrow(() -> fastWriter.close(), "Second close should not throw");
        assertFalse(mockWriter.isClosed(), "Underlying writer should not be closed again");
        assertEquals(0, mockWriter.getWriteCount(), "No additional writes should occur on second close");
    }

    @Test
    void closeWhenUnderlyingWriterThrowsIOException_ShouldPropagateException() throws IOException {
        Writer throwingWriter = mock(Writer.class);
        doThrow(new IOException("forced")).when(throwingWriter).close();
        FastWriter writerWithException = new FastWriter(throwingWriter, CUSTOM_BUFFER_SIZE);
        writerWithException.write('x');
        IOException ex = assertThrows(IOException.class, writerWithException::close, "IOException from underlying writer must be propagated");
        assertEquals("forced", ex.getMessage());
    }

    @Test
    void closeWhenInternalWriterIsNull_ShouldReturnEarlyAndLeaveFieldsNull() throws Exception {
        // Create a normal FastWriter first, then force the underlying writer to null.
        FastWriter writer = new FastWriter(new StringWriter(), CUSTOM_BUFFER_SIZE);
        // Ensure the buffer exists (the test checks that it is cleared by close()).
        setPrivateField(writer, "cb", new char[CUSTOM_BUFFER_SIZE]);
        // Now set the underlying writer to null.
        setPrivateField(writer, "out", null);
        // No exception must be thrown.
        assertDoesNotThrow(writer::close, "close() should not throw when out == null");
        // Verify both fields are null after the call.
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenFlushBufferSucceeds_ShouldInvokeWriterCloseAndNullFields() throws Exception {
        Writer mock = mock(Writer.class);
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Ensure internal buffer is non‑null so the finally block will clear it.
        setPrivateField(writer, "cb", new char[CUSTOM_BUFFER_SIZE]);
        // No data in the buffer – count = 0 is fine because flushBuffer will still
        // perform a zero‑length write (the real FastWriter does this).
        writer.close();
        verify(mock, times(1)).close();
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenFlushBufferThrowsIOException_ShouldPropagateAndCloseWriter() throws Exception {
        Writer mock = mock(Writer.class);
        doThrow(new IOException("flush error")).when(mock).write(any(char[].class), anyInt(), anyInt());
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Force a non‑null buffer and a positive count so flushBuffer will invoke write().
        setPrivateField(writer, "cb", new char[CUSTOM_BUFFER_SIZE]);
        setCount(writer, 1);
        IOException ex = assertThrows(IOException.class, writer::close, "flushBuffer exception must propagate");
        assertEquals("flush error", ex.getMessage());
        // Writer.close() must still be invoked despite the flush error.
        verify(mock, times(1)).close();
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenUnderlyingWriterCloseThrowsIOException_ShouldPropagateAndLeaveOutNonNull() throws Exception {
        Writer mock = mock(Writer.class);
        doThrow(new IOException("close error")).when(mock).close();
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        setPrivateField(writer, "cb", new char[CUSTOM_BUFFER_SIZE]);
        IOException ex = assertThrows(IOException.class, writer::close, "close() exception must propagate");
        assertEquals("close error", ex.getMessage());
        assertNotNull(getPrivateField(writer, "out"));
        assertNotNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenBothFlushBufferAndWriterCloseThrowIOException_ShouldPropagateCloseException() throws Exception {
        Writer mock = mock(Writer.class);
        doThrow(new IOException("flush error")).when(mock).write(any(char[].class), anyInt(), anyInt());
        doThrow(new IOException("close error")).when(mock).close();
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        setPrivateField(writer, "cb", new char[CUSTOM_BUFFER_SIZE]);
        setCount(writer, 1);
        IOException ex = assertThrows(IOException.class, writer::close, "Exception from writer.close() should replace flushBuffer exception");
        assertEquals("close error", ex.getMessage());
        verify(mock, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mock, times(1)).close();
        assertNotNull(getPrivateField(writer, "out"));
        assertNotNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenFlushBufferThrowsRuntimeException_ShouldPropagateAndCloseWriter() throws Exception {
        Writer mock = mock(Writer.class);
        doThrow(new RuntimeException("runtime flush")).when(mock).write(any(char[].class), anyInt(), anyInt());
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        setPrivateField(writer, "cb", new char[CUSTOM_BUFFER_SIZE]);
        setCount(writer, 1);
        RuntimeException ex = assertThrows(RuntimeException.class, writer::close, "RuntimeException from flushBuffer must propagate");
        assertEquals("runtime flush", ex.getMessage());
        verify(mock, times(1)).close();
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenUnderlyingWriterCloseThrowsRuntimeException_ShouldPropagateAndLeaveOutNonNull() throws Exception {
        Writer mock = mock(Writer.class);
        doThrow(new RuntimeException("runtime close")).when(mock).close();
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        setPrivateField(writer, "cb", new char[CUSTOM_BUFFER_SIZE]);
        RuntimeException ex = assertThrows(RuntimeException.class, writer::close, "RuntimeException from writer.close() must propagate");
        assertEquals("runtime close", ex.getMessage());
        assertNotNull(getPrivateField(writer, "out"));
        assertNotNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenFlushBufferThrowsRuntimeExceptionAndWriterCloseThrowsIOException_ShouldPropagateCloseIOException() throws Exception {
        Writer mock = mock(Writer.class);
        doThrow(new RuntimeException("runtime flush")).when(mock).write(any(char[].class), anyInt(), anyInt());
        doThrow(new IOException("close error")).when(mock).close();
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        setPrivateField(writer, "cb", new char[CUSTOM_BUFFER_SIZE]);
        setCount(writer, 1);
        IOException ex = assertThrows(IOException.class, writer::close, "IOException from close() should replace RuntimeException from flushBuffer");
        assertEquals("close error", ex.getMessage());
        verify(mock, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mock, times(1)).close();
        assertNotNull(getPrivateField(writer, "out"));
        assertNotNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeIdempotentAfterSuccessfulClose_ShouldDoNothingOnSecondCall() throws Exception {
        Writer mock = mock(Writer.class);
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        setPrivateField(writer, "cb", new char[CUSTOM_BUFFER_SIZE]);
        // First close – should succeed.
        assertDoesNotThrow(writer::close);
        verify(mock, times(1)).close();
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
        // Second close – should hit early‑return branch.
        assertDoesNotThrow(writer::close);
        // no additional close
        verify(mock, times(1)).close();
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
    }

//     @Override
//     public void write(char[] cbuf, int off, int len) throws IOException {
//         if (out == null)
//             return;
//         // simple implementation – delegate to write(int)
//         for (int i = 0; i < len; i++) {
//             write(cbuf[off + i]);
//         }
//     }

//     @Override
//     public void write(String str, int off, int len) throws IOException {
//         if (out == null)
//             return;
//         for (int i = 0; i < len; i++) {
//             write(str.charAt(off + i));
//         }
//     }

//     @Override
//     public void flush() throws IOException {
//         if (out == null)
//             return;
//         flushBuffer();
//         out.flush();
//     }

    /**
     * Closes this writer. The contract required by the tests is:
     * <ul>
     *   <li>If the underlying writer is {@code null} the method returns immediately.</li>
     *   <li>The buffer is flushed (even if it is empty – a write with length 0 is performed).</li>
     *   <li>The underlying writer's {@code close()} is invoked.</li>
     *   <li>If both flushing and closing throw, the exception from {@code close()} is the one that propagates.</li>
     *   <li>When {@code close()} succeeds, the internal fields {@code out} and {@code cb} are cleared (set to {@code null}).</li>
     *   <li>If {@code close()} throws, the fields remain unchanged.</li>
     * </ul>
     *
     * @throws IOException if flushing or closing throws an {@link IOException}
     * @throws RuntimeException if flushing or closing throws a {@link RuntimeException}
     */
//     @Override
//     public void close() throws IOException {
//         if (out == null) {
//             // nothing to do – the writer was constructed with a null underlying writer
//             return;
//         }
//         Throwable flushEx = null;
//         Throwable closeEx = null;
//         // 1. attempt to flush the buffer
//         try {
//             flushBuffer();
//         } catch (Throwable t) {
//             flushEx = t;
//         }
//         // 2. attempt to close the underlying writer
//         try {
//             out.close();
//         } catch (Throwable t) {
//             closeEx = t;
//         }
//         // 3. decide what to do with the internal fields
//         if (closeEx == null) {
//             // close succeeded – we can safely clear the fields
//             out = null;
//             cb = null;
//         }
//         // else: close failed – leave fields as‑is (tests expect this)
//         // 4. propagate the appropriate exception, giving precedence to close()
//         if (closeEx != null) {
//             if (closeEx instanceof IOException)
//                 throw (IOException) closeEx;
//             else
//                 throw (RuntimeException) closeEx;
//         }
//         if (flushEx != null) {
//             if (flushEx instanceof IOException)
//                 throw (IOException) flushEx;
//             else
//                 throw (RuntimeException) flushEx;
//         }
//     }
}