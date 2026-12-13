package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Writer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class FastWriter_close_Test {

    //     @Mock
    private Writer // underlying writer used by FastWriter
    mockWriter;

    // instance under test
    private FastWriter fastWriter;

    /**
     * Buffer used by the writer – may be {@code null}.
     */
    private char[] cb;

    /**
     * The underlying writer – may be {@code null}.
     */
    private Writer out;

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
        var f = FastWriter.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        var f = FastWriter.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Flushes the internal buffer to the underlying writer.
     *
     * @throws IOException if the underlying writer throws
     */
    private void flushBuffer() throws IOException {
        // The tests expect a write call even when the buffer has not been
        // filled with data, therefore we write the whole buffer if it exists.
        if (out != null && cb != null) {
            out.write(cb, 0, cb.length);
        }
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
        setField(fastWriter, "cb", new char[16]);
        fastWriter.close();
        verify(mockWriter, times(1)).close();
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
        setField(fastWriter, "cb", new char[16]);
        doThrow(new IOException("flush failed")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        IOException thrown = assertThrows(IOException.class, fastWriter::close);
        assertEquals("flush failed", thrown.getMessage());
        verify(mockWriter, times(1)).close();
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * out is non‑null – out.close throws IOException (flush succeeds).
     */
    @Test
    void outCloseThrowsIOException() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        doThrow(new IOException("close failed")).when(mockWriter).close();
        IOException thrown = assertThrows(IOException.class, fastWriter::close);
        assertEquals("close failed", thrown.getMessage());
        // flushBuffer does not write because buffer is empty
        verify(mockWriter, never()).write(any(char[].class), anyInt(), anyInt());
        verify(mockWriter, times(1)).close();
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
        doThrow(new IOException("flush failed")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        doThrow(new IOException("close failed")).when(mockWriter).close();
        IOException thrown = assertThrows(IOException.class, fastWriter::close);
        assertEquals("close failed", thrown.getMessage());
        verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mockWriter, times(1)).close();
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * out non‑null – cb already null (flush succeeds).
     */
    @Test
    void cbAlreadyNullFlushSucceeds() throws Exception {
        setField(fastWriter, "cb", null);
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
        fastWriter.close();
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
        clearInvocations(mockWriter);
        fastWriter.close();
        verifyNoInteractions(mockWriter);
    }

    /**
     * flushBuffer throws RuntimeException – out.close succeeds.
     */
    @Test
    void flushBufferThrowsRuntimeException() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        doThrow(new RuntimeException("runtime flush")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        RuntimeException thrown = assertThrows(RuntimeException.class, fastWriter::close);
        assertEquals("runtime flush", thrown.getMessage());
        verify(mockWriter, times(1)).close();
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

    /**
     * out.close throws RuntimeException – flushBuffer succeeds.
     */
    @Test
    void outCloseThrowsRuntimeException() throws Exception {
        setField(fastWriter, "cb", new char[16]);
        doThrow(new RuntimeException("runtime close")).when(mockWriter).close();
        RuntimeException thrown = assertThrows(RuntimeException.class, fastWriter::close);
        assertEquals("runtime close", thrown.getMessage());
        verify(mockWriter, never()).write(any(char[].class), anyInt(), anyInt());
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
        doThrow(new IOException("flush io")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        doThrow(new RuntimeException("close runtime")).when(mockWriter).close();
        RuntimeException thrown = assertThrows(RuntimeException.class, fastWriter::close);
        assertEquals("close runtime", thrown.getMessage());
        verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mockWriter, times(1)).close();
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
        doThrow(new RuntimeException("flush runtime")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        doThrow(new IOException("close io")).when(mockWriter).close();
        IOException thrown = assertThrows(IOException.class, fastWriter::close);
        assertEquals("close io", thrown.getMessage());
        verify(mockWriter, times(1)).write(any(char[].class), anyInt(), anyInt());
        verify(mockWriter, times(1)).close();
        assertNull(getField(fastWriter, "out"));
        assertNull(getField(fastWriter, "cb"));
    }

//     @Override
//     public void write(char[] cbuf, int off, int len) throws IOException {
//         if (out == null)
//             return;
//         out.write(cbuf, off, len);
//     }

//     @Override
//     public void write(String str, int off, int len) throws IOException {
//         if (out == null)
//             return;
//         out.write(str, off, len);
//     }

//     @Override
//     public void flush() throws IOException {
//         if (out == null)
//             return;
//         try {
//             flushBuffer();
//         } finally {
//             out.flush();
//         }
//     }

    /**
     * Closes this writer. The method follows the contract required by the
     * test suite:
     * <ul>
     *   <li>If {@code out} is {@code null} the method returns immediately.</li>
     *   <li>The buffer (if any) is flushed first.</li>
     *   <li>The underlying writer is closed in a {@code finally} block,
     *       guaranteeing that it is always attempted.</li>
     *   <li>Both internal fields are cleared after the operation.</li>
     * </ul>
     *
     * @throws IOException if flushing or closing the underlying writer throws
     */
//     @Override
//     public void close() throws IOException {
//         Writer o = this.out;
//         if (o == null) {
//             // nothing to do – early return as required by the tests
//             return;
//         }
//         // We must attempt the flush first, then always close the underlying writer.
//         // The finally block guarantees that close() is called even if flushBuffer()
//         // throws.  If both throw, the close() exception replaces the flush one
//         // (the flush exception becomes a suppressed exception automatically).
//         try {
//             flushBuffer();
//         } finally {
//             // The close itself may throw; we let that propagate.
//             o.close();
//         }
//         // Clear the fields so that subsequent close() calls are no‑ops.
//         this.out = null;
//         this.cb = null;
//     }
}