package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class IOUtilities_close_2_Test {

    /**
     * Closeable that throws a RuntimeException when closed.
     */
    private static class RuntimeExceptionCloseable implements Closeable {

        @Override
        public void close() {
            throw new RuntimeException("runtime");
        }
    }

    /**
     * Closeable that throws an Error when closed.
     */
    private static class ErrorCloseable implements Closeable {

        @Override
        public void close() {
            throw new Error("serious error");
        }
    }

    /**
     * Closeable that counts how many times close() is invoked.
     */
    private static class CountingCloseable implements Closeable {

        private final AtomicInteger count = new AtomicInteger(0);

        @Override
        public void close() {
            count.incrementAndGet();
        }

        int getCloseCount() {
            return count.get();
        }
    }

    /**
     * Closeable that performs a side‑effect before throwing an IOException.
     */
    private static class SideEffectIOExceptionCloseable implements Closeable {

        private final AtomicBoolean sideEffect = new AtomicBoolean(false);

        @Override
        public void close() throws IOException {
            // side effect
            sideEffect.set(true);
            throw new IOException("simulated IO");
        }

        boolean isSideEffectPerformed() {
            return sideEffect.get();
        }
    }

    /**
     * Closeable that throws a FileNotFoundException (subclass of IOException).
     */
    private static class FileNotFoundExceptionCloseable implements Closeable {

        @Override
        public void close() throws FileNotFoundException {
            throw new FileNotFoundException("file not found");
        }
    }

    /**
     * Closeable that throws an IllegalStateException (unchecked subclass of RuntimeException).
     */
    private static class IllegalStateExceptionCloseable implements Closeable {

        @Override
        public void close() {
            throw new IllegalStateException("illegal state");
        }
    }

    /**
     * Verify that passing {@code null} to {@link IOUtilities#close(Closeable)} does not throw
     * any exception.
     */
    @Test
    void close_NullDoesNotThrow() {
        // Cast null to Closeable to avoid ambiguity with the overload that accepts XMLStreamWriter
        assertDoesNotThrow(() -> IOUtilities.close((Closeable) null));
    }

    /**
     * Verify that a normal {@link Closeable} has its {@code close()} method invoked exactly once.
     */
    @Test
    void close_ValidCloseable_InvokesClose(@Mock Closeable mockCloseable) throws IOException {
        // Act
        IOUtilities.close(mockCloseable);
        // Assert
        verify(mockCloseable, times(1)).close();
    }

    /**
     * Verify that an {@link IOException} thrown by the {@code close()} method is silently ignored.
     */
    @Test
    void close_CloseableThrowsIOException_IsSwallowed(@Mock Closeable mockCloseable) throws IOException {
        // Arrange: make the mock throw an IOException when close() is called
        doThrow(new IOException("simulated")).when(mockCloseable).close();
        // Act & Assert: the method should not propagate the exception
        assertDoesNotThrow(() -> IOUtilities.close(mockCloseable));
        // Verify that close() was still called
        verify(mockCloseable, times(1)).close();
    }

    /**
     * Additional sanity check using a real {@link ByteArrayOutputStream} (which implements
     * {@link Closeable}) to ensure that the method works with concrete implementations.
     */
    @Test
    void close_RealCloseable_DoesNotThrow() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // First close – should succeed
        assertDoesNotThrow(() -> IOUtilities.close(baos));
        // Second close – should also succeed (idempotent)
        assertDoesNotThrow(() -> IOUtilities.close(baos));
    }

    /**
     * Verify that unchecked exceptions (e.g., {@link RuntimeException}) are NOT swallowed
     * and propagate out of {@link IOUtilities#close(Closeable)}.
     */
    @Test
    void close_RuntimeExceptionPropagates() {
        Closeable runtimeExceptionCloseable = new RuntimeExceptionCloseable();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> IOUtilities.close(runtimeExceptionCloseable));
        assertEquals("runtime", thrown.getMessage());
    }

    /**
     * Verify that {@link Error}s are also not caught and propagate unchanged.
     */
    @Test
    void close_ErrorPropagates() {
        Closeable errorCloseable = new ErrorCloseable();
        Error thrown = assertThrows(Error.class, () -> IOUtilities.close(errorCloseable));
        assertEquals("serious error", thrown.getMessage());
    }

    /**
     * Ensure that {@link IOUtilities#close(Closeable)} calls {@code close()} exactly once,
     * even when the implementation tracks the number of invocations.
     */
    @Test
    void close_CountingCloseable_InvokedExactlyOnce() {
        CountingCloseable counting = new CountingCloseable();
        assertDoesNotThrow(() -> IOUtilities.close(counting));
        assertEquals(1, counting.getCloseCount(), "close() should have been called exactly once");
    }

    /**
     * Verify that side‑effects occurring before an {@link IOException} are performed
     * even though the exception is swallowed.
     */
    @Test
    void close_SideEffectBeforeIOException_IsPerformed() {
        SideEffectIOExceptionCloseable closeable = new SideEffectIOExceptionCloseable();
        assertDoesNotThrow(() -> IOUtilities.close(closeable));
        assertTrue(closeable.isSideEffectPerformed(), "Side effect should have been performed before the IOException was caught");
    }

    /**
     * Verify that a subclass of {@link IOException} (e.g., {@link FileNotFoundException})
     * is also swallowed.
     */
    @Test
    void close_FileNotFoundExceptionIsSwallowed() {
        Closeable fnfCloseable = new FileNotFoundExceptionCloseable();
        assertDoesNotThrow(() -> IOUtilities.close(fnfCloseable));
        // No additional state to check – the test passes if no exception propagates
    }

    /**
     * Verify that an unchecked subclass of {@link RuntimeException} (e.g., {@link IllegalStateException})
     * propagates.
     */
    @Test
    void close_IllegalStateExceptionPropagates() {
        Closeable illegalStateCloseable = new IllegalStateExceptionCloseable();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> IOUtilities.close(illegalStateCloseable));
        assertEquals("illegal state", thrown.getMessage());
    }
}
