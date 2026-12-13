package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.Writer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastWriter_close_Test {

    /**
     * Mocked underlying writer used by the FastWriter instance.
     */
    @Mock
    private Writer mockWriter;

    /**
     * The FastWriter instance under test.
     */
    private FastWriter fastWriter;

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
}