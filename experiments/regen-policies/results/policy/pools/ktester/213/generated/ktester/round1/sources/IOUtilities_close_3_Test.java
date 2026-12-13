package com.cedarsoftware.util;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_close_3_Test {

    @Mock
    private XMLStreamWriter // injected by MockitoExtension
    mockWriter;

    /**
     * Supplies the three scenarios described above.
     */
    static Stream<Arguments> branchCoverageProvider() {
        // 1️⃣ null writer
        XMLStreamWriter nullWriter = null;
        // 2️⃣ normal writer (no exception)
        XMLStreamWriter normalWriter = mock(XMLStreamWriter.class);
        // 3️⃣ writer that throws XMLStreamException (checked & suppressed)
        XMLStreamWriter xmlExceptionWriter = mock(XMLStreamWriter.class);
        try {
            doThrow(new XMLStreamException("simulated checked exception")).when(xmlExceptionWriter).close();
        } catch (XMLStreamException ignored) {
            // This block will never be executed because doThrow does not invoke the method.
        }
        return Stream.of(Arguments.of(nullWriter, "null writer – should be ignored"), Arguments.of(normalWriter, "normal writer – close() should be called"), Arguments.of(xmlExceptionWriter, "writer throws XMLStreamException – should be suppressed"));
    }

    /**
     * Supplies writers that throw unchecked {@link RuntimeException} and {@link Error}.
     */
    static Stream<Arguments> uncheckedExceptionProvider() {
        // Writer that throws a RuntimeException
        XMLStreamWriter runtimeWriter = mock(XMLStreamWriter.class);
        try {
            doThrow(new RuntimeException("unexpected")).when(runtimeWriter).close();
        } catch (XMLStreamException ignored) {
            // never reached
        }
        // Writer that throws an Error (e.g., AssertionError)
        XMLStreamWriter errorWriter = mock(XMLStreamWriter.class);
        try {
            doThrow(new AssertionError("serious error")).when(errorWriter).close();
        } catch (XMLStreamException ignored) {
            // never reached
        }
        return Stream.of(Arguments.of(runtimeWriter, RuntimeException.class, "RuntimeException should propagate unchanged"), Arguments.of(errorWriter, AssertionError.class, "Error (AssertionError) should propagate unchanged"));
    }

    /**
     * Verifies that a non‑null writer has its {@code close()} method invoked.
     */
    @Test
    void testCloseNonNullWriterCallsClose()throws Exception {
        // Act
        IOUtilities.close(mockWriter);
        // Assert
        verify(mockWriter).close();
    }

    /**
     * Verifies that an {@link XMLStreamException} thrown by the writer is silently ignored.
     */
    @Test
    void testCloseWriterThrowsExceptionIsIgnored()throws Exception {
        // Arrange
        doThrow(new XMLStreamException("simulated failure")).when(mockWriter).close();
        // Act / Assert – the method must not propagate the exception
        assertDoesNotThrow(() -> IOUtilities.close(mockWriter));
        // Even though an exception was thrown, the close attempt should still have been made
        verify(mockWriter).close();
    }

    /**
     * Verifies that passing {@code null} does not cause any exception.
     */
    @Test
    void testCloseNullWriterDoesNothing() {
        assertDoesNotThrow(() -> IOUtilities.close((XMLStreamWriter) null));
    }

    /**
     * Parameterized test that covers:
     * <ul>
     *   <li>passing {@code null} – no interaction, no exception;</li>
     *   <li>a well‑behaved writer – {@code close()} is invoked exactly once;</li>
     *   <li>a writer that throws {@link XMLStreamException} – the exception is
     *       caught and ignored.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("branchCoverageProvider")
    void testCloseBranchCoverage(XMLStreamWriter writer, String description)throws Exception {
        // Act & Assert – the method must never propagate an exception
        assertDoesNotThrow(() -> IOUtilities.close(writer), description);
        // Verify interaction only for non‑null writers
        if (writer != null) {
            verify(writer, times(1)).close();
        }
    }

    /**
     * Parameterized test that ensures unchecked throwables are **not** swallowed.
     * The method is expected to let them propagate.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("uncheckedExceptionProvider")
    void testCloseUncheckedExceptionsPropagate(XMLStreamWriter writer, Class<? extends Throwable> expected, String description)throws Exception {
        // Act & Assert – the exact throwable type must be re‑thrown
        Throwable thrown = assertThrows(expected, () -> IOUtilities.close(writer), description);
        // Verify that close() was indeed attempted
        verify(writer, times(1)).close();
        // Optional sanity check on the message
        assertTrue(thrown.getMessage().contains("unexpected") || thrown.getMessage().contains("serious"), "Unexpected exception message: " + thrown.getMessage());
    }
}