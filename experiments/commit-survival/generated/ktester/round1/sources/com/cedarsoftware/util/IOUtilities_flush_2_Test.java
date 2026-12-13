import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class IOUtilities_flush_2_Test {

    // injected by Mockito
    @Mock
    XMLStreamWriter mockWriter;

    /**
     * Custom subclass of {@link XMLStreamException} used in one test.
     */
    static class MyXMLStreamException extends XMLStreamException {

        MyXMLStreamException(String msg) {
            super(msg);
        }
    }

    // Example custom exception – not used directly in the tests but kept for completeness
//     @Test
//     void flush_NullWriter_DoesNothing() {
//         // Act & Assert – the method should simply return without throwing
//         assertDoesNotThrow(() -> IOUtilities.flush(null));
//         // No interaction to verify because the writer is null
//     }

//     @Test
//     void flush_ValidWriter_InvokesFlush() throws XMLStreamException {
//         // Act
//         IOUtilities.flush(mockWriter);
//         // Assert – verify that flush() was called exactly once
//         verify(mockWriter, times(1)).flush();
//         // Ensure no other interactions
//         verifyNoMoreInteractions(mockWriter);
//     }

//     @Test
//     void flush_WriterThrowsXMLStreamException_ExceptionIsSwallowed() throws XMLStreamException {
//         // Arrange – make the mock throw when flush() is called
//         doThrow(new XMLStreamException("simulated")).when(mockWriter).flush();
//         // Act & Assert – the method should not propagate the exception
//         assertDoesNotThrow(() -> IOUtilities.flush(mockWriter));
//         // Verify that flush() was still invoked
//         verify(mockWriter, times(1)).flush();
//     }

//     @Test
//     void flush_WriterThrowsSubclassOfXMLStreamException_ExceptionIsSwallowed() throws XMLStreamException {
//         // Arrange – custom subclass of XMLStreamException
//         doThrow(new MyXMLStreamException("subclass simulated")).when(mockWriter).flush();
//         // Act & Assert – the subclass should be caught by the same catch block
//         assertDoesNotThrow(() -> IOUtilities.flush(mockWriter));
//         // Verify interaction
//         verify(mockWriter, times(1)).flush();
//     }

//     @Test
//     void flush_WriterThrowsRuntimeException_Propagates() throws XMLStreamException {
//         // Arrange – unchecked exception should not be caught
//         RuntimeException runtimeEx = new IllegalStateException("runtime failure");
//         doThrow(runtimeEx).when(mockWriter).flush();
//         // Act & Assert – the runtime exception must propagate
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> IOUtilities.flush(mockWriter));
//         assertSame(runtimeEx, thrown);
//         // Verify that flush() was invoked before the exception escaped
//         verify(mockWriter, times(1)).flush();
//     }

//     @Test
//     void flush_WriterThrowsAssertionError_Propagates() throws XMLStreamException {
//         // Arrange – an Error (AssertionError) should also propagate
//         AssertionError error = new AssertionError("assertion failure");
//         doThrow(error).when(mockWriter).flush();
//         // Act & Assert – the error must propagate unchanged
//         AssertionError thrown = assertThrows(AssertionError.class, () -> IOUtilities.flush(mockWriter));
//         assertSame(error, thrown);
//         // Verify interaction
//         verify(mockWriter, times(1)).flush();
//     }
}