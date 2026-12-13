package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Closeable;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.FileNotFoundException;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class IOUtilities_close_2_Test {

    // possible future extensions.
    @Mock
    Closeable mockCloseable;

    @Test
    void close_NullArgument_DoesNothing() {
        // The method should simply return without throwing an exception.
        // Cast null to Closeable to avoid ambiguity with the overload that takes XMLStreamWriter.
        assertDoesNotThrow(() -> IOUtilities.close((Closeable) null));
    }

    @Test
    void close_NonNullCloseable_InvokesClose() throws IOException {
        // Arrange: mockCloseable is already a Mockito mock.
        // Act
        IOUtilities.close(mockCloseable);
        // Assert
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void close_CloseableThrowsIOException_ExceptionIsSwallowed() throws IOException {
        // Arrange: make the mock throw an IOException when close() is called.
        doThrow(new IOException("simulated IO failure")).when(mockCloseable).close();
        // Act & Assert: the utility method must not propagate the exception.
        assertDoesNotThrow(() -> IOUtilities.close(mockCloseable));
        // Verify that close() was still attempted.
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void close_CloseableThrowsRuntimeException_Propagates() throws IOException {
        // Arrange: mock that throws an unchecked exception.
        doThrow(new RuntimeException("boom")).when(mockCloseable).close();
        // Act & Assert: RuntimeException must bubble up.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.close(mockCloseable));
        assertEquals("boom", ex.getMessage());
        // Verify that close() was indeed called.
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void close_CloseableThrowsFileNotFoundException_SubclassOfIOExceptionIsSwallowed() throws IOException {
        // Arrange: mock that throws a subclass of IOException.
        doThrow(new FileNotFoundException("file missing")).when(mockCloseable).close();
        // Act & Assert: the method should swallow the exception.
        assertDoesNotThrow(() -> IOUtilities.close(mockCloseable));
        // Verify invocation count.
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void close_CloseableThrowsError_Propagates() throws IOException {
        // Arrange: mock that throws an Error (e.g., AssertionError).
        doThrow(new AssertionError("assertion failed")).when(mockCloseable).close();
        // Act & Assert: the Error must propagate unchanged.
        AssertionError err = assertThrows(AssertionError.class, () -> IOUtilities.close(mockCloseable));
        assertEquals("assertion failed", err.getMessage());
        verify(mockCloseable, times(1)).close();
    }

    @Test
    void close_CloseableThrowsIOExceptionAfterSideEffect_SideEffectObservedAndExceptionSwallowed() throws IOException {
        // Arrange: a flag that will be set before the IOException is thrown.
        AtomicBoolean sideEffect = new AtomicBoolean(false);
        // Use a custom Closeable implementation (not a mock) to control ordering.
        Closeable closeable = new Closeable() {

            @Override
            public void close() throws IOException {
                // side‑effect
                sideEffect.set(true);
                // then throw
                throw new IOException("forced");
            }
        };
        // Act & Assert: method should not propagate the IOException.
        assertDoesNotThrow(() -> IOUtilities.close(closeable));
        // Verify that the side‑effect happened.
        assertTrue(sideEffect.get(), "Side‑effect should be set before exception is swallowed");
    }

    @Test
    void close_CloseableThrowsIOExceptionThenStateChange_SameAsPreviousTest() throws IOException {
        // This test mirrors the JSON description "MockCloseableThrowsIOExceptionThenStateChange".
        // It demonstrates that any state change occurring before the exception is retained.
        // Arrange
        AtomicBoolean flag = new AtomicBoolean(false);
        Closeable closeable = new Closeable() {

            @Override
            public void close() throws IOException {
                // state change
                flag.set(true);
                // exception after state change
                throw new IOException("simulated");
            }
        };
        // Act & Assert
        assertDoesNotThrow(() -> IOUtilities.close(closeable));
        assertTrue(flag.get(), "State change must be observed even though IOException is swallowed");
    }
}
