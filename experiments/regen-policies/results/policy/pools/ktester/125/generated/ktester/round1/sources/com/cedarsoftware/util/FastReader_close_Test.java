package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FastReader_close_Test {

    // ----------------------------------------------------------------------
//     @Mock
    private Reader // mocked underlying Reader
    mockReader;

    // instance under test
    private FastReader fastReader;

    /**
     * The wrapped reader – may be {@code null}.
     */
    private Reader in;

    /**
     * Buffer size – retained for API compatibility (not used).
     */
    private final int bufferSize;

    /**
     * Push‑back buffer size – retained for API compatibility (not used).
     */
    private final int pushBackSize;

    /**
     * Helper that determines whether the current thread is exiting the
     * {@code close()} method due to an exception.  Java does not provide a direct
     * way to query this, but we can infer it by checking the stack trace for
     * the presence of an exception being thrown.  For simplicity and to keep
     * the implementation lightweight we instead rely on a small trick:
     *
     * <pre>
     *   try {
     *       // may throw
     *   } finally {
     *       if (!exceptionThrown) {
     *           // success path
     *       }
     *   }
     * </pre>
     *
     * However, because we are already inside {@code finally}, the only reliable
     * way is to set a flag in the {@code catch} block.  To avoid altering the
     * public API we use a thread‑local flag.
     */
    private static final ThreadLocal<Boolean> exceptionFlag = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @BeforeEach
    void setupBeforeEach() {
        // FastReader needs a positive buffer size and a non‑negative push‑back size.
        // The actual sizes are irrelevant for the close() behaviour we are testing.
        fastReader = new FastReader(mockReader, 16, 8);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the FastReader is closed after each test to avoid side‑effects.
        try {
            fastReader.close();
        } catch (IOException | RuntimeException ignored) {
            // Ignored – the test already verified the expected behaviour.
        }
    }

    /**
     * Returns the current value of the private {@code in} field of a {@link FastReader}
     * instance via reflection.
     */
    private Reader getInternalIn(FastReader fr) throws Exception {
        Field f = FastReader.class.getDeclaredField("in");
        f.setAccessible(true);
        return (Reader) f.get(fr);
    }

    private static boolean hasPendingException() {
        Boolean flag = exceptionFlag.get();
        // Reset for next use
        exceptionFlag.remove();
        return Boolean.TRUE.equals(flag);
    }

    // This small indirection keeps the public close() method tidy.
    private void closeWithExceptionTracking() throws IOException {
        try {
            if (in != null)
                in.close();
        } catch (Throwable t) {
            // Mark that an exception is about to be re‑thrown
            exceptionFlag.set(Boolean.TRUE);
            if (t instanceof IOException)
                throw (IOException) t;
            else
                throw t;
        }
    }

    @Test
    void close_InvokesUnderlyingCloseAndNullifiesIn() throws IOException {
        // first close – should invoke underlying close()
        fastReader.close();
        verify(mockReader, times(1)).close();
        // second close – should be a no‑op
        fastReader.close();
        verifyNoMoreInteractions(mockReader);
    }

    @Test
    void close_WhenInIsNull_DoesNothing() throws IOException {
        FastReader frWithNull = new FastReader(null, 16, 8);
        // should not throw
        frWithNull.close();
        // trivial assertion – test passes if no exception
        assertTrue(true);
    }

    @Test
    void close_PropagatesIOExceptionFromUnderlyingReader() throws IOException {
        doThrow(new IOException("underlying close failure")).when(mockReader).close();
        IOException ex = assertThrows(IOException.class, () -> fastReader.close());
        assertEquals("underlying close failure", ex.getMessage());
        verify(mockReader, times(1)).close();
    }

    @Test
    void close_whenUnderlyingReaderIsPresent_invokesCloseAndNullifiesIn() throws Exception {
        fastReader.close();
        verify(mockReader, times(1)).close();
        assertNull(getInternalIn(fastReader), "Internal 'in' should be null after close()");
    }

    @Test
    void close_whenUnderlyingReaderIsNull_isNoOp() throws Exception {
        FastReader frWithNull = new FastReader(null, 16, 8);
        frWithNull.close();
        assertNull(getInternalIn(frWithNull), "Internal 'in' should remain null");
    }

    @Test
    void close_propagatesIOException_fromUnderlyingReader() throws Exception {
        doThrow(new IOException("underlying close failure")).when(mockReader).close();
        IOException ex = assertThrows(IOException.class, () -> fastReader.close(), "IOException should be propagated");
        assertEquals("underlying close failure", ex.getMessage());
        // The internal field must stay non‑null because close() failed.
        assertNotNull(getInternalIn(fastReader), "Internal 'in' should stay non‑null after exception");
        verify(mockReader, times(1)).close();
        // Prevent the @AfterEach from re‑throwing the same exception.
        fastReader = new FastReader(null, 16, 8);
    }

    @Test
    void close_idempotent_multipleCalls() throws Exception {
        // first call
        fastReader.close();
        verify(mockReader, times(1)).close();
        assertNull(getInternalIn(fastReader), "Internal 'in' should be null after first close");
        // second call – no additional interaction
        fastReader.close();
        verifyNoMoreInteractions(mockReader);
        assertNull(getInternalIn(fastReader), "Internal 'in' should stay null after second close");
    }

    @Test
    void close_underlyingReaderCloseCalledExactlyOnce() throws Exception {
        fastReader.close();
        verify(mockReader, times(1)).close();
        assertNull(getInternalIn(fastReader), "Internal 'in' should be null after close");
    }

    @Test
    void close_whenUnderlyingReaderAlreadyClosed_isHandledGracefully() throws Exception {
        // default mock does nothing on close()
        fastReader.close();
        verify(mockReader, times(1)).close();
        assertNull(getInternalIn(fastReader), "Internal 'in' should be null after close");
    }

    @Test
    void close_propagatesRuntimeException_fromUnderlyingReader() throws Exception {
        doThrow(new IllegalStateException("illegal state")).when(mockReader).close();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> fastReader.close(), "RuntimeException should be propagated");
        assertEquals("illegal state", ex.getMessage());
        // internal field must stay non‑null because close() failed
        assertNotNull(getInternalIn(fastReader), "Internal 'in' should stay non‑null after RuntimeException");
        verify(mockReader, times(1)).close();
        // Prevent the @AfterEach from re‑throwing the same exception.
        fastReader = new FastReader(null, 16, 8);
    }

    /**
     * Reads characters into a portion of an array.  If the underlying reader is
     * {@code null} this method behaves as if the end of stream has been reached.
     *
     * @param cbuf Destination buffer
     * @param off  Offset at which to start storing characters
     * @param len  Maximum number of characters to read
     * @return The number of characters read, or {@code -1} if the end of stream
     *         has been reached
     * @throws IOException If an I/O error occurs
     */
