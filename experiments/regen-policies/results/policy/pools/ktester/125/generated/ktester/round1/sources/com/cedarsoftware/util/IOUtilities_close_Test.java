package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_close_Test {

    @Mock
    XMLStreamReader mockReader;

    @Mock
    XMLStreamReader // used for the happy‑path test
    mockReaderSuccess;

    /**
     * Subclass of {@link XMLStreamException} used to verify that the
     * implementation treats any subclass the same way – i.e. it is swallowed.
     */
    private static class MyXMLStreamException extends XMLStreamException {

        MyXMLStreamException(String message) {
            super(message);
        }
    }

    @Test
    void close_NonNullReader_InvokesClose() throws Exception {
        // Given: a mock XMLStreamReader that does not throw
        // (the mock is already injected by @Mock)
        // When
        IOUtilities.close(mockReader);
        // Then
        verify(mockReader, times(1)).close();
    }

    @Test
    void close_NullReader_DoesNothing() {
        // When/Then: should not throw any exception
        assertDoesNotThrow(() -> IOUtilities.close((XMLStreamReader) null));
    }

    @Test
    void close_ReaderThrowsXMLStreamException_ExceptionIsSwallowed() throws Exception {
        // Given: a mock that throws when close() is called
        XMLStreamReader mockReader = mock(XMLStreamReader.class);
        doThrow(new XMLStreamException("simulated")).when(mockReader).close();
        // When/Then: the method should swallow the exception and not propagate it
        assertDoesNotThrow(() -> IOUtilities.close(mockReader));
        // Verify that close was indeed attempted
        verify(mockReader, times(1)).close();
    }

    @Test
    void close_ReaderThrowsXMLStreamExceptionSubclass_ExceptionIsSwallowed() throws Exception {
        // Given: a mock that throws a custom subclass of XMLStreamException
        XMLStreamReader mockReader = mock(XMLStreamReader.class);
        doThrow(new MyXMLStreamException("custom subclass")).when(mockReader).close();
        // When/Then: the method must swallow the exception
        assertDoesNotThrow(() -> IOUtilities.close(mockReader));
        // Verify interaction
        verify(mockReader, times(1)).close();
    }

    @Test
    void close_ReaderThrowsRuntimeException_Propagates() throws Exception {
        // Given: a mock that throws a RuntimeException (IllegalStateException)
        XMLStreamReader mockReader = mock(XMLStreamReader.class);
        doThrow(new IllegalStateException("illegal state")).when(mockReader).close();
        // When/Then: the RuntimeException should bubble up
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.close(mockReader));
        assertEquals("illegal state", ex.getMessage());
        // Verify that close() was called before the exception escaped
        verify(mockReader, times(1)).close();
    }

    @Test
    void close_ReaderThrowsError_Propagates() throws Exception {
        // Given: a mock that throws an Error (AssertionError)
        XMLStreamReader mockReader = mock(XMLStreamReader.class);
        doThrow(new AssertionError("assertion failed")).when(mockReader).close();
        // When/Then: the Error should propagate unchanged
        AssertionError err = assertThrows(AssertionError.class, () -> IOUtilities.close(mockReader));
        assertEquals("assertion failed", err.getMessage());
        verify(mockReader, times(1)).close();
    }

    @Test
    void close_ReaderThrowsIllegalArgumentException_Propagates() throws Exception {
        // Given: a mock that throws IllegalArgumentException (a RuntimeException subclass)
        XMLStreamReader mockReader = mock(XMLStreamReader.class);
        doThrow(new IllegalArgumentException("bad argument")).when(mockReader).close();
        // When/Then: the exception must not be caught
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.close(mockReader));
        assertEquals("bad argument", ex.getMessage());
        verify(mockReader, times(1)).close();
    }

    @Test
    void close_ReaderThrowsLinkageError_Propagates() throws Exception {
        // Given: a mock that throws a LinkageError (Error subclass)
        XMLStreamReader mockReader = mock(XMLStreamReader.class);
        doThrow(new LinkageError("linkage problem")).when(mockReader).close();
        // When/Then: the Error should propagate
        LinkageError err = assertThrows(LinkageError.class, () -> IOUtilities.close(mockReader));
        assertEquals("linkage problem", err.getMessage());
        verify(mockReader, times(1)).close();
    }
}
