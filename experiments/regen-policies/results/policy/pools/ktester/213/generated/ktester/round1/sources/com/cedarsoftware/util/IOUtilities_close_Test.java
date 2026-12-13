package com.cedarsoftware.util;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_close_Test {

    @Mock
    XMLStreamReader // injected by Mockito
    mockReader;

    /**
     * Verify that a non‑null reader is closed exactly once and no exception propagates.
     */
    @Test
    void close_NonNullReader_ClosesReader()throws Exception {
        // Act
        assertDoesNotThrow(() -> IOUtilities.close(mockReader));
        // Assert
        verify(mockReader, times(1)).close();
    }

    /**
     * Verify that an {@link XMLStreamException} thrown by {@code XMLStreamReader#close()}
     * is swallowed by the utility method.
     */
    @Test
    void close_NonNullReader_CloseThrowsException_IsIgnored() throws Exception {
        // Arrange: make the mock throw an exception when close() is called
        doThrow(new XMLStreamException("simulated")).when(mockReader).close();
        // Act / Assert: the utility method must not propagate the exception
        assertDoesNotThrow(() -> IOUtilities.close(mockReader));
        // Verify that close() was still invoked
        verify(mockReader, times(1)).close();
    }

    /**
     * Verify that passing {@code null} does not cause any exception and no interaction occurs.
     */
    @Test
    void close_NullReader_NoAction() {
        // Act / Assert
        assertDoesNotThrow(() -> IOUtilities.close((XMLStreamReader) null));
        // No interaction with the mock (which is null in this case)
        // The test simply ensures that no NPE is thrown.
    }

    /**
     * Verify that an {@link XMLStreamException} thrown by {@code XMLStreamReader#close()}
     * is swallowed by the utility method.
     */
    @Test
    void close_NonNullReader_CloseThrowsXMLStreamException_IsIgnored() throws Exception {
        // Arrange: make the mock throw a checked XMLStreamException when close() is called
        doThrow(new XMLStreamException("simulated")).when(mockReader).close();
        // Act / Assert: the utility method must not propagate the exception
        assertDoesNotThrow(() -> IOUtilities.close(mockReader));
        // Verify that close() was still invoked
        verify(mockReader, times(1)).close();
    }

    /**
     * Verify that an unchecked exception (RuntimeException) thrown by {@code close()}
     * propagates to the caller (i.e., is NOT swallowed).
     */
    @Test
    void close_NonNullReader_CloseThrowsRuntimeException_Propagates()throws Exception {
        // Arrange: make the mock throw an unchecked exception
        doThrow(new IllegalStateException("runtime")).when(mockReader).close();
        // Act / Assert: the unchecked exception should be re‑thrown
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.close(mockReader));
        assertEquals("runtime", ex.getMessage());
        // Verify that close() was indeed called once before the exception bubbled up
        verify(mockReader, times(1)).close();
    }

    /**
     * Verify that an {@link Error} thrown by {@code close()} propagates unchanged.
     */
    @Test
    void close_NonNullReader_CloseThrowsError_Propagates()throws Exception {
        // Arrange: make the mock throw an Error
        doThrow(new AssertionError("error")).when(mockReader).close();
        // Act / Assert: the Error should be re‑thrown
        AssertionError err = assertThrows(AssertionError.class, () -> IOUtilities.close(mockReader));
        assertEquals("error", err.getMessage());
        // Verify that close() was invoked
        verify(mockReader, times(1)).close();
    }
}