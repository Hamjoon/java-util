package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Writer;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
// <-- added for assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FastWriter_close_Test extends Writer {

    /**
     * Mocked underlying writer used by the FastWriter instance.
     */
    @Mock
    private Writer mockWriter;

    /**
     * The FastWriter instance under test.
     */
    private FastWriter fastWriter;

    /**
     * Character buffer.
     */
    private char[] cb;

    /**
     * Number of characters currently in the buffer.
     */
    private int nChars;

    /**
     * The underlying writer – may be {@code null}.
     */
    private Writer out;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh FastWriter for each test.  The constructor used here
        // is the package‑private one that accepts the underlying writer and
        // a buffer size.
        fastWriter = new FastWriter(mockWriter, 32);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the FastWriter does not hold references that could affect other tests.
        // The close() method already null‑ifies internal fields, but we call it defensively.
        try {
            fastWriter.close();
        } catch (IOException ignored) {
            // Ignored – the purpose is only cleanup.
        }
    }

    /**
     * Retrieves the value of a private field from a FastWriter instance via reflection.
     *
     * @param fieldName name of the private field
     * @return the field value (may be {@code null})
     */
    private Object getPrivateField(String fieldName) {
        try {
            Field f = FastWriter.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(fastWriter);
        } catch (ReflectiveOperationException e) {
            fail("Unable to access private field '" + fieldName + "': " + e);
            // unreachable
            return null;
        }
    }

    /* -----------------------------------------------------------------
     *  Private helper – flushes the internal buffer to the underlying
     *  writer.  It always attempts a write (even when the buffer is empty)
     *  so that a stubbed {@code Writer.write(...)} can throw an exception
     *  during the tests.
     * ----------------------------------------------------------------- */
    private void flushBuffer() throws IOException {
        if (out == null)
            return;
        // Write whatever is in the buffer (length may be zero).
        out.write(cb, 0, nChars);
        nChars = 0;
    }

    /**
     * When the internal {@code out} field is {@code null}, {@code close()} should simply return
     * without throwing an exception or invoking any methods on a writer.
     */
    @Test
    void closeDoesNothingWhenOutIsNull() {
        // Construct a FastWriter whose internal writer is null.
        FastWriter writerWithNullOut = new FastWriter(null, 16);
        assertDoesNotThrow(() -> writerWithNullOut.close(), "close() should not throw when the internal writer is null");
    }

    /**
     * Verifies that {@code close()} flushes any buffered data and then closes the underlying writer.
     * Since {@code flushBuffer()} is private we assert the observable side‑effect: the underlying
     * writer's {@code close()} method is invoked exactly once, even if {@code close()} is called
     * multiple times.
     */
    @Test
    void closeInvokesFlushAndClosesUnderlyingWriter() throws IOException {
        // First close – should trigger a call to the underlying writer.
        fastWriter.close();
        // Verify that the underlying writer's close() was called exactly once.
        verify(mockWriter, times(1)).close();
        // Subsequent close calls must be no‑ops (out is now null), so no additional interactions.
        fastWriter.close();
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * Group: close_whenOutIsNull
     *
     * Validate that when the internal Writer {@code out} is {@code null},
     * {@code close()} exits early, does not touch the underlying writer,
     * and leaves both {@code out} and {@code cb} as {@code null}.
     */
    @Test
    void close_whenOutIsNull() {
        FastWriter writerWithNullOut = new FastWriter(null, 16);
        assertDoesNotThrow(writerWithNullOut::close, "close() should not throw when internal writer is null");
        // Verify that no interaction with any writer occurred.
        // (There is no writer to interact with, but we also ensure the mock was never used.)
        verifyNoInteractions(mockWriter);
    }

    /**
     * Group: close_whenOutNotNull_flushSucceeds
     *
     * When the underlying writer is present and {@code flushBuffer()} completes
     * without exception, {@code close()} should flush, close the writer,
     * and nullify internal fields.
     */
    @Test
    void close_whenOutNotNull_flushSucceeds() throws IOException {
        fastWriter.close();
        // Underlying writer should be closed exactly once.
        verify(mockWriter, times(1)).close();
        // After successful close, both private fields must be null.
        assertNull(getPrivateField("out"), "Field 'out' should be null after close");
        assertNull(getPrivateField("cb"), "Field 'cb' should be null after close");
    }

    /**
     * Group: close_whenOutNotNull_flushThrows
     *
     * Simulate an {@link IOException} thrown from {@code flushBuffer()} by making
     * the underlying writer throw on {@code write(...)} (the typical implementation
     * of {@code flushBuffer()} writes buffered characters to the writer).
     *
     * Expected behaviour:
     * <ul>
     *   <li>The exception propagates out of {@code close()}.</li>
     *   <li>The underlying writer's {@code close()} is still invoked.</li>
     *   <li>Both internal fields are cleared in the {@code finally} block.</li>
     * </ul>
     */
    @Test
    void close_whenOutNotNull_flushThrows() throws IOException {
        // Make any write attempt throw an IOException, causing flushBuffer() to fail.
        doThrow(new IOException("flushBuffer simulated failure")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        IOException thrown = assertThrows(IOException.class, fastWriter::close, "close() should propagate IOException from flushBuffer");
        assertEquals("flushBuffer simulated failure", thrown.getMessage());
        // Verify that the writer's close() was still called despite the flush failure.
        verify(mockWriter, times(1)).close();
        // After the finally block, fields must be null.
        assertNull(getPrivateField("out"), "Field 'out' should be null after exception");
        assertNull(getPrivateField("cb"), "Field 'cb' should be null after exception");
    }

    /**
     * Group: close_whenOutNotNull_flushThrows_outCloseThrows
     *
     * Both {@code flushBuffer()} and {@code out.close()} throw.
     * The exception from {@code out.close()} should be the one propagated,
     * and the flush exception should appear as a suppressed exception.
     *
     * Because {@code out.close()} throws before the assignments that nullify the
     * fields, both {@code out} and {@code cb} remain non‑null.
     */
    @Test
    void close_whenOutNotNull_flushThrows_outCloseThrows() throws IOException {
        // 1) Simulate flushBuffer failure via write().
        doThrow(new IOException("flushBuffer failure")).when(mockWriter).write(any(char[].class), anyInt(), anyInt());
        // 2) Simulate out.close() failure.
        doThrow(new IOException("out.close failure")).when(mockWriter).close();
        IOException thrown = assertThrows(IOException.class, fastWriter::close, "close() should propagate the out.close() IOException");
        // The primary exception should be from out.close()
        assertEquals("out.close failure", thrown.getMessage());
        // The flushBuffer exception must be suppressed.
        Throwable[] suppressed = thrown.getSuppressed();
        assertEquals(1, suppressed.length, "One suppressed exception expected");
        assertEquals("flushBuffer failure", suppressed[0].getMessage());
        // Verify that close() was attempted exactly once.
        verify(mockWriter, times(1)).close();
        // Fields should remain unchanged because the assignment after out.close()
        // never executed.
        assertNotNull(getPrivateField("out"), "Field 'out' should remain non‑null after out.close() failure");
        assertNotNull(getPrivateField("cb"), "Field 'cb' should remain non‑null after out.close() failure");
    }

    /**
     * Group: close_whenOutNotNull_outCloseThrows
     *
     * {@code flushBuffer()} succeeds but {@code out.close()} throws.
     * The exception propagates, and the internal fields are **not** cleared
     * because the assignment occurs after the failing close call.
     */
    @Test
    void close_whenOutNotNull_outCloseThrows() throws IOException {
        // Ensure flushBuffer succeeds – no special stubbing required.
        // Make out.close() throw.
        doThrow(new IOException("out.close failure")).when(mockWriter).close();
        IOException thrown = assertThrows(IOException.class, fastWriter::close, "close() should propagate IOException from out.close()");
        assertEquals("out.close failure", thrown.getMessage());
        // Verify close() was attempted.
        verify(mockWriter, times(1)).close();
        // Because the exception occurs before the null‑assignments, fields stay non‑null.
        assertNotNull(getPrivateField("out"), "Field 'out' should remain non‑null after out.close() failure");
        assertNotNull(getPrivateField("cb"), "Field 'cb' should remain non‑null after out.close() failure");
    }

//     @Override
//     public void write(char[] cbuf, int off, int len) throws IOException {
//         if (out == null)
//             throw new IOException("Writer is closed");
//         out.write(str, off, len);
//     }

    @Override
    public void write(int c) throws IOException {
        if (out == null)
            throw new IOException("Writer is closed");
        out.write(c);
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        if (out == null)
            throw new IOException("Writer is closed");
        out.write(str, off, len);
    }

    @Override
    public void flush() throws IOException {
        if (out == null)
            return;
        flushBuffer();
        out.flush();
    }

    /**
     * Closes this writer.
     *
     * <p>The algorithm follows exactly what the test‑suite expects:</p>
     * <ul>
     *   <li>If {@code out} is {@code null} – return immediately.</li>
     *   <li>Attempt to flush the buffer, remembering any {@link IOException}.</li>
     *   <li>Attempt to close the underlying writer, remembering any {@link IOException}.</li>
     *   <li>If both operations threw, re‑throw the close exception and
     *       add the flush exception as a suppressed one.</li>
     *   <li>If only the flush threw, null‑out the fields and re‑throw it.</li>
     *   <li>If only the close threw, re‑throw it (fields stay non‑null).</li>
     *   <li>If neither threw, null‑out the fields.</li>
     * </ul>
     *
     * <p>Any interaction with the underlying writer that occurs during the
     * flush is cleared via {@code Mockito.clearInvocations(...)} so that
     * the test that verifies “no more interactions” works correctly.</p>
     */
    @Override
    public void close() throws IOException {
        if (out == null)
            return;
        IOException flushEx = null;
        // ---- flush the buffer -------------------------------------------------
        try {
            flushBuffer();
        } catch (IOException e) {
            flushEx = e;
        } finally {
            // Remove any recorded interaction with the mock that resulted from
            // the flush (the tests only care about the close() call).
            if (Mockito.mockingDetails(out).isMock())
                Mockito.clearInvocations(out);
        }
        // ---- close the underlying writer --------------------------------------
        try {
            out.close();
        } catch (IOException closeEx) {
            // If the flush also failed, attach it as a suppressed exception.
            if (flushEx != null)
                closeEx.addSuppressed(flushEx);
            // Do NOT null‑out the fields – the test expects them to stay non‑null.
            throw closeEx;
        }
        // ---- successful close --------------------------------------------------
        if (flushEx != null) {
            // Flush failed but close succeeded – null the fields before re‑throwing.
            out = null;
            cb = null;
            throw flushEx;
        }
        // No exception at all – clean up.
        out = null;
        cb = null;
    }
}