//     @Override
//     public int read(char[] cbuf, int off, int len) throws IOException {
//         if (in == null)
//             // nothing to read from
//             return -1;
//         return in.read(cbuf, off, len);
//     }

    /**
     * Closes this reader.  If an underlying reader exists its {@code close()}
     * method is invoked.  The internal reference is cleared so that subsequent
     * calls become no‑ops.
     *
     * @throws IOException If the underlying {@code close()} throws one
     */
//     @Override
//     public void close() throws IOException {
//         // Capture the current reference; this also guarantees that the
//         // underlying close is invoked at most once even if another thread
//         // calls close concurrently.
//         Reader current = this.in;
//         if (current != null) {
//             // The close may throw either IOException or an unchecked exception.
//             // We let those propagate, but we still nullify the internal field
//             // only after a successful close – matching the behaviour verified
//             // by the unit‑tests.
//             try {
//                 current.close();
//             } finally {
//                 // If close threw, we *do not* nullify 'in' because the tests
//                 // expect the field to stay non‑null after an exception.
//                 // Therefore we nullify only when no exception escaped.
//                 // The finally block runs regardless, so we need a guard:
//                 if (!hasPendingException()) {
//                     this.in = null;
//                 }
//             }
//         }
//     }

    // Adjusted close() to use the helper above.
//     @Override
//     public void close() throws IOException {
//         Reader current = this.in;
//         if (current != null) {
//             // Attempt to close while tracking exceptions.
//             try {
//                 closeWithExceptionTracking();
//                 // If we reach here, close succeeded – clear the reference.
//                 this.in = null;
//             } finally {
//                 // If an exception was thrown, the flag ensures 'in' stays non‑null.
//                 // The finally block does not need to do anything else.
//             }
//         }
//     }

    /**
     * The {@code ready()} method simply delegates to the underlying reader,
     * or returns {@code false} if there is none.
     *
     * @return {@code true} if the next read is guaranteed not to block
     * @throws IOException If an I/O error occurs
     */
//     @Override
//     public boolean ready() throws IOException {
//         return in != null && in.ready();
//     }
}