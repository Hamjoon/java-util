import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_flush_2_Test {

    // injected by Mockito
    @Mock
    XMLStreamWriter mockWriter;

    // Custom subclass of XMLStreamException used in one of the tests
    static class MyXMLStreamException extends XMLStreamException {

        MyXMLStreamException(String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid interference
        reset(mockWriter);
    }

    /**
     * Verify that a non‑null writer has its {@code flush()} method invoked exactly once.
     */
//     @Test
//     void flushCallsWriterFlush() throws Exception {
//         // When
//         IOUtilities.flush(mockWriter);
//         // Then
//         verify(mockWriter, times(1)).flush();
//     }

    /**
     * Verify that a {@link XMLStreamException} thrown by {@code writer.flush()} is silently ignored.
     */
//     @Test
//     void flushIgnoresXmlStreamException() throws Exception {
//         // Arrange
//         doThrow(new XMLStreamException("simulated")).when(mockWriter).flush();
//         // Act / Assert – the method must not propagate the exception
//         assertDoesNotThrow(() -> IOUtilities.flush(mockWriter));
//         // Still, flush should have been attempted once
//         verify(mockWriter, times(1)).flush();
//     }

    /**
     * Verify that passing {@code null} does not cause any exception.
     */
//     @Test
//     void flushWithNullWriterDoesNothing() {
//         assertDoesNotThrow(() -> IOUtilities.flush(null));
//         // No interaction to verify because the writer is null
//     }

    /**
     * Verify that an unchecked {@link RuntimeException} (e.g., {@link IllegalStateException})
     * propagates out of the method.
     */
//     @Test
//     void flushPropagatesUncheckedException() throws Exception {
//         // Arrange
//         doThrow(new IllegalStateException("illegal")).when(mockWriter).flush();
//         // Act / Assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.flush(mockWriter));
//         assertEquals("illegal", ex.getMessage());
//         // The flush attempt still occurred once
//         verify(mockWriter, times(1)).flush();
//     }

    /**
     * Verify that a subclass of {@link XMLStreamException} is also caught and ignored.
     */
//     @Test
//     void flushIgnoresSubclassOfXmlStreamException() throws Exception {
//         // Arrange – custom subclass
//         doThrow(new MyXMLStreamException("subclass")).when(mockWriter).flush();
//         // Act / Assert – should not throw
//         assertDoesNotThrow(() -> IOUtilities.flush(mockWriter));
//         // Verify interaction
//         verify(mockWriter, times(1)).flush();
//     }

    /**
     * Verify that an {@link Error} (e.g., {@link AssertionError}) propagates unchanged.
     */
//     @Test
//     void flushPropagatesError() throws Exception {
//         // Arrange
//         doThrow(new AssertionError("error")).when(mockWriter).flush();
//         // Act / Assert
//         AssertionError err = assertThrows(AssertionError.class, () -> IOUtilities.flush(mockWriter));
//         assertEquals("error", err.getMessage());
//         verify(mockWriter, times(1)).flush();
//     }

    /**
     * Verify that a {@link NullPointerException} (a RuntimeException) propagates.
     */
//     @Test
//     void flushPropagatesNullPointerException() throws Exception {
//         // Arrange
//         doThrow(new NullPointerException("null")).when(mockWriter).flush();
//         // Act / Assert
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> IOUtilities.flush(mockWriter));
//         assertEquals("null", npe.getMessage());
//         verify(mockWriter, times(1)).flush();
//     }
}