package com.cedarsoftware.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Flushable;
import java.io.IOException;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_flush_Test {

    @Test
    void flush_NullArgument_DoesNothing() {
        // The method should simply return without throwing an exception.
        // Cast null to Flushable to disambiguate the overload.
        Assertions.assertDoesNotThrow(() -> IOUtilities.flush((Flushable) null));
    }

    @Test
    void flush_ValidFlushable_CallsFlushOnce() throws IOException {
        // Arrange: a mock Flushable that does nothing special.
        Flushable flushable = mock(Flushable.class);
        // Act
        IOUtilities.flush(flushable);
        // Assert: flush() must be invoked exactly once.
        verify(flushable, times(1)).flush();
    }

    @Test
    void flush_FlushableThrowsIOException_ExceptionIsSwallowed() throws IOException {
        // Arrange: mock that throws a checked IOException.
        Flushable flushable = mock(Flushable.class);
        doThrow(new IOException("simulated IO problem")).when(flushable).flush();
        // Act & Assert – the IOException must be ignored, not propagated.
        Assertions.assertDoesNotThrow(() -> IOUtilities.flush(flushable));
        // Verify that flush was still attempted exactly once.
        verify(flushable, times(1)).flush();
    }

//     @Test
//     void flush_FlushableThrowsRuntimeException_ExceptionPropagates() {
//         // Arrange: mock that throws a RuntimeException (IllegalStateException).
//         Flushable flushable = mock(Flushable.class);
//         doThrow(new IllegalStateException("simulated runtime problem")).when(flushable).flush();
//         // Act & Assert – the RuntimeException must NOT be caught.
//         Assertions.assertThrows(IllegalStateException.class, () -> IOUtilities.flush(flushable));
//         // Verify that flush was attempted.
//         verify(flushable, times(1)).flush();
//     }

//     @Test
//     void flush_FlushableThrowsError_ErrorPropagates() {
//         // Arrange: mock that throws an Error (AssertionError).
//         Flushable flushable = mock(Flushable.class);
//         doThrow(new AssertionError("simulated error")).when(flushable).flush();
//         // Act & Assert – the Error must propagate unchanged.
//         Assertions.assertThrows(AssertionError.class, () -> IOUtilities.flush(flushable));
//         // Verify that flush was attempted.
//         verify(flushable, times(1)).flush();
//     }
}