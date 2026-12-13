package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.IOException;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_close_Test {

    @Mock
    XMLStreamReader // injected by MockitoExtension
    mockReader;

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already creates fresh mocks for each test,
        // but we can reset just in case.
        reset(mockReader);
    }

    /**
     * Provides a stream of unexpected throwables that the {@code close} method
     * does **not** catch. Each entry is a distinct {@link Throwable} instance.
     */
    private static Stream<Arguments> provideUnexpectedThrowables() {
        return Stream.of(Arguments.of(new IllegalStateException("illegal state")), Arguments.of(new AssertionError("assertion error")), Arguments.of(new IOException("io exception")), Arguments.of(new IllegalArgumentException("illegal argument")), Arguments.of(new NullPointerException("null pointer")), Arguments.of(new OutOfMemoryError("oom")));
    }

    @Test
    void close_NullReader_DoesNothing() {
        // When the reader is null, the method should simply return without throwing.
        assertDoesNotThrow(() -> IOUtilities.close((XMLStreamReader) null));
    }

    @Test
    void close_ValidReader_InvokesClose() throws XMLStreamException {
        // Arrange: mockReader is already a mock; no special stubbing needed.
        // Act
        IOUtilities.close(mockReader);
        // Assert: verify that close() was called exactly once.
        verify(mockReader, times(1)).close();
    }

    @Test
    void close_ReaderThrowsXMLStreamException_ExceptionIsSwallowed() throws XMLStreamException {
        // Arrange: make the mock throw an XMLStreamException when close() is called.
        doThrow(new XMLStreamException("simulated exception")).when(mockReader).close();
        // Act & Assert: the method should not propagate the exception.
        assertDoesNotThrow(() -> IOUtilities.close(mockReader));
        // Verify that close() was still invoked.
        verify(mockReader, times(1)).close();
    }

    @Test
    void close_ReaderThrowsSubclassOfXMLStreamException_IsSwallowed() throws XMLStreamException {
        // An anonymous subclass of XMLStreamException should also be caught.
        XMLStreamException subclass = new XMLStreamException("subclass") {
        };
        doThrow(subclass).when(mockReader).close();
        assertDoesNotThrow(() -> IOUtilities.close(mockReader));
        verify(mockReader, times(1)).close();
    }

    @ParameterizedTest(name = "close throws and propagates {0}")
    @MethodSource("provideUnexpectedThrowables")
    void close_ReaderThrowsUnexpectedThrowable_Propagates(Throwable toThrow) throws XMLStreamException {
        // Arrange: make the mock throw the supplied throwable when close() is called.
        doThrow(toThrow).when(mockReader).close();
        // Act & Assert: the throwable must propagate out of IOUtilities.close.
        assertThrows(toThrow.getClass(), () -> IOUtilities.close(mockReader), "Expected the throwable to be propagated unchanged.");
        // Verify that close() was indeed invoked.
        verify(mockReader, times(1)).close();
    }
}
