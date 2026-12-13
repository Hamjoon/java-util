package com.cedarsoftware.util;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_close_3_Test {

    @Mock
    private XMLStreamWriter mockWriter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks – @Mock fields are injected by MockitoExtension,
        // but we also reset them to a clean state before each test.
        MockitoAnnotations.openMocks(this);
        reset(mockWriter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions remain.
        verifyNoMoreInteractions(mockWriter);
    }

    @Test
    void close_NullWriter_DoesNothing() {
        // The method should safely accept a null argument without throwing.
        assertDoesNotThrow(() -> IOUtilities.close((XMLStreamWriter) null));
    }

    @Test
    void close_ValidWriter_InvokesClose() throws Exception {
        // When a non‑null writer is supplied, its close() method must be called.
        IOUtilities.close(mockWriter);
        verify(mockWriter, times(1)).close();
    }

    @Test
    void close_WriterThrowsXMLStreamException_ExceptionIsIgnored() throws Exception {
        // Simulate a writer that throws XMLStreamException on close().
        doThrow(new XMLStreamException("simulated")).when(mockWriter).close();
        // The utility method should swallow the exception.
        assertDoesNotThrow(() -> IOUtilities.close(mockWriter));
        // Verify that close() was still invoked.
        verify(mockWriter, times(1)).close();
    }

    @Test
    void close_WriterThrowsRuntimeException_Propagates() throws Exception {
        // Simulate a writer that throws an unchecked exception.
        doThrow(new IllegalStateException("runtime failure")).when(mockWriter).close();
        // The unchecked exception must NOT be caught; it should propagate.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> IOUtilities.close(mockWriter));
        assertEquals("runtime failure", thrown.getMessage());
        // Verify that close() was indeed called before the exception escaped.
        verify(mockWriter, times(1)).close();
    }

    @Test
    void close_WriterThrowsError_Propagates() throws Exception {
        // Simulate a writer that throws an Error (e.g., AssertionError).
        doThrow(new AssertionError("serious error")).when(mockWriter).close();
        // Errors must also propagate unchanged.
        AssertionError thrown = assertThrows(AssertionError.class, () -> IOUtilities.close(mockWriter));
        assertEquals("serious error", thrown.getMessage());
        // Verify that close() was invoked.
        verify(mockWriter, times(1)).close();
    }
}
