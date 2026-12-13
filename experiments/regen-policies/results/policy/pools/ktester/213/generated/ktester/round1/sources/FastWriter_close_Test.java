package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Writer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FastWriter_close_Test {

    private static final int CUSTOM_BUFFER_SIZE = 8;

    private FastWriter fastWriter;

    private MockWriter mockWriter;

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
        // Ensure the FastWriter is closed after each test to avoid side‑effects.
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

    @Test
    void closeWhenWriterHasPendingData_ShouldFlushAndCloseUnderlyingWriter() throws IOException {
        // Write fewer characters than the buffer size so they stay in the internal buffer.
        fastWriter.write('a');
        fastWriter.write('b');
        fastWriter.write('c');
        // At this point nothing has been written to the underlying writer.
        assertEquals("", mockWriter.getOutput(), "Underlying writer should be empty before close");
        // Close the FastWriter – this should flush the buffer and then close the writer.
        fastWriter.close();
        // Verify that the buffered characters were flushed.
        assertEquals("abc", mockWriter.getOutput(), "Buffered characters must be flushed on close");
        // Verify that the underlying writer was closed exactly once.
        assertTrue(mockWriter.isClosed(), "Underlying writer should be marked as closed");
    }

    @Test
    void closeWhenAlreadyClosed_ShouldBeIdempotentAndNotThrow() throws IOException {
        // First close – normal behavior.
        fastWriter.close();
        assertTrue(mockWriter.isClosed(), "Writer should be closed after first close");
        // Reset tracking flags to ensure a second close does not invoke close again.
        mockWriter.reset();
        // Second close – should be a no‑op and must not throw.
        assertDoesNotThrow(() -> fastWriter.close(), "Second close should not throw");
        // Underlying writer must not receive another close call.
        assertFalse(mockWriter.isClosed(), "Underlying writer should not be closed again");
        assertEquals(0, mockWriter.getWriteCount(), "No additional writes should occur on second close");
    }

    @Test
    void closeWhenUnderlyingWriterThrowsIOException_ShouldPropagateException() throws IOException {
        // Use a Mockito mock to force an IOException on close().
        Writer throwingWriter = mock(Writer.class);
        doThrow(new IOException("forced")).when(throwingWriter).close();
        FastWriter writerWithException = new FastWriter(throwingWriter, CUSTOM_BUFFER_SIZE);
        // write something to ensure flushBuffer is exercised
        writerWithException.write('x');
        IOException ex = assertThrows(IOException.class, writerWithException::close, "IOException from underlying writer must be propagated");
        assertEquals("forced", ex.getMessage());
    }

    @Test
    void closeWhenInternalWriterIsNull_ShouldReturnEarlyAndLeaveFieldsNull() throws Exception {
        // Create a FastWriter with a null underlying writer by using reflection.
        FastWriter writer = new FastWriter(null, CUSTOM_BUFFER_SIZE);
        // Force the private field 'out' to null (it already is) and 'cb' to a non‑null array.
        Field cbField = writer.getClass().getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[CUSTOM_BUFFER_SIZE]);
        // No exception must be thrown.
        assertDoesNotThrow(writer::close, "close() should not throw when out == null");
        // Verify that both fields are still null (out already null, cb cleared by method).
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenFlushBufferSucceeds_ShouldInvokeWriterCloseAndNullFields() throws Exception {
        // Normal case – writer is a mock that records close().
        Writer mock = mock(Writer.class);
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Ensure internal buffer is non‑null so the finally block will clear it.
        Field cbField = writer.getClass().getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[CUSTOM_BUFFER_SIZE]);
        writer.close();
        // Verify close() was called exactly once.
        verify(mock, times(1)).close();
        // After close, private fields must be null.
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenFlushBufferThrowsIOException_ShouldPropagateAndCloseWriter() throws Exception {
        // Mock writer that throws IOException on write (used by flushBuffer).
        Writer mock = mock(Writer.class);
        doThrow(new IOException("flush error")).when(mock).write(any(char[].class), anyInt(), anyInt());
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Force a non‑null buffer so flushBuffer will attempt to write.
        Field cbField = writer.getClass().getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[CUSTOM_BUFFER_SIZE]);
        IOException ex = assertThrows(IOException.class, writer::close, "flushBuffer exception must propagate");
        assertEquals("flush error", ex.getMessage());
        // Writer.close() must still be invoked despite the flush error.
        verify(mock, times(1)).close();
        // out should be null because the finally block executed after the exception.
        assertNull(getPrivateField(writer, "out"));
        // cb must be cleared in finally.
        assertNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenUnderlyingWriterCloseThrowsIOException_ShouldPropagateAndLeaveOutNonNull() throws Exception {
        // Mock writer that throws on close().
        Writer mock = mock(Writer.class);
        doThrow(new IOException("close error")).when(mock).close();
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Ensure cb is non‑null so we can check its state later.
        Field cbField = writer.getClass().getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[CUSTOM_BUFFER_SIZE]);
        IOException ex = assertThrows(IOException.class, writer::close, "close() exception must propagate");
        assertEquals("close error", ex.getMessage());
        // out must remain non‑null because the assignment after close() never ran.
        assertNotNull(getPrivateField(writer, "out"));
        // cb is cleared *after* out.close() line, but since close threw, that line is not reached.
        // Therefore cb should stay unchanged (still non‑null).
        assertNotNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenBothFlushBufferAndWriterCloseThrowIOException_ShouldPropagateCloseException() throws Exception {
        // Mock writer that throws on write (flushBuffer) and also on close().
        Writer mock = mock(Writer.class);
        doThrow(new IOException("flush error")).when(mock).write(any(char[].class), anyInt(), anyInt());
        doThrow(new IOException("close error")).when(mock).close();
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Ensure buffer is non‑null.
        Field cbField = writer.getClass().getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[CUSTOM_BUFFER_SIZE]);
        IOException ex = assertThrows(IOException.class, writer::close, "Exception from writer.close() should replace flushBuffer exception");
        assertEquals("close error", ex.getMessage());
        // Verify both write and close were attempted.
        verify(mock, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mock, times(1)).close();
        // Since close threw, out stays non‑null and cb stays non‑null.
        assertNotNull(getPrivateField(writer, "out"));
        assertNotNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenFlushBufferThrowsRuntimeException_ShouldPropagateAndCloseWriter() throws Exception {
        // Mock writer that throws RuntimeException on write.
        Writer mock = mock(Writer.class);
        doThrow(new RuntimeException("runtime flush")).when(mock).write(any(char[].class), anyInt(), anyInt());
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Ensure buffer is non‑null.
        Field cbField = writer.getClass().getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[CUSTOM_BUFFER_SIZE]);
        RuntimeException ex = assertThrows(RuntimeException.class, writer::close, "RuntimeException from flushBuffer must propagate");
        assertEquals("runtime flush", ex.getMessage());
        // Writer.close() must still be called.
        verify(mock, times(1)).close();
        // After finally, out and cb are cleared.
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenUnderlyingWriterCloseThrowsRuntimeException_ShouldPropagateAndLeaveOutNonNull() throws Exception {
        // Mock writer that throws RuntimeException on close().
        Writer mock = mock(Writer.class);
        doThrow(new RuntimeException("runtime close")).when(mock).close();
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Ensure buffer is non‑null.
        Field cbField = writer.getClass().getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[CUSTOM_BUFFER_SIZE]);
        RuntimeException ex = assertThrows(RuntimeException.class, writer::close, "RuntimeException from writer.close() must propagate");
        assertEquals("runtime close", ex.getMessage());
        // out must remain non‑null because assignment after close never runs.
        assertNotNull(getPrivateField(writer, "out"));
        // cb stays non‑null for the same reason.
        assertNotNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeWhenFlushBufferThrowsRuntimeExceptionAndWriterCloseThrowsIOException_ShouldPropagateCloseIOException() throws Exception {
        // Mock writer that throws RuntimeException on write and IOException on close.
        Writer mock = mock(Writer.class);
        doThrow(new RuntimeException("runtime flush")).when(mock).write(any(char[].class), anyInt(), anyInt());
        doThrow(new IOException("close error")).when(mock).close();
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Ensure buffer is non‑null.
        Field cbField = writer.getClass().getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[CUSTOM_BUFFER_SIZE]);
        IOException ex = assertThrows(IOException.class, writer::close, "IOException from close() should replace RuntimeException from flushBuffer");
        assertEquals("close error", ex.getMessage());
        // Verify both write and close were invoked.
        verify(mock, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mock, times(1)).close();
        // Since close threw, out and cb remain non‑null.
        assertNotNull(getPrivateField(writer, "out"));
        assertNotNull(getPrivateField(writer, "cb"));
    }

    @Test
    void closeIdempotentAfterSuccessfulClose_ShouldDoNothingOnSecondCall() throws Exception {
        // Normal writer.
        Writer mock = mock(Writer.class);
        FastWriter writer = new FastWriter(mock, CUSTOM_BUFFER_SIZE);
        // Ensure buffer is non‑null.
        Field cbField = writer.getClass().getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[CUSTOM_BUFFER_SIZE]);
        // First close – should succeed.
        assertDoesNotThrow(writer::close);
        // Verify close called once and fields cleared.
        verify(mock, times(1)).close();
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
        // Second close – should hit early‑return branch.
        assertDoesNotThrow(writer::close);
        // No additional close call.
        verify(mock, times(1)).close();
        // Fields remain null.
        assertNull(getPrivateField(writer, "out"));
        assertNull(getPrivateField(writer, "cb"));
    }
}
