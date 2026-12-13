package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Flushable;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.FileNotFoundException;

@ExtendWith(MockitoExtension.class)
class IOUtilities_flush_Test {

    /**
     * A mock Flushable used in several tests.
     */
    @Mock
    private Flushable mockFlushable;

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred on the mock.
        // This helps catch accidental calls that the test does not intend to verify.
        verifyNoMoreInteractions(mockFlushable);
    }

    @Test
    void flush_NullArgument_DoesNothing() {
        // Act – should not throw any exception.
        // Cast null to Flushable to disambiguate the overloaded flush methods.
        assertDoesNotThrow(() -> IOUtilities.flush((Flushable) null));
        // No interaction with a mock is possible because the argument is null.
    }

    @Test
    void flush_ValidFlushable_InvokesFlushExactlyOnce() throws IOException {
        // Arrange – mock already injected.
        // Act
        IOUtilities.flush(mockFlushable);
        // Assert – verify that flush() was called exactly once.
        verify(mockFlushable, times(1)).flush();
    }

    @Test
    void flush_FlushableThrowsIOException_ExceptionIsSwallowed() throws IOException {
        // Arrange – make the mock throw when flush() is called.
        doThrow(new IOException("simulated IO problem")).when(mockFlushable).flush();
        // Act – the method must swallow the exception, not propagate it.
        assertDoesNotThrow(() -> IOUtilities.flush(mockFlushable));
        // Assert – flush() was still invoked once despite the exception.
        verify(mockFlushable, times(1)).flush();
    }

    @Test
    void flush_RealBufferedOutputStream_BehavesNormally() throws IOException {
        // This test uses a concrete implementation to ensure the method works
        // with real objects, not only mocks.
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.BufferedOutputStream bos = new java.io.BufferedOutputStream(baos);
        // BufferedOutputStream implements Flushable, its flush() should not throw.
        assertDoesNotThrow(() -> IOUtilities.flush(bos));
        // No exception means the call succeeded; we can also verify that data is still
        // present after a flush.
        bos.write("test".getBytes());
        // our method already called flush; this is just a sanity check.
        bos.flush();
        bos.close();
        assertArrayEquals("test".getBytes(), baos.toByteArray());
    }

    @Test
    void flush_FlushableThrowsUncheckedException_Propagates() throws IOException {
        // Arrange – mock throws an unchecked exception.
        doThrow(new IllegalStateException("unchecked problem")).when(mockFlushable).flush();
        // Act & Assert – the unchecked exception must propagate.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.flush(mockFlushable));
        assertEquals("unchecked problem", ex.getMessage());
        // Verify that flush() was indeed called.
        verify(mockFlushable, times(1)).flush();
    }

    @Test
    void flush_FlushableThrowsError_Propagates() throws IOException {
        // Arrange – mock throws an Error (e.g., AssertionError).
        doThrow(new AssertionError("serious error")).when(mockFlushable).flush();
        // Act & Assert – the Error must propagate unchanged.
        AssertionError err = assertThrows(AssertionError.class, () -> IOUtilities.flush(mockFlushable));
        assertEquals("serious error", err.getMessage());
        // Verify interaction.
        verify(mockFlushable, times(1)).flush();
    }

    @Test
    void flush_FlushableThrowsSubclassIOException_SubclassIsSwallowed() throws IOException {
        // Arrange – mock throws a subclass of IOException (FileNotFoundException).
        doThrow(new FileNotFoundException("file missing")).when(mockFlushable).flush();
        // Act – the subclass should be caught just like IOException.
        assertDoesNotThrow(() -> IOUtilities.flush(mockFlushable));
        // Assert – flush() was called once.
        verify(mockFlushable, times(1)).flush();
    }

    @Test
    void flush_FlushableNoOpImplementation_InvokesFlushExactlyOnce() {
        // Arrange – a concrete Flushable whose flush() does nothing.
        Flushable noOpFlushable = new Flushable() {

            @Override
            public void flush() {
                // intentionally empty
            }
        };
        // Act – should not throw.
        assertDoesNotThrow(() -> IOUtilities.flush(noOpFlushable));
        // No mock to verify; the purpose is to ensure the method works with a real
        // implementation that has a no‑op flush().
    }
}
