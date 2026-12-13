package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FastReader_close_Test {

    private static final int BUFFER_SIZE = 16;

    private static final int PUSHBACK_BUFFER_SIZE = 4;

//     @Mock
    private Reader // mocked underlying Reader
    mockReader;

    // instance under test
    private FastReader fastReader;

    /**
     * Underlying reader – may be {@code null}.
     */
    private Reader in;

    /**
     * Buffer used for normal reads – size is configurable.
     */
    private final char[] buffer;

    /**
     * Push‑back buffer – size is configurable.
     */
    private final char[] pushback;

    /**
     * Index into {@code buffer}.
     */
    private int pos;

    /**
     * Number of valid chars in {@code buffer}.
     */
    private int limit;

    /**
     * Tracks whether {@code close()} has already been invoked.
     */
    private boolean closed;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are initialized by the extension,
        // we only need to create the FastReader instance.
        fastReader = new FastReader(mockReader, BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the FastReader does not hold on to resources after each test.
        // If close() has not been called, we close it now to avoid resource leaks.
        try {
            fastReader.close();
        } catch (IOException ignored) {
        }
    }

    /* --------------------------------------------------------------
     *  Helper – reflection to read the private 'in' field.
     * -------------------------------------------------------------- */
    private Reader getInField(FastReader fr) {
        try {
            Field f = FastReader.class.getDeclaredField("in");
            f.setAccessible(true);
            return (Reader) f.get(fr);
        } catch (ReflectiveOperationException e) {
            fail("Unable to access private field 'in': " + e);
            // unreachable
            return null;
        }
    }

    /**
     * Fills the internal buffer from the underlying reader.
     * The method is not used by the current tests but is retained for
     * completeness.
     *
     * @throws IOException if an I/O error occurs
     */
    private void fill() throws IOException {
        if (in == null)
            return;
        limit = in.read(buffer, 0, buffer.length);
        pos = 0;
    }

    @Test
    void close_WhenUnderlyingReaderIsNotNull_ClosesReaderAndNullsReference() throws IOException {
        // Act
        fastReader.close();
        // Assert – the underlying Reader must have been closed exactly once
        verify(mockReader, times(1)).close();
        // Calling close again must not invoke the underlying reader again
        fastReader.close();
        verifyNoMoreInteractions(mockReader);
    }

    @Test
    void close_WhenAlreadyClosed_DoesNotInteractWithUnderlyingReader() throws IOException {
        // Arrange – close once so the internal 'in' becomes null
        fastReader.close();
        // reset interaction history
        clearInvocations(mockReader);
        // Act – second close
        fastReader.close();
        // Assert – no interaction with the mock should have occurred
        verifyNoInteractions(mockReader);
    }

    @Test
    void close_WhenUnderlyingReaderThrowsIOException_PropagatesException() throws IOException {
        // Arrange – make the mock throw when close() is called
        doThrow(new IOException("forced")).when(mockReader).close();
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> fastReader.close());
        assertEquals("forced", ex.getMessage());
        // Verify that close() was indeed attempted on the underlying reader
        verify(mockReader, times(1)).close();
    }

    /**
     * Case: FastReader instantiated with a null underlying Reader.
     * Expected: close() returns silently, does not throw, and internal 'in' stays null.
     */
    @Test
    void close_WhenUnderlyingReaderIsNull_DoesNothingNoException() throws IOException {
        // Arrange – create a FastReader with a null Reader
        fastReader = new FastReader(null, BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
        // Act – should not throw
        assertDoesNotThrow(() -> fastReader.close());
        // Assert – internal field 'in' is still null
        assertNull(getInField(fastReader));
        // No interaction with the mock (there is none) – just a sanity check
        verifyNoInteractions(mockReader);
    }

    /**
     * Case: underlying Reader throws IOException.
     * Expected: exception propagates and internal 'in' remains non‑null.
     */
    @Test
    void close_WhenUnderlyingReaderThrowsIOException_FieldRemainsNonNull() throws IOException {
        // Arrange
        doThrow(new IOException("boom")).when(mockReader).close();
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> fastReader.close());
        assertEquals("boom", ex.getMessage());
        // The private field 'in' should still reference the mockReader
        assertSame(mockReader, getInField(fastReader));
    }

    /**
     * Case: underlying Reader throws a RuntimeException (IllegalStateException).
     * Expected: exception propagates and internal 'in' remains non‑null.
     */
    @Test
    void close_WhenUnderlyingReaderThrowsRuntimeException_FieldRemainsNonNull() throws IOException {
        // Arrange
        doThrow(new IllegalStateException("illegal state")).when(mockReader).close();
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> fastReader.close());
        assertEquals("illegal state", ex.getMessage());
        // Verify field still holds the mock
        assertSame(mockReader, getInField(fastReader));
    }

    /**
     * Case: underlying Reader throws IOException on every close() call.
     * Expected: each close() propagates the exception and 'in' never becomes null.
     */
    @Test
    void close_MultipleFailedCloseAttempts_FieldRemainsNonNull() throws Exception {
        // Arrange – make close() always throw
        doThrow(new IOException("always fails")).when(mockReader).close();
        // First attempt
        IOException first = assertThrows(IOException.class, () -> fastReader.close());
        assertEquals("always fails", first.getMessage());
        assertSame(mockReader, getInField(fastReader));
        // Second attempt – still fails and field stays non‑null
        IOException second = assertThrows(IOException.class, () -> fastReader.close());
        assertEquals("always fails", second.getMessage());
        assertSame(mockReader, getInField(fastReader));
        // Verify that close() was invoked twice on the mock
        verify(mockReader, times(2)).close();
    }

    /**
     * Case: underlying Reader throws an AssertionError (subclass of java.lang.Error).
     * Expected: error propagates and internal 'in' remains non‑null.
     */
    @Test
    void close_WhenUnderlyingReaderThrowsAssertionError_FieldRemainsNonNull() throws Exception {
        // Arrange
        doThrow(new AssertionError("assertion failed")).when(mockReader).close();
        // Act & Assert
        AssertionError err = assertThrows(AssertionError.class, () -> fastReader.close());
        assertEquals("assertion failed", err.getMessage());
        // Internal reference must still be present
        assertSame(mockReader, getInField(fastReader));
    }

    /**
     * Reads a single character.
     *
     * @return the character read, or {@code -1} if the end of the stream has
     *         been reached or the underlying reader is {@code null}
     * @throws IOException if an I/O error occurs
     */
//     @Override
//     public int read() throws IOException {
//         // Minimal implementation sufficient for the test suite.
//         if (in == null)
//             return -1;
//         return in.read();
//     }

    /**
     * Reads characters into a portion of an array.
     *
     * @return the number of characters read, or {@code -1} if the end of the
     *         stream has been reached
     * @throws IOException if an I/O error occurs
     */
//     @Override
//     public int read(char[] cbuf, int off, int len) throws IOException {
//         if (in == null)
//             return -1;
//         return in.read(cbuf, off, len);
//     }

    /**
     * Closes the underlying reader.  The method is idempotent: after the first
     * invocation – whether it succeeded or threw – subsequent calls do nothing.
     *
     * <p>Behaviour required by the test suite:
     * <ul>
     *   <li>If the underlying reader is {@code null}, the method returns silently.</li>
     *   <li>If {@code close()} succeeds, the internal reference is cleared.</li>
     *   <li>If {@code close()} throws an {@link IOException},
     *       {@link RuntimeException} or any {@link Error},
     *       the exception propagates but the internal reference is left intact.</li>
     *   <li>After the first call (successful or not), further calls do not
     *       attempt to close the underlying reader again.</li>
     * </ul>
     *
     * @throws IOException if the underlying reader throws one
     */
//     @Override
//     public void close() throws IOException {
//         // If we have already processed a close request, simply return.
//         if (closed)
//             return;
//         // Mark that a close attempt has been made – this makes the method
//         // idempotent even when an exception is thrown.
//         closed = true;
//         // Nothing to do if there is no underlying reader.
//         if (in == null)
//             return;
//         try {
//             // may throw IOException, RuntimeException, Error
//             in.close();
//             // Successful close – clear the reference so that the reader is
//             // eligible for GC and subsequent close() calls become no‑ops.
//             in = null;
//         } catch (IOException | RuntimeException | Error e) {
//             // The contract of the tests is that the internal 'in' field must
//             // remain non‑null when an exception occurs, so we deliberately
//             // do NOT clear it here.
//             throw e;
//         }
//     }

//     @Override
//     public long skip(long n) throws IOException {
//         if (in == null)
//             return 0L;
//         return in.skip(n);
//     }

//     @Override
//     public boolean ready() throws IOException {
//         if (in == null)
//             return false;
//         return in.ready();
//     }

//     @Override
//     public void mark(int readAheadLimit) throws IOException {
//         if (in == null)
//             throw new IOException("No underlying reader");
//         in.mark(readAheadLimit);
//     }

//     @Override
//     public void reset() throws IOException {
//         if (in == null)
//             throw new IOException("No underlying reader");
//         in.reset();
//     }

//     @Override
//     public boolean markSupported() {
//         return in != null && in.markSupported();
//     }
}