package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class IOUtilities_flush_2_Test {

    @Mock
    XMLStreamWriter // injected by Mockito
    mockWriter;

    @AfterEach
    void teardownAfterEach() {
        // Verify no unexpected interactions beyond those verified in each test
        verifyNoMoreInteractions(mockWriter);
    }

    /**
     * Verify that IOUtilities.flush calls {@code writer.flush()} when the writer is non‑null.
     */
    @Test
    void testFlushInvokesWriterFlush() throws Exception {
        // Act
        IOUtilities.flush(mockWriter);
        // Assert
        verify(mockWriter, times(1)).flush();
    }

    /**
     * Verify that IOUtilities.flush silently ignores an {@link XMLStreamException}
     * thrown by the underlying writer.
     */
    @Test
    void testFlushIgnoresXmlStreamException() throws Exception {
        // Arrange: make the mock throw an XMLStreamException on flush()
        doThrow(new XMLStreamException("simulated")).when(mockWriter).flush();
        // Act & Assert: the method should not propagate the exception
        assertDoesNotThrow(() -> IOUtilities.flush(mockWriter));
        // Verify that flush was still called once
        verify(mockWriter, times(1)).flush();
    }

    /**
     * Verify that calling flush with a null writer does nothing and does not throw.
     */
    @Test
    void testFlushWithNullWriterDoesNothing() {
        assertDoesNotThrow(() -> IOUtilities.flush((XMLStreamWriter) null));
        // No interactions to verify because there is no writer instance
    }

    /**
     * Verify that an unchecked {@link RuntimeException} thrown by the writer
     * propagates out of {@code IOUtilities.flush}.
     */
    @Test
    void testFlushPropagatesRuntimeException() throws Exception {
        // Arrange: make the mock throw a RuntimeException on flush()
        doThrow(new RuntimeException("unexpected")).when(mockWriter).flush();
        // Act & Assert: the RuntimeException should be re‑thrown
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> IOUtilities.flush(mockWriter));
        // Optional sanity check on the exception message
        assert (thrown.getMessage().contains("unexpected"));
        // Verify that flush was invoked before the exception bubbled up
        verify(mockWriter, times(1)).flush();
    }

    /**
     * Verify that an {@link Error} (e.g., {@code AssertionError}) thrown by the writer
     * propagates unchanged.
     */
    @Test
    void testFlushPropagatesError() throws Exception {
        // Arrange: make the mock throw an Error on flush()
        doThrow(new AssertionError("serious")).when(mockWriter).flush();
        // Act & Assert: the Error should be re‑thrown
        AssertionError thrown = assertThrows(AssertionError.class, () -> IOUtilities.flush(mockWriter));
        // Optional sanity check on the error message
        assert (thrown.getMessage().contains("serious"));
        // Verify that flush was invoked before the error bubbled up
        verify(mockWriter, times(1)).flush();
    }
}
