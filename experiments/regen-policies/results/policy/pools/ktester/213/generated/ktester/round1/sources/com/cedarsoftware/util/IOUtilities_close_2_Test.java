package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Closeable;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_close_2_Test {

    @Mock
    private Closeable mockCloseable;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock after each test to avoid interaction bleed‑through
        reset(mockCloseable);
    }

    /**
     * Supplies the exception types used by the parameterized test above.
     */
    private static Stream<Class<? extends Throwable>> exceptionProvider() {
        return Stream.of(RuntimeException.class, AssertionError.class);
    }

    /**
     * Verify that calling {@code close(null)} does nothing and does not throw.
     */
    @Test
    void closeShouldIgnoreNull() {
        // Cast null to Closeable to disambiguate the overloaded close methods.
        assertDoesNotThrow(() -> IOUtilities.close((Closeable) null));
    }

    /**
     * Verify that a normal {@link Closeable} is closed exactly once and that no exception is propagated.
     */
    @Test
    void closeShouldInvokeCloseWhenNotNull() throws Exception {
        // Arrange – mock already created by @Mock
        // Act
        IOUtilities.close(mockCloseable);
        // Assert
        verify(mockCloseable, times(1)).close();
    }

    /**
     * Verify that an {@link IOException} thrown by {@code Closeable#close()} is silently ignored.
     */
    @Test
    void closeShouldSilentlyIgnoreIOException() throws Exception {
        // Arrange
        doThrow(new IOException("simulated IO error")).when(mockCloseable).close();
        // Act / Assert – no exception should escape the utility method
        assertDoesNotThrow(() -> IOUtilities.close(mockCloseable));
        // Verify that close() was still attempted exactly once
        verify(mockCloseable, times(1)).close();
    }

    /**
     * A concrete {@link Closeable} implementation (ByteArrayOutputStream) should be closed without error.
     */
    @Test
    void closeConcreteCloseableWorks() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        assertDoesNotThrow(() -> IOUtilities.close(baos));
        // After close, writing should still succeed – ByteArrayOutputStream's close does nothing.
        assertDoesNotThrow(() -> baos.write(1));
    }

    /**
     * Verify that a {@link RuntimeException} thrown by {@code close()} propagates out of the utility method.
     */
    @Test
    void closeShouldPropagateRuntimeException() throws Exception {
        // Arrange
        RuntimeException runtimeEx = new RuntimeException("simulated runtime error");
        doThrow(runtimeEx).when(mockCloseable).close();
        // Act / Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> IOUtilities.close(mockCloseable));
        assertSame(runtimeEx, thrown, "The same RuntimeException instance should be propagated");
        // Ensure close() was invoked exactly once before the exception bubbled up
        verify(mockCloseable, times(1)).close();
    }

    /**
     * Verify that an {@link Error} (e.g., {@link AssertionError}) thrown by {@code close()} propagates.
     */
    @Test
    void closeShouldPropagateError() throws Exception {
        // Arrange
        AssertionError error = new AssertionError("simulated error");
        doThrow(error).when(mockCloseable).close();
        // Act / Assert
        AssertionError thrown = assertThrows(AssertionError.class, () -> IOUtilities.close(mockCloseable));
        assertSame(error, thrown, "The same Error instance should be propagated");
        // Ensure close() was invoked exactly once before the error bubbled up
        verify(mockCloseable, times(1)).close();
    }

    /**
     * Parameterized test that verifies {@code close()} is called exactly once even when it throws
     * either a {@link RuntimeException} or an {@link Error}.
     *
     * @param exceptionClass the type of throwable the mock should throw
     */
    @ParameterizedTest(name = "close should call close() once and propagate {0}")
    @MethodSource("exceptionProvider")
    void closeShouldCallCloseExactlyOnceEvenWhenExceptionOccurs(Class<? extends Throwable> exceptionClass) throws Exception {
        // Arrange – create the appropriate throwable instance
        Throwable toThrow = exceptionClass == RuntimeException.class ? new RuntimeException("runtime in param test") : new AssertionError("error in param test");
        doThrow(toThrow).when(mockCloseable).close();
        // Act / Assert – the same throwable type must be re‑thrown
        Throwable thrown = assertThrows(exceptionClass, () -> IOUtilities.close(mockCloseable));
        assertSame(toThrow, thrown, "The same throwable instance should be propagated");
        // Verify that close() was invoked exactly once
        verify(mockCloseable, times(1)).close();
    }
}
