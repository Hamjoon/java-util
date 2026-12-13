package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Writer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FastWriter_close_Test {

    @Mock
    private Writer // underlying writer used by FastWriter
    mockWriter;

    // instance under test
    private FastWriter fastWriter;

    @BeforeEach
    void setupBeforeEach() {
        // FastWriter requires a non‑null Writer and a positive buffer size.
        // Use a small buffer size for simplicity.
        fastWriter = new FastWriter(mockWriter, 16);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the FastWriter is closed after each test to avoid side‑effects.
        try {
            fastWriter.close();
        } catch (IOException ignored) {
            // ignored – each test verifies the behaviour of close itself
        }
    }

    /* --------------------------------------------------------------------- *
     * Helper methods for reflection access to private fields.
     * --------------------------------------------------------------------- */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = FastWriter.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = FastWriter.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Verify that {@code FastWriter.close()} delegates to the underlying {@code Writer.close()}
     * exactly once, even if {@code close()} is called multiple times.
     */
    @Test
    void closeInvokesUnderlyingCloseOnlyOnce() throws IOException {
        // First close – should invoke the underlying writer's close()
        fastWriter.close();
        verify(mockWriter, times(1)).close();
        // Second close – FastWriter's internal 'out' field is now null,
        // so no additional call to the underlying writer should happen.
        fastWriter.close();
        // still only one invocation
        verify(mockWriter, times(1)).close();
    }

    /**
     * Ensure that an {@link IOException} thrown by the underlying writer's {@code close()}
     * propagates out of {@code FastWriter.close()}.
     */
    @Test
    void closePropagatesIOExceptionFromUnderlyingWriter() throws IOException {
        // Arrange: make the mock writer throw when close() is called
        doThrow(new IOException("boom")).when(mockWriter).close();
        FastWriter writerWithFailingClose = new FastWriter(mockWriter, 16);
        IOException thrown = assertThrows(IOException.class, writerWithFailingClose::close);
        assertEquals("boom", thrown.getMessage());
        // Verify that close() was indeed attempted on the underlying writer
        verify(mockWriter, times(1)).close();
    }

    /**
     * out is null – early return.
     * FastWriter is constructed with a null underlying writer.  The method
     * should return immediately without calling {@code flushBuffer()} or
     * {@code out.close()}, and the internal fields stay null.
     */
    @Test
    void outIsNullEarlyReturn() throws Exception {
        FastWriter writer = new FastWriter(null, 16);
        // No need to set cb – constructor will leave it null.
        // should be a no‑op, no exception
        writer.close();
        // Verify that no interaction with the mockWriter happened (it is null anyway)
        // and that internal fields remain null.
        assertNull(getField(writer, "out"));
        assertNull(getField(writer, "cb"));
    }

    /**
     * out is non‑null – normal path (flush succeeds).
     * The mock writer does nothing; we set a non‑null buffer and verify that
     * both {@code flushBuffer()} and {@code out.close()} are invoked and that
     * the internal fields are cleared.
     */
    @Test
    void normalPathFlushSucceeds() throws Exception {
        // give FastWriter a non‑null buffer
        setField(fastWriter, "cb", new char[16]);
        fastWriter.close();
        // flushBuffer() should have called Writer.write – we don't need to verify it
        verify(mockWriter, times(1)).close();
        // internal fields must be cleared
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * out is non‑null – flushBuffer throws IOException.
     * Simulate the failure by making the underlying writer throw when {@code write}
     * is called (flushBuffer writes the buffer to the writer).
     */
    @Test
    void flushBufferThrowsIOException() throws Exception {
        // non‑null buffer to force a write attempt
        setField(fastWriter, "cb", new char[16]);
        // make any write call throw IOException
        doThrow(new IOException("flush failed")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        IOException thrown = assertThrows(IOException.class, fastWriter::close);
        assertEquals("flush failed", thrown.getMessage());
        // out.close() must still be called in the finally block
        verify(mockWriter, times(1)).close();
        // fields cleared despite the exception
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * out is non‑null – out.close throws IOException (flush succeeds).
     */
    @Test
    void outCloseThrowsIOException() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        // flush succeeds – no special behaviour for write
        // make close() throw
        doThrow(new IOException("close failed")).when(mockWriter).close();
        IOException thrown = assertThrows(IOException.class, fastWriter::close);
        assertEquals("close failed", thrown.getMessage());
        // verify that flushBuffer was still attempted (i.e., a write call)
        // buffer empty → no write
        verify(mockWriter, never()).write(any(char[].class), anyInt(), anyInt());
        // out.close() was attempted and threw
        verify(mockWriter, times(1)).close();
        // fields cleared
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * out non‑null – flushBuffer and out.close both throw IOException.
     * According to Java semantics, the exception from the finally block (out.close)
     * replaces the one from the try block, so the caller receives the out.close
     * IOException.
     */
    @Test
    void flushAndCloseBothThrowIOException() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        // flushBuffer (via write) throws IOException
        doThrow(new IOException("flush failed")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        // out.close also throws IOException
        doThrow(new IOException("close failed")).when(mockWriter).close();
        IOException thrown = assertThrows(IOException.class, fastWriter::close);
        // from finally block
        assertEquals("close failed", thrown.getMessage());
        // both interactions happened
        verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mockWriter, times(1)).close();
        // fields cleared
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * out non‑null – cb already null (flush succeeds).
     */
    @Test
    void cbAlreadyNullFlushSucceeds() throws Exception {
        // explicitly set cb to null (constructor already does this, but be explicit)
        setField(fastWriter, "cb", null);
        // out is non‑null by construction
        fastWriter.close();
        verify(mockWriter, times(1)).close();
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * multiple close calls – second call early return.
     */
    @Test
    void multipleCloseCallsSecondEarlyReturn() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        // first close – normal execution
        fastWriter.close();
        // after first close, internal fields are null
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
        // reset mock interactions
        clearInvocations(mockWriter);
        // second close – should hit early return
        fastWriter.close();
        // no further interactions with the mock writer
        verifyNoInteractions(mockWriter);
    }

    /**
     * flushBuffer throws RuntimeException – out.close succeeds.
     */
    @Test
    void flushBufferThrowsRuntimeException() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        // make write throw a RuntimeException
        doThrow(new RuntimeException("runtime flush")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        RuntimeException thrown = assertThrows(RuntimeException.class, fastWriter::close);
        assertEquals("runtime flush", thrown.getMessage());
        // out.close should still be called
        verify(mockWriter, times(1)).close();
        // fields cleared
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * out.close throws RuntimeException – flushBuffer succeeds.
     */
    @Test
    void outCloseThrowsRuntimeException() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        // out.close throws RuntimeException
        doThrow(new RuntimeException("runtime close")).when(mockWriter).close();
        RuntimeException thrown = assertThrows(RuntimeException.class, fastWriter::close);
        assertEquals("runtime close", thrown.getMessage());
        // flushBuffer (write) should have been attempted – buffer empty → no write
        verify(mockWriter, never()).write(any(char[].class), anyInt(), anyInt());
        // fields cleared
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * flushBuffer throws IOException, out.close throws RuntimeException.
     * The RuntimeException from the finally block overrides the IOException.
     */
    @Test
    void flushThrowsIOExceptionOutCloseThrowsRuntimeException() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        // flush (write) throws IOException
        doThrow(new IOException("flush io")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        // out.close throws RuntimeException
        doThrow(new RuntimeException("close runtime")).when(mockWriter).close();
        RuntimeException thrown = assertThrows(RuntimeException.class, fastWriter::close);
        assertEquals("close runtime", thrown.getMessage());
        // both interactions occurred
        verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mockWriter, times(1)).close();
        // fields cleared
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * flushBuffer throws RuntimeException, out.close throws IOException.
     * The IOException from the finally block overrides the RuntimeException.
     */
    @Test
    void flushThrowsRuntimeExceptionOutCloseThrowsIOException() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        // flush (write) throws RuntimeException
        doThrow(new RuntimeException("flush runtime")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        // out.close throws IOException
        doThrow(new IOException("close io")).when(mockWriter).close();
        IOException thrown = assertThrows(IOException.class, fastWriter::close);
        assertEquals("close io", thrown.getMessage());
        // both interactions occurred
        verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mockWriter, times(1)).close();
        // fields cleared
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }
}